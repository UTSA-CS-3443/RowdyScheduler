package edu.utsa.rowdyscheduler.model;

import java.time.LocalDate;

/** A dated item like "Registration opens" or "Payment deadline". */
public class Reminder {

    private final String title;
    private final LocalDate dueDate;
    private final String type;   // registration, advising, payment or other

    /**
     * Creates a reminder.
     * @param type registration, advising, payment or other
     */
    public Reminder(String title, LocalDate dueDate, String type) {
        this.title = title;
        this.dueDate = dueDate;
        this.type = type;
    }

    /** True if the date is today or later. */
    public boolean isUpcoming() {
        return !dueDate.isBefore(LocalDate.now());
    }

    public String getTitle() { return title; }
    public LocalDate getDueDate() { return dueDate; }
    public String getType() { return type; }

    /** Example: "2026-10-19  Registration opens  [registration]" */
    @Override
    public String toString() {
        return dueDate + "  " + title + "  [" + type + "]" + (isUpcoming() ? "" : "  (past)");
    }
}
