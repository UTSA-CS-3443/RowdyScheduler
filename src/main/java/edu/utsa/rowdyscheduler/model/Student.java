package edu.utsa.rowdyscheduler.model;

import java.util.ArrayList;
import java.util.List;

/**
 * A student planning classes. A Student OWNS its Schedule, DegreeProgress and Reminders.
 */
public class Student extends User {

    private String major;
    private String preferredDays;     // letters like "MWF" or "TR"
    private String preferredCampus;   // "Main Campus" or "Downtown Campus"
    private Schedule schedule;
    private DegreeProgress progress;
    private final List<Reminder> reminders = new ArrayList<>();

    public Student(String userId, String username, String passwordHash, String email,
                   String major, String preferredDays, String preferredCampus) {
        super(userId, username, passwordHash, email);   // let User store the login data
        this.major = major;
        this.preferredDays = preferredDays;
        this.preferredCampus = preferredCampus;
    }

    @Override
    public String getRole() {
        return "STUDENT";
    }

    /** Adds a reminder to this student. */
    public void addReminder(Reminder reminder) { reminders.add(reminder); }
    /** Removes a reminder from this student. */
    public void removeReminder(Reminder reminder) { reminders.remove(reminder); }

    public Schedule getSchedule() { return schedule; }
    public void setSchedule(Schedule schedule) { this.schedule = schedule; }

    public DegreeProgress getProgress() { return progress; }
    public void setProgress(DegreeProgress progress) { this.progress = progress; }

    public List<Reminder> getReminders() { return reminders; }

    public String getMajor() { return major; }
    public String getPreferredDays() { return preferredDays; }
    public void setPreferredDays(String preferredDays) { this.preferredDays = preferredDays; }
    public String getPreferredCampus() { return preferredCampus; }
    public void setPreferredCampus(String preferredCampus) { this.preferredCampus = preferredCampus; }
}
