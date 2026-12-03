package edu.utsa.rowdyscheduler.controller;

import edu.utsa.rowdyscheduler.model.Admin;
import edu.utsa.rowdyscheduler.model.Course;
import edu.utsa.rowdyscheduler.model.Location;
import edu.utsa.rowdyscheduler.model.Professor;
import edu.utsa.rowdyscheduler.model.Student;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalTime;

/**
 * admin-view.fxml - only for ADMIN accounts.
 * Full CRUD on the course catalog (courses.csv): Create, Read (the table), Update, Delete.
 */
public class AdminController extends BaseController {

    @FXML private TableView<Course> courseTable;
    @FXML private TextField idField, titleField, creditsField, daysField, startField, endField;
    @FXML private TextField buildingField, roomField, seatsField, difficultyField;
    @FXML private ComboBox<String> campusChoice;
    @FXML private ComboBox<Professor> professorChoice;

    /**
     * Runs once after the FXML loads: builds the table columns, fills the campus list
     * and copies a clicked row into the form.
     */
    @FXML
    private void initialize() {
        addColumn(courseTable, "Section", c -> c.getCourseId());
        addColumn(courseTable, "Title", c -> c.getTitle());
        addColumn(courseTable, "Days", c -> c.getDays());
        addColumn(courseTable, "Time", c -> c.getTimeText());
        addColumn(courseTable, "Location", c -> c.getLocation().getDisplayName());
        addColumn(courseTable, "Professor", c -> c.getProfessor().getName());
        addColumn(courseTable, "Seats", c -> String.valueOf(c.getSeatsOpen()));
        courseTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        campusChoice.getItems().setAll("Main Campus", "Downtown Campus");

        // Clicking a row copies that course into the form so it can be edited.
        courseTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, c) -> {
            if (c != null) fillForm(c);
        });
    }

    /** Reloads the course table and professor list from DataManager (Read). */
    @Override
    public void refresh() {
        courseTable.getItems().setAll(dataManager.getCourses());
        professorChoice.getItems().setAll(dataManager.getProfessors());
    }

    /** The logged-in user as an Admin (only admins can open this screen). */
    private Admin admin() {
        return (Admin) user;
    }

    /** Create button: adds the course in the form to the catalog and saves courses.csv. */
    @FXML
    private void onCreate() {
        Course c = readForm();
        if (c == null) return;
        if (!admin().createCourse(dataManager.getCourses(), c)) {
            showAlert(c.getCourseId() + " already exists. Use Update instead.");
            return;
        }
        dataManager.saveCourses();
        refresh();
        showAlert("Created " + c.getCourseId() + ".");
    }

    /** Update button: replaces the course with the same section ID and saves courses.csv. */
    @FXML
    private void onUpdate() {
        Course c = readForm();
        if (c == null) return;
        if (!admin().updateCourse(dataManager.getCourses(), c)) {
            showAlert(c.getCourseId() + " does not exist. Use Create instead.");
            return;
        }
        dataManager.saveCourses();
        refresh();
        showAlert("Updated " + c.getCourseId() + ".");
    }

    /**
     * Delete button: removes the selected course from the catalog and from every student schedule,
     * then saves courses.csv and schedules.json. Refuses if the course is in a student's degree history.
     */
    @FXML
    private void onDelete() {
        Course selected = dataManager.findCourse(idField.getText().trim());
        if (selected == null) {
            showAlert("Pick a course in the table first.");
            return;
        }
        // Don't delete a class that is part of a student's degree history - their credits would vanish.
        for (Student s : dataManager.getStudents()) {
            if (s.getProgress().getCompleted().contains(selected) || s.getProgress().getInProgress().contains(selected)) {
                showAlert("Can't delete " + selected.getCourseId() + ": it is in " + s.getUsername() + "'s degree history.");
                return;
            }
        }
        if (!confirm("Delete " + selected.getCourseId() + "? It will also be removed from every student's schedule.")) {
            return;
        }
        admin().deleteCourse(dataManager.getCourses(), selected.getCourseId());
        for (Student s : dataManager.getStudents()) {
            s.getSchedule().removeCourse(selected.getCourseId());
        }
        dataManager.saveCourses();
        dataManager.saveSchedules();
        onClearForm();
        refresh();
    }

    /** Clear Form link: empties every field and deselects the table row. */
    @FXML
    private void onClearForm() {
        for (TextField f : new TextField[]{idField, titleField, creditsField, daysField, startField, endField,
                buildingField, roomField, seatsField, difficultyField}) {
            f.clear();
        }
        campusChoice.setValue(null);
        professorChoice.setValue(null);
        courseTable.getSelectionModel().clearSelection();
    }

    /** Copies one course into the form fields so the admin can edit it. */
    private void fillForm(Course c) {
        idField.setText(c.getCourseId());
        titleField.setText(c.getTitle());
        creditsField.setText(String.valueOf(c.getCredits()));
        daysField.setText(c.getDays());
        startField.setText(c.getStartTime().toString());
        endField.setText(c.getEndTime().toString());
        buildingField.setText(c.getLocation().getBuilding());
        roomField.setText(c.getLocation().getRoom());
        campusChoice.setValue(c.getLocation().getCampus());
        professorChoice.setValue(c.getProfessor());
        seatsField.setText(String.valueOf(c.getSeatsOpen()));
        difficultyField.setText(String.valueOf(c.getDifficulty()));
    }

    /** Reads the form into a new Course. Shows a message and returns null if something is wrong. */
    private Course readForm() {
        try {
            String id = idField.getText().trim().toUpperCase();
            String days = daysField.getText().trim().toUpperCase();
            LocalTime start = LocalTime.parse(startField.getText().trim());   // must look like 13:00
            LocalTime end = LocalTime.parse(endField.getText().trim());

            if (!id.matches("[A-Z]+\\d+-\\d+")) {
                showAlert("Section must look like CS3443-01.");
                return null;
            }
            if (days.isEmpty() || !days.matches("[MTWRF]+")) {
                showAlert("Days must use the letters M T W R F, for example MW or TR.");
                return null;
            }
            if (!end.isAfter(start)) {
                showAlert("End time must be after start time.");
                return null;
            }
            if (titleField.getText().isBlank() || campusChoice.getValue() == null || professorChoice.getValue() == null) {
                showAlert("Fill in the title, campus and professor.");
                return null;
            }
            Location location = new Location(buildingField.getText().trim(), roomField.getText().trim(), campusChoice.getValue());
            return new Course(id, titleField.getText().trim(), Integer.parseInt(creditsField.getText().trim()),
                    days, start, end, location, professorChoice.getValue(),
                    Integer.parseInt(seatsField.getText().trim()), Double.parseDouble(difficultyField.getText().trim()));
        } catch (Exception e) {
            showAlert("Check the form: times must look like 09:30, and credits, seats and difficulty must be numbers.");
            return null;
        }
    }
}
