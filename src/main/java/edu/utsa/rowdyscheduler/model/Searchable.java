package edu.utsa.rowdyscheduler.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Anything the user can search for (a Course or a Professor).
 * Because both classes "implement Searchable", one search method works on either one.
 */
public interface Searchable {

    /** Returns true if this object matches the text the user typed. */
    boolean matches(String query);

    /**
     * One search routine for ANY Searchable list (polymorphism).
     * Example: Searchable.filter(allCourses, "cs34") returns only the courses that match.
     */
    static <T extends Searchable> List<T> filter(List<T> items, String query) {
        List<T> results = new ArrayList<>();
        for (T item : items) {
            if (item.matches(query)) {
                results.add(item);
            }
        }
        return results;
    }
}
