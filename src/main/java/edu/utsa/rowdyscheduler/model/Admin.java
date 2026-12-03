package edu.utsa.rowdyscheduler.model;

import java.util.List;

/**
 * A user with higher permissions. Admins can create, update and delete courses.
 * The methods change the course list they are given; DataManager saves it to the file afterwards.
 */
public class Admin extends User {

    private final String adminLevel;   // e.g. "Registrar"

    /** Creates an admin account. */
    public Admin(String userId, String username, String passwordHash, String email, String adminLevel) {
        super(userId, username, passwordHash, email);
        this.adminLevel = adminLevel;
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    /** CREATE: adds a new course. Returns false if that course ID already exists. */
    public boolean createCourse(List<Course> courses, Course newCourse) {
        if (findCourse(courses, newCourse.getCourseId()) != null) {
            return false;
        }
        courses.add(newCourse);
        return true;
    }

    /** UPDATE: copies the new values into the existing course with the same ID. */
    public boolean updateCourse(List<Course> courses, Course changed) {
        Course existing = findCourse(courses, changed.getCourseId());
        if (existing == null) {
            return false;
        }
        existing.copyFrom(changed);
        return true;
    }

    /** DELETE: removes the course with this ID. */
    public boolean deleteCourse(List<Course> courses, String courseId) {
        Course existing = findCourse(courses, courseId);
        if (existing == null) {
            return false;
        }
        courses.remove(existing);
        return true;
    }

    /** @return the course with this ID in the list (ignoring case), or null */
    private Course findCourse(List<Course> courses, String courseId) {
        for (Course c : courses) {
            if (c.getCourseId().equalsIgnoreCase(courseId)) {
                return c;
            }
        }
        return null;
    }

    public String getAdminLevel() { return adminLevel; }
}
