package edu.utsa.rowdyscheduler.model;

import java.util.ArrayList;
import java.util.List;

/** A professor and the reviews students left about them. */
public class Professor implements Searchable {

    private final String professorId;   // e.g. "P001"
    private final String name;
    private final String department;
    private final List<Review> reviews = new ArrayList<>();

    /** Creates a professor with no reviews yet. */
    public Professor(String professorId, String name, String department) {
        this.professorId = professorId;
        this.name = name;
        this.department = department;
    }

    /** Adds one student review (used while reading professors.csv). */
    public void addReview(Review review) {
        reviews.add(review);
    }

    /** Average of all ratings, or 0 if nobody has reviewed this professor yet. */
    public double getAverageRating() {
        if (reviews.isEmpty()) {
            return 0;
        }
        double total = 0;
        for (Review r : reviews) {
            total += r.getRating();
        }
        return total / reviews.size();
    }

    /** Text for the screen, e.g. "4.3 / 5 (4 reviews)" or "No reviews yet". */
    public String getRatingText() {
        if (reviews.isEmpty()) {
            return "No reviews yet";
        }
        return String.format("%.1f / 5 (%d reviews)", getAverageRating(), reviews.size());
    }

    /** Searchable: true if the professor's name or department contains the search text. */
    @Override
    public boolean matches(String query) {
        String q = query.toLowerCase().trim();
        return name.toLowerCase().contains(q) || department.toLowerCase().contains(q);
    }

    public String getProfessorId() { return professorId; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public List<Review> getReviews() { return reviews; }

    @Override
    public String toString() {
        return name + " (" + department + ")";   // what a ComboBox shows
    }
}
