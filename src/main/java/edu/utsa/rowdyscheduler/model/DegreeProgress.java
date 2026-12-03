package edu.utsa.rowdyscheduler.model;

import java.util.ArrayList;
import java.util.List;

/**
 * How far a student is toward graduating: completed and in-progress classes,
 * credits earned, and the required course codes that are still left.
 */
public class DegreeProgress {

    private final String degreeName;
    private final int creditsRequired;
    private final List<String> requiredCodes;        // course codes the degree needs, e.g. "CS3443"
    private final List<Course> completed;            // sections already passed
    private final List<Course> inProgress;           // sections being taken right now

    public DegreeProgress(String degreeName, int creditsRequired, List<String> requiredCodes,
                          List<Course> completed, List<Course> inProgress) {
        this.degreeName = degreeName;
        this.creditsRequired = creditsRequired;
        this.requiredCodes = requiredCodes;
        this.completed = completed;
        this.inProgress = inProgress;
    }

    /** Adds up the credits of every completed class. */
    public int getCreditsEarned() {
        int total = 0;
        for (Course c : completed) {
            total += c.getCredits();
        }
        return total;
    }

    /** A number from 0.0 to 1.0, which is exactly what a JavaFX ProgressBar wants. */
    public double getPercentComplete() {
        if (creditsRequired == 0) {
            return 0;
        }
        return Math.min(1.0, (double) getCreditsEarned() / creditsRequired);
    }

    /** Required course codes that are not completed and not in progress yet. */
    public List<String> getRemaining() {
        List<String> remaining = new ArrayList<>();
        for (String code : requiredCodes) {
            if (!hasTaken(code)) {
                remaining.add(code);
            }
        }
        return remaining;
    }

    /** True if a section of this course code is completed or in progress. */
    public boolean hasTaken(String code) {
        for (Course c : completed) {
            if (c.getCode().equals(code)) return true;
        }
        for (Course c : inProgress) {
            if (c.getCode().equals(code)) return true;
        }
        return false;
    }

    public String getDegreeName() { return degreeName; }
    public int getCreditsRequired() { return creditsRequired; }
    public List<String> getRequiredCodes() { return requiredCodes; }
    public List<Course> getCompleted() { return completed; }
    public List<Course> getInProgress() { return inProgress; }
}
