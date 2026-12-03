package edu.utsa.rowdyscheduler.controller;

import edu.utsa.rowdyscheduler.model.Course;
import edu.utsa.rowdyscheduler.model.Schedule;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

/** class-details-view.fxml - CREATE: shows one section and adds it to the schedule. */
public class CourseDetailsController extends BaseController {

    @FXML private Label titleLabel;
    @FXML private Label sectionLabel;
    @FXML private Label professorLabel;
    @FXML private Label fitLabel;
    @FXML private TextArea notesArea;
    @FXML private Button addButton;

    private Course selectedCourse;

    /** Called by the screen that opened this one, to say which course to show. */
    public void showCourse(Course course) {
        this.selectedCourse = course;
        Schedule schedule = student.getSchedule();
        boolean alreadyPlanned = schedule.getCourses().contains(course);

        titleLabel.setText(course.getCourseId() + "  •  " + course.getTitle());
        sectionLabel.setText(
                "Days / time:  " + course.getDays() + "  " + course.getTimeText() + "\n"
              + "Location:  " + course.getLocation().getDisplayName() + "\n"
              + "Credits:  " + course.getCredits() + "\n"
              + "Seats open:  " + (course.isOpen() ? course.getSeatsOpen() : "FULL") + "\n"
              + "Difficulty:  " + course.getDifficulty() + " / 5");
        professorLabel.setText(course.getProfessor().getName() + "\n"
                + course.getProfessor().getDepartment() + "\n"
                + "Rating: " + course.getProfessor().getRatingText());
        fitLabel.setText(buildFitCheck(course, schedule, alreadyPlanned));
        notesArea.setText(schedule.getNote(course.getCourseId()));
        addButton.setText(alreadyPlanned ? "Save Note" : "Add to Schedule");
    }

    /** Builds the "Fit check" text: does this class fit the student's preferences and schedule? */
    private String buildFitCheck(Course course, Schedule schedule, boolean alreadyPlanned) {
        StringBuilder fit = new StringBuilder();
        boolean onPreferredDays = true;
        for (char day : course.getDays().toCharArray()) {
            if (student.getPreferredDays().indexOf(day) == -1) onPreferredDays = false;
        }
        fit.append(onPreferredDays ? "✔ On your preferred days (" : "✖ Not on your preferred days (")
           .append(student.getPreferredDays()).append(")\n");
        fit.append(course.getLocation().getCampus().equals(student.getPreferredCampus())
                ? "✔ At your preferred campus\n" : "✖ Not at your preferred campus\n");

        if (alreadyPlanned) {
            fit.append("✔ Already in your schedule");
        } else if (!course.isOpen()) {
            fit.append("✖ Section is full");
        } else if (schedule.hasSameCourse(course)) {
            fit.append("✖ You already planned another section of ").append(course.getCode());
        } else if (schedule.hasConflict(course)) {
            fit.append("✖ Time conflict with ").append(schedule.findConflict(course).getCourseId());
        } else {
            fit.append("✔ No time conflicts");
        }
        return fit.toString();
    }

    /**
     * Add to Schedule / Save Note button. Checks seats, duplicate sections and time conflicts,
     * then adds the class and saves schedules.json. If the class is already planned, it only saves the note.
     */
    @FXML
    private void onAddToSchedule() {
        Schedule schedule = student.getSchedule();
        String id = selectedCourse.getCourseId();

        if (schedule.getCourses().contains(selectedCourse)) {          // already planned -> just save the note
            schedule.setNote(id, notesArea.getText());
            dataManager.saveSchedules();
            showAlert("Note saved.");
            return;
        }
        if (!selectedCourse.isOpen()) {
            showAlert("This section is full. Try another section.");
            return;
        }
        if (schedule.hasSameCourse(selectedCourse)) {
            showAlert("You already have a section of " + selectedCourse.getCode()
                    + ". To switch sections, use Edit on the Schedule screen.");
            return;
        }
        if (schedule.hasConflict(selectedCourse)) {
            showAlert("Time conflict with " + schedule.findConflict(selectedCourse) + ".");
            return;
        }

        schedule.addCourse(selectedCourse);
        schedule.setNote(id, notesArea.getText());
        dataManager.saveSchedules();                                   // write schedules.json right away
        showAlert(id + " was added to your " + schedule.getTerm() + " schedule.");
        showCourse(selectedCourse);                                    // redraw the screen
    }

    /** Opens the Professor Info screen for this section's professor. */
    @FXML
    private void onViewProfessor() {
        ProfessorController professor = (ProfessorController) main.loadView("professor-view.fxml");
        professor.showProfessor(selectedCourse.getProfessor().getProfessorId(), selectedCourse);
    }

    /** Opens the Class Locations screen with this section highlighted on the map. */
    @FXML
    private void onViewLocation() {
        LocationController location = (LocationController) main.loadView("locations-view.fxml");
        location.showLocation(selectedCourse);
    }
}
