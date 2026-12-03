package edu.utsa.rowdyscheduler.model;

import java.time.LocalTime;

/**
 * One class SECTION, for example "CS3443-01" (course CS3443, section 01).
 * It is taught by one Professor and meets at one Location.
 */
public class Course implements Searchable {

    private final String courseId;   // never changes, it identifies the section
    private String title;
    private int credits;
    private String days;             // letters M T W R F, e.g. "MW" or "TR"
    private LocalTime startTime;
    private LocalTime endTime;
    private Location location;
    private Professor professor;
    private int seatsOpen;
    private double difficulty;       // 1.0 (easy) to 5.0 (hard)

    public Course(String courseId, String title, int credits, String days,
                  LocalTime startTime, LocalTime endTime, Location location,
                  Professor professor, int seatsOpen, double difficulty) {
        this.courseId = courseId;
        this.title = title;
        this.credits = credits;
        this.days = days;
        this.startTime = startTime;
        this.endTime = endTime;
        this.location = location;
        this.professor = professor;
        this.seatsOpen = seatsOpen;
        this.difficulty = difficulty;
    }

    /** The course code without the section: "CS3443-01" becomes "CS3443". */
    public String getCode() {
        int dash = courseId.indexOf('-');
        return dash == -1 ? courseId : courseId.substring(0, dash);
    }

    /** Search by course ID, title or professor name. */
    @Override
    public boolean matches(String query) {
        String q = query.toLowerCase().trim();
        return courseId.toLowerCase().contains(q)
                || title.toLowerCase().contains(q)
                || professor.matches(q);
    }

    /**
     * Two classes conflict if they share at least one day AND their times overlap.
     * Times overlap when each one starts before the other one ends.
     */
    public boolean conflictsWith(Course other) {
        boolean shareADay = false;
        for (char day : days.toCharArray()) {
            if (other.days.indexOf(day) != -1) {
                shareADay = true;
            }
        }
        boolean timesOverlap = startTime.isBefore(other.endTime) && other.startTime.isBefore(endTime);
        return shareADay && timesOverlap;
    }

    /** True if there is at least one seat left. */
    public boolean isOpen() {
        return seatsOpen > 0;
    }

    /** Example: "10:00 - 11:15" */
    public String getTimeText() {
        return startTime + " - " + endTime;
    }

    /** Used by the admin UPDATE: copy every value except the ID from another course. */
    public void copyFrom(Course other) {
        this.title = other.title;
        this.credits = other.credits;
        this.days = other.days;
        this.startTime = other.startTime;
        this.endTime = other.endTime;
        this.location = other.location;
        this.professor = other.professor;
        this.seatsOpen = other.seatsOpen;
        this.difficulty = other.difficulty;
    }

    public String getCourseId() { return courseId; }
    public String getTitle() { return title; }
    public int getCredits() { return credits; }
    public String getDays() { return days; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public Location getLocation() { return location; }
    public Professor getProfessor() { return professor; }
    public int getSeatsOpen() { return seatsOpen; }
    public double getDifficulty() { return difficulty; }

    /** How a course looks inside a ListView, e.g. "CS3443-01  Application Programming  (MW 10:00 - 11:15)" */
    @Override
    public String toString() {
        return courseId + "  " + title + "  (" + days + " " + getTimeText() + ")";
    }
}
