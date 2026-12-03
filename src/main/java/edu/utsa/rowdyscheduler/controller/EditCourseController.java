package edu.utsa.rowdyscheduler.controller;

import edu.utsa.rowdyscheduler.model.Course;
import edu.utsa.rowdyscheduler.model.Schedule;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;

/**
 * edit-course-view.fxml - UPDATE a planned class:
 * switch to another section (different days / time) and edit the class note.
 */
public class EditCourseController extends BaseController {

    @FXML private Label titleLabel;
    @FXML private VBox sectionBox;          // radio buttons are added here in code
    @FXML private TextArea notesField;

    private final ToggleGroup dayChoices = new ToggleGroup();   // only one radio button can be picked
    private Course course;                                      // the section currently planned

    /**
     * Called by the Schedule screen: lists every section of this course so the student can switch,
     * and shows their note for it.
     */
    public void editCourse(Course course) {
        this.course = course;
        Schedule schedule = student.getSchedule();
        titleLabel.setText("Edit " + course.getCode() + "  •  " + course.getTitle());
        notesField.setText(schedule.getNote(course.getCourseId()));

        // One radio button per section of this course.
        sectionBox.getChildren().clear();
        for (Course section : dataManager.getSections(course.getCode())) {
            String text = section.getCourseId() + "   " + section.getDays() + "  " + section.getTimeText()
                    + "   " + section.getProfessor().getName() + "   " + section.getLocation().getCampus();
            RadioButton radio = new RadioButton(text);
            radio.setToggleGroup(dayChoices);
            radio.setUserData(section);                         // remember which section this button is

            if (section == course) {
                radio.setSelected(true);
                radio.setText(text + "   (current)");
            } else if (!section.isOpen()) {
                radio.setDisable(true);
                radio.setText(text + "   (full)");
            }
            sectionBox.getChildren().add(radio);
        }
    }

    /** Save button: swaps to the chosen section (if it fits) and saves the note to schedules.json (Update). */
    @FXML
    private void onSaveChanges() {
        Schedule schedule = student.getSchedule();
        Course chosen = (Course) dayChoices.getSelectedToggle().getUserData();
        String note = notesField.getText();

        if (chosen != course) {
            // Swap sections: take the old one out, try the new one, put the old one back if it fails.
            schedule.removeCourse(course.getCourseId());
            if (!schedule.addCourse(chosen)) {
                Course conflict = schedule.findConflict(chosen);
                schedule.addCourse(course);
                schedule.setNote(course.getCourseId(), note);
                showAlert("Can't switch: " + chosen.getCourseId() + " conflicts with "
                        + (conflict == null ? "another class" : conflict.getCourseId()) + ".");
                return;
            }
        }
        schedule.setNote(chosen.getCourseId(), note);
        dataManager.saveSchedules();
        main.loadView("schedule-view.fxml");
    }

    /** Cancel button: goes back to the schedule without saving. */
    @FXML
    private void onCancel() {
        main.loadView("schedule-view.fxml");
    }
}
