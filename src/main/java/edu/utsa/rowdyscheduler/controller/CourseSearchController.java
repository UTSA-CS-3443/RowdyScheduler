package edu.utsa.rowdyscheduler.controller;

import edu.utsa.rowdyscheduler.model.Course;
import edu.utsa.rowdyscheduler.model.Searchable;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** find-classes-view.fxml - READ: search and filter the course catalog. */
public class CourseSearchController extends BaseController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> dayFilter;
    @FXML private ComboBox<String> timeFilter;
    @FXML private ComboBox<String> campusFilter;
    @FXML private CheckBox openOnlyBox;
    @FXML private TableView<Course> courseTable;
    @FXML private Label resultLabel;

    /**
     * initialize() runs automatically right after the FXML is loaded (before setContext),
     * so it's the place for setup that does NOT need data: columns and filter choices.
     */
    @FXML
    private void initialize() {
        addColumn(courseTable, "Section", c -> c.getCourseId());
        addColumn(courseTable, "Title", c -> c.getTitle());
        addColumn(courseTable, "Days", c -> c.getDays());
        addColumn(courseTable, "Time", c -> c.getTimeText());
        addColumn(courseTable, "Campus", c -> c.getLocation().getCampus());
        addColumn(courseTable, "Professor", c -> c.getProfessor().getName());
        addColumn(courseTable, "Rating", c -> c.getProfessor().getRatingText());
        addColumn(courseTable, "Seats", c -> c.isOpen() ? String.valueOf(c.getSeatsOpen()) : "FULL");
        addColumn(courseTable, "Difficulty", c -> c.getDifficulty() + " / 5");
        courseTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);   // columns fill the width

        dayFilter.getItems().setAll("Any day", "Mon", "Tue", "Wed", "Thu", "Fri");
        timeFilter.getItems().setAll("Any time", "Morning (before 12)", "Afternoon (12-5)", "Evening (after 5)");
        campusFilter.getItems().setAll("Any campus", "Main Campus", "Downtown Campus");
        dayFilter.setValue("Any day");
        timeFilter.setValue("Any time");
        campusFilter.setValue("Any campus");

        // Double-clicking a row opens its details.
        courseTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) onOpenDetails();
        });
    }

    /** Shows the full catalog (with the default filters) when the screen opens. */
    @Override
    public void refresh() {
        onFilter();
    }

    /** Search button: same as changing a filter. */
    @FXML
    private void onSearch() {
        onFilter();
    }

    /** Applies the search text and every filter, then shows what is left. */
    @FXML
    private void onFilter() {
        // Step 1: keyword search - uses the Searchable interface.
        List<Course> results = Searchable.filter(dataManager.getCourses(), searchField.getText());

        // Step 2: remove courses that fail a filter.
        List<Course> kept = new ArrayList<>();
        for (Course c : results) {
            if (passesDay(c) && passesTime(c) && passesCampus(c) && (!openOnlyBox.isSelected() || c.isOpen())) {
                kept.add(c);
            }
        }
        courseTable.getItems().setAll(kept);
        resultLabel.setText(kept.size() + " sections found. Double-click a row to see details.");
    }

    /** @return true if the course meets on the day picked in the day filter (or "Any day") */
    private boolean passesDay(Course c) {
        int index = dayFilter.getSelectionModel().getSelectedIndex();   // 0 = "Any day", 1 = Mon ...
        if (index <= 0) return true;
        char letter = "MTWRF".charAt(index - 1);                        // R means Thursday
        return c.getDays().indexOf(letter) != -1;
    }

    /** @return true if the course starts in the picked part of the day (morning, afternoon, evening) */
    private boolean passesTime(Course c) {
        LocalTime start = c.getStartTime();
        String choice = timeFilter.getValue();
        if (choice.startsWith("Morning")) return start.isBefore(LocalTime.NOON);
        if (choice.startsWith("Afternoon")) return !start.isBefore(LocalTime.NOON) && start.isBefore(LocalTime.of(17, 0));
        if (choice.startsWith("Evening")) return !start.isBefore(LocalTime.of(17, 0));
        return true;
    }

    /** @return true if the course is on the picked campus (or "Any campus") */
    private boolean passesCampus(Course c) {
        String choice = campusFilter.getValue();
        return choice.equals("Any campus") || c.getLocation().getCampus().equals(choice);
    }

    /** Open Details button / double-click: shows the selected section on the Class Details screen. */
    @FXML
    private void onOpenDetails() {
        Course selected = courseTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Pick a class in the table first.");
            return;
        }
        CourseDetailsController details = (CourseDetailsController) main.loadView("class-details-view.fxml");
        details.showCourse(selected);
    }
}
