package edu.utsa.rowdyscheduler.controller;

import edu.utsa.rowdyscheduler.model.Course;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/** delete-confirm-view.fxml - DELETE: asks "are you sure?" before removing a planned class. */
public class DeleteConfirmController extends BaseController {

    @FXML private Label questionLabel;

    private Course course;

    /** Called by the Schedule screen to say which class the student wants to remove. */
    public void confirmRemove(Course course) {
        this.course = course;
        questionLabel.setText("Remove " + course.getCourseId() + " (" + course.getTitle() + ")?");
    }

    /** Yes button: removes the class, saves schedules.json and goes back to the schedule (Delete). */
    @FXML
    private void onConfirmRemove() {
        student.getSchedule().removeCourse(course.getCourseId());
        dataManager.saveSchedules();
        main.loadView("schedule-view.fxml");
    }

    /** Cancel button: goes back to the schedule without changing anything. */
    @FXML
    private void onCancel() {
        main.loadView("schedule-view.fxml");
    }
}
