package edu.utsa.rowdyscheduler.controller;

import edu.utsa.rowdyscheduler.model.Course;
import edu.utsa.rowdyscheduler.model.DegreeProgress;
import edu.utsa.rowdyscheduler.model.Reminder;
import edu.utsa.rowdyscheduler.model.Schedule;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** dashboard-view.fxml - the home screen: greeting, schedule, degree progress and upcoming dates. */
public class DashboardController extends BaseController {

    @FXML private Label greetingLabel;
    @FXML private Label scheduleSummaryLabel;
    @FXML private Label degreeSummaryLabel;
    @FXML private ListView<Reminder> upcomingList;
    @FXML private ListView<Course> scheduleList;
    @FXML private ComboBox<String> prefDaysChoice;
    @FXML private ComboBox<String> prefCampusChoice;

    /** Fills the dashboard: greeting, schedule and degree summaries, upcoming reminders and saved preferences. */
    @Override
    public void refresh() {
        // Greeting changes with the time of day.
        int hour = LocalTime.now().getHour();
        String partOfDay = hour < 12 ? "morning" : (hour < 17 ? "afternoon" : "evening");
        greetingLabel.setText("Good " + partOfDay + ", " + student.getUsername());

        Schedule schedule = student.getSchedule();
        scheduleSummaryLabel.setText(schedule.getTerm() + ": " + schedule.getCourses().size()
                + " classes, " + schedule.getTotalCredits() + " credits");
        scheduleList.getItems().setAll(schedule.getCourses());

        DegreeProgress progress = student.getProgress();
        degreeSummaryLabel.setText(progress.getCreditsEarned() + " of " + progress.getCreditsRequired()
                + " credits (" + Math.round(progress.getPercentComplete() * 100) + "% complete)");

        // Only reminders that are today or later, sorted by date.
        List<Reminder> upcoming = new ArrayList<>();
        for (Reminder r : student.getReminders()) {
            if (r.isUpcoming()) upcoming.add(r);
        }
        upcoming.sort(Comparator.comparing(Reminder::getDueDate));
        upcomingList.getItems().setAll(upcoming);
        upcomingList.setPlaceholder(new Label("No upcoming dates. Add some on the Reminders screen."));

        prefDaysChoice.getItems().setAll("MWF", "MW", "TR", "MTWRF");
        prefDaysChoice.setValue(student.getPreferredDays());
        prefCampusChoice.getItems().setAll("Main Campus", "Downtown Campus");
        prefCampusChoice.setValue(student.getPreferredCampus());
    }

    /** UPDATE: saves the student's preferred days and campus to students.json. */
    @FXML
    private void onSavePreferences() {
        student.setPreferredDays(prefDaysChoice.getValue());
        student.setPreferredCampus(prefCampusChoice.getValue());
        dataManager.saveStudents();
        showAlert("Preferences saved. Class Details will now check classes against them.");
    }
}
