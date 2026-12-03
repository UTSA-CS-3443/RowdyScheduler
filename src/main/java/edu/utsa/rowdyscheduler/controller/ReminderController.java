package edu.utsa.rowdyscheduler.controller;

import edu.utsa.rowdyscheduler.model.Reminder;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** reminders-view.fxml - create, list and delete reminders (saved in students.json). */
public class ReminderController extends BaseController {

    @FXML private ListView<Reminder> reminderList;
    @FXML private TextField titleField;
    @FXML private DatePicker datePicker;
    @FXML private ComboBox<String> typeChoice;

    /** Runs once after the FXML loads: fills the reminder type choices. */
    @FXML
    private void initialize() {
        typeChoice.getItems().setAll("registration", "advising", "payment", "other");
        typeChoice.setValue("other");
    }

    /** Shows the student's reminders, soonest due date first. */
    @Override
    public void refresh() {
        List<Reminder> sorted = new ArrayList<>(student.getReminders());
        sorted.sort(Comparator.comparing(Reminder::getDueDate));
        reminderList.getItems().setAll(sorted);
        reminderList.setPlaceholder(new Label("No reminders yet."));
    }

    /** Add button: creates a reminder from the form and saves students.json (Create). */
    @FXML
    private void onNewReminder() {
        if (titleField.getText().isBlank() || datePicker.getValue() == null) {
            showAlert("Type a title and pick a date.");
            return;
        }
        student.addReminder(new Reminder(titleField.getText().trim(), datePicker.getValue(), typeChoice.getValue()));
        dataManager.saveStudents();
        titleField.clear();
        datePicker.setValue(null);
        refresh();
    }

    /** Delete button: removes the selected reminder and saves students.json (Delete). */
    @FXML
    private void onDeleteReminder() {
        Reminder selected = reminderList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Pick a reminder to delete.");
            return;
        }
        student.removeReminder(selected);
        dataManager.saveStudents();
        refresh();
    }
}
