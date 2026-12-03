package edu.utsa.rowdyscheduler.model;

/** One student's rating (1-5) and comment about a professor for one course. */
public class Review {

    private final String courseCode;   // course code WITHOUT the section, e.g. "CS3443"
    private final int rating;
    private final String comment;

    /**
     * Creates a review.
     * @param courseCode course code without a section, for example CS3443
     * @param rating 1 to 5
     */
    public Review(String courseCode, int rating, String comment) {
        this.courseCode = courseCode;
        this.rating = rating;
        this.comment = comment;
    }

    public String getCourseCode() { return courseCode; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }

    /** How a review looks in a list, e.g. "★★★★☆  CS3443 - Clear lectures" */
    @Override
    public String toString() {
        return "★".repeat(rating) + "☆".repeat(5 - rating) + "  " + courseCode + " - " + comment;
    }
}
