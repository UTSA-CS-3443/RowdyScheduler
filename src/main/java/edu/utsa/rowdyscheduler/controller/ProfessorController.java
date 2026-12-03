package edu.utsa.rowdyscheduler.controller;

import edu.utsa.rowdyscheduler.model.Course;
import edu.utsa.rowdyscheduler.model.Professor;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import edu.utsa.rowdyscheduler.model.Review;

import java.util.ArrayList;
import java.util.List;

/** professor-view.fxml - READ: a professor's rating, reviews and the classes they teach. */
public class ProfessorController extends BaseController {

    @FXML private ComboBox<Professor> professorChoice;
    @FXML private Label initialsLabel;
    @FXML private Label nameLabel;
    @FXML private Label ratingLabel;
    @FXML private Label teachesLabel;
    @FXML private ListView<Review> reviewList;
    @FXML private Button backButton;

    private Course fromCourse;   // the class we came from (so "Back to Class" knows where to go)

    /** Fills the professor drop-down and shows the first professor. */
    @Override
    public void refresh() {
        professorChoice.getItems().setAll(dataManager.getProfessors());
        professorChoice.setValue(dataManager.getProfessors().get(0));
        display(professorChoice.getValue());
    }

    /** Opens a specific professor. Called from the Class Details screen. */
    public void showProfessor(String professorId, Course fromCourse) {
        Professor professor = dataManager.findProfessor(professorId);
        professorChoice.setValue(professor);   // this also fires onPickProfessor()
        this.fromCourse = fromCourse;
        display(professor);
    }

    /** Runs when the user picks a different professor in the drop-down. */
    @FXML
    private void onPickProfessor() {
        fromCourse = null;
        display(professorChoice.getValue());
    }

    /** Shows one professor: initials, department, average rating and every review. */
    private void display(Professor p) {
        if (p == null) return;
        // Initials for the round "avatar", e.g. "Dr. Morgan Lee" -> "ML"
        String[] words = p.getName().replace("Dr. ", "").replace("Prof. ", "").split(" ");
        String initials = "";
        for (String w : words) initials += w.charAt(0);
        initialsLabel.setText(initials);

        nameLabel.setText(p.getName() + "\n" + p.getDepartment());
        ratingLabel.setText("Student rating: " + p.getRatingText());

        List<String> sections = new ArrayList<>();
        for (Course c : dataManager.getCourses()) {
            if (c.getProfessor() == p) sections.add(c.getCourseId());
        }
        teachesLabel.setText("Teaching this term: " + (sections.isEmpty() ? "none" : String.join(", ", sections)));

        reviewList.getItems().setAll(p.getReviews());
        reviewList.setPlaceholder(new Label("No reviews yet."));

        backButton.setVisible(fromCourse != null);
    }

    /** Back button: returns to the Class Details screen this page was opened from. */
    @FXML
    private void onBackToClass() {
        CourseDetailsController details = (CourseDetailsController) main.loadView("class-details-view.fxml");
        details.showCourse(fromCourse);
    }
}
