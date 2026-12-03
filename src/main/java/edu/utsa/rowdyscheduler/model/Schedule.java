package edu.utsa.rowdyscheduler.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The classes one student plans for one term (e.g. "Fall 2027").
 * The course list is private: other classes must use addCourse / removeCourse,
 * so the "no time conflicts" rule can never be skipped (encapsulation).
 */
public class Schedule {

    private final String scheduleId;
    private final String term;
    private final List<Course> courses = new ArrayList<>();
    private final Map<String, String> notes = new HashMap<>();   // courseId -> the student's note

    /** Creates an empty schedule for one term. */
    public Schedule(String scheduleId, String term) {
        this.scheduleId = scheduleId;
        this.term = term;
    }

    /** Adds the course only if it is allowed. Returns true if it was added. */
    public boolean addCourse(Course course) {
        if (hasConflict(course) || hasSameCourse(course)) {
            return false;
        }
        courses.add(course);
        return true;
    }

    /** Removes the course with this ID (and its note). */
    public void removeCourse(String courseId) {
        courses.removeIf(c -> c.getCourseId().equals(courseId));
        notes.remove(courseId);
    }

    /** Removes every class - used by "Clear Schedule". */
    public void clear() {
        courses.clear();
        notes.clear();
    }

    /** True if the new course overlaps in time with a course already in the schedule. */
    public boolean hasConflict(Course newCourse) {
        return findConflict(newCourse) != null;
    }

    /** Returns the course that clashes with newCourse, or null if there is none. */
    public Course findConflict(Course newCourse) {
        for (Course c : courses) {
            if (!c.getCourseId().equals(newCourse.getCourseId()) && c.conflictsWith(newCourse)) {
                return c;
            }
        }
        return null;
    }

    /** True if another section of the same course (same code) is already planned. */
    public boolean hasSameCourse(Course newCourse) {
        for (Course c : courses) {
            if (c.getCode().equals(newCourse.getCode())) {
                return true;
            }
        }
        return false;
    }

    public int getTotalCredits() {
        int total = 0;
        for (Course c : courses) {
            total += c.getCredits();
        }
        return total;
    }

    /** Returns a COPY of the list, so nobody can add to it without the rules above. */
    public List<Course> getCourses() {
        return new ArrayList<>(courses);
    }

    public String getNote(String courseId) {
        return notes.getOrDefault(courseId, "");
    }

    public void setNote(String courseId, String note) {
        if (note == null || note.isBlank()) {
            notes.remove(courseId);
        } else {
            notes.put(courseId, note.trim());
        }
    }

    public Map<String, String> getNotes() { return notes; }
    public String getScheduleId() { return scheduleId; }
    public String getTerm() { return term; }
}
