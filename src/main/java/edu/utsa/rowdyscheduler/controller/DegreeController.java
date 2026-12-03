package edu.utsa.rowdyscheduler.controller;

import edu.utsa.rowdyscheduler.model.Course;
import edu.utsa.rowdyscheduler.model.DegreeProgress;
import edu.utsa.rowdyscheduler.model.Schedule;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;

import java.util.ArrayList;
import java.util.List;

/** degree-view.fxml - READ: degree progress and recommended next classes. */
public class DegreeController extends BaseController {

    @FXML private Label degreeLabel;
    @FXML private Label creditsLabel;
    @FXML private ProgressBar progressBar;
    @FXML private ListView<Course> completedList;
    @FXML private ListView<Course> inProgressList;
    @FXML private ListView<String> remainingList;
    @FXML private ListView<Course> recommendedList;

    /**
     * Shows the student's degree: progress bar, completed / in-progress / remaining courses
     * and open sections they could add next.
     */
    @Override
    public void refresh() {
        DegreeProgress progress = student.getProgress();
        degreeLabel.setText(progress.getDegreeName());
        progressBar.setProgress(progress.getPercentComplete());
        creditsLabel.setText(progress.getCreditsEarned() + " of " + progress.getCreditsRequired()
                + " credits earned (" + Math.round(progress.getPercentComplete() * 100) + "%)");

        completedList.getItems().setAll(progress.getCompleted());
        inProgressList.getItems().setAll(progress.getInProgress());

        // Show each remaining requirement and whether it's offered this term.
        List<String> remainingText = new ArrayList<>();
        for (String code : progress.getRemaining()) {
            int sections = dataManager.getSections(code).size();
            remainingText.add(code + (sections == 0 ? "   (not offered this term)" : "   (" + sections + " section(s) offered)"));
        }
        remainingList.getItems().setAll(remainingText);

        recommendedList.getItems().setAll(getRecommended());
        recommendedList.setPlaceholder(new Label("No open sections fit your schedule right now."));
    }

    /**
     * Recommended = sections of still-required courses that
     * have open seats, aren't already planned, and don't clash with the schedule.
     */
    public List<Course> getRecommended() {
        Schedule schedule = student.getSchedule();
        List<Course> recommended = new ArrayList<>();
        for (String code : student.getProgress().getRemaining()) {
            for (Course section : dataManager.getSections(code)) {
                if (section.isOpen() && !schedule.hasSameCourse(section) && !schedule.hasConflict(section)) {
                    recommended.add(section);
                }
            }
        }
        return recommended;
    }

    /** Opens the selected recommended section on the Class Details screen. */
    @FXML
    private void onOpenRecommended() {
        Course selected = recommendedList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Pick a recommended class first.");
            return;
        }
        CourseDetailsController details = (CourseDetailsController) main.loadView("class-details-view.fxml");
        details.showCourse(selected);
    }
}
