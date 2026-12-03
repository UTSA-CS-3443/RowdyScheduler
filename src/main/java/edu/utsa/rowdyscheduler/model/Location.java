package edu.utsa.rowdyscheduler.model;

/** Where a class meets: building, room and campus. */
public class Location {

    private final String building;   // e.g. "NPB"
    private final String room;       // e.g. "1.238"
    private final String campus;     // "Main Campus" or "Downtown Campus"

    /** Creates a location, for example ("NPB", "1.238", "Main Campus"). */
    public Location(String building, String room, String campus) {
        this.building = building;
        this.room = room;
        this.campus = campus;
    }

    /** Example: "NPB 1.238 (Main Campus)" */
    public String getDisplayName() {
        return building + " " + room + " (" + campus + ")";
    }

    public String getBuilding() { return building; }
    public String getRoom() { return room; }
    public String getCampus() { return campus; }
}
