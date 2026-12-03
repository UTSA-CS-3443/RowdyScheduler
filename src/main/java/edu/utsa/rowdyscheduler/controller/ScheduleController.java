package edu.utsa.rowdyscheduler.controller;

import edu.utsa.rowdyscheduler.model.Course;
import edu.utsa.rowdyscheduler.model.Schedule;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;

/**
 * schedule-view.fxml - the Schedule Builder.
 * Draws a weekly grid and lets the student edit (UPDATE), remove (DELETE) and save classes.
 */
public class ScheduleController extends BaseController {

    // The grid shows 8:00 to 21:00 in 30-minute rows.
    private static final int FIRST_HOUR = 8;
    private static final int ROWS = 26;
    private static final String DAY_LETTERS = "MTWRF";
    private static final String[] DAY_NAMES = {"Mon", "Tue", "Wed", "Thu", "Fri"};

    @FXML private GridPane scheduleGrid;
    @FXML private ListView<Course> plannedList;
    @FXML private Label termLabel;

    /** Draws the weekly grid (one block per class meeting) and the list of planned classes. */
    @Override
    public void refresh() {
        Schedule schedule = student.getSchedule();
        termLabel.setText(schedule.getTerm() + "  •  " + schedule.getCourses().size() + " classes  •  "
                + schedule.getTotalCredits() + " credits");
        plannedList.getItems().setAll(schedule.getCourses());
        plannedList.setPlaceholder(new Label("No classes yet. Click \"+ Add Class\"."));
        drawGrid(schedule);
    }

    /** Clears the grid and draws the day headers, the time labels and one block per class meeting. */
    private void drawGrid(Schedule schedule) {
        scheduleGrid.getChildren().clear();
        scheduleGrid.getColumnConstraints().clear();
        scheduleGrid.getRowConstraints().clear();

        // Column 0 = times, columns 1-5 = Mon-Fri.
        scheduleGrid.getColumnConstraints().add(new ColumnConstraints(55));
        for (int d = 0; d < 5; d++) {
            ColumnConstraints dayColumn = new ColumnConstraints();
            dayColumn.setHgrow(Priority.ALWAYS);
            dayColumn.setPercentWidth(18);
            scheduleGrid.getColumnConstraints().add(dayColumn);
        }
        // Row 0 = day names, rows 1-26 = half hours.
        for (int r = 0; r <= ROWS; r++) {
            scheduleGrid.getRowConstraints().add(new RowConstraints(20));
        }

        for (int d = 0; d < 5; d++) {
            Label header = new Label(DAY_NAMES[d]);
            header.getStyleClass().add("grid-header");
            scheduleGrid.add(header, d + 1, 0);
        }
        for (int r = 0; r < ROWS; r++) {
            if (r % 2 == 0) {                                    // label only on the hour
                Label time = new Label((FIRST_HOUR + r / 2) + ":00");
                time.getStyleClass().add("grid-time");
                scheduleGrid.add(time, 0, r + 1);
            }
            for (int d = 0; d < 5; d++) {                        // empty background cell
                Pane cell = new Pane();
                cell.getStyleClass().add("grid-cell");
                scheduleGrid.add(cell, d + 1, r + 1);
            }
        }

        // One colored block for every day a class meets.
        for (Course c : schedule.getCourses()) {
            int startRow = minutesFromFirstHour(c.getStartTime().getHour(), c.getStartTime().getMinute()) / 30;
            int endRow = (int) Math.ceil(minutesFromFirstHour(c.getEndTime().getHour(), c.getEndTime().getMinute()) / 30.0);
            for (char day : c.getDays().toCharArray()) {
                int column = DAY_LETTERS.indexOf(day) + 1;
                if (column == 0) continue;                       // not a weekday letter
                Label block = new Label(c.getCourseId() + "\n" + c.getTimeText());
                block.getStyleClass().add("course-block");
                block.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                block.setOnMouseClicked(e -> plannedList.getSelectionModel().select(c));   // click = select
                scheduleGrid.add(block, column, startRow + 1, 1, Math.max(1, endRow - startRow));
            }
        }
    }

    /** Converts a clock time into minutes after the grid's first hour, used to place a block vertically. */
    private int minutesFromFirstHour(int hour, int minute) {
        return Math.max(0, (hour - FIRST_HOUR) * 60 + minute);
    }

    /** Edit Selected button: opens the Edit screen for the selected class. */
    @FXML
    private void onEditSelected() {
        Course selected = plannedList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Select a class first (click it in the grid or the list).");
            return;
        }
        EditCourseController edit = (EditCourseController) main.loadView("edit-course-view.fxml");
        edit.editCourse(selected);
    }

    /** Delete Selected button: asks for confirmation on the Delete Confirmation screen. */
    @FXML
    private void onDeleteSelected() {
        Course selected = plannedList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Select a class first (click it in the grid or the list).");
            return;
        }
        DeleteConfirmController delete = (DeleteConfirmController) main.loadView("delete-confirm-view.fxml");
        delete.confirmRemove(selected);
    }

    /** Save Schedule button: writes schedules.json. */
    @FXML
    private void onSaveSchedule() {
        dataManager.saveSchedules();
        showAlert("Schedule saved to schedules.json.");
    }

    /** DELETE the whole schedule (every class), after asking first. */
    @FXML
    private void onClearSchedule() {
        if (confirm("Remove ALL classes from your schedule?")) {
            student.getSchedule().clear();
            dataManager.saveSchedules();
            refresh();
        }
    }
}
