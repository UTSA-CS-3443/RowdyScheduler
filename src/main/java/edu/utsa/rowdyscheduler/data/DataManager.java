package edu.utsa.rowdyscheduler.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import edu.utsa.rowdyscheduler.model.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The ONLY class that reads and writes the data files.
 * Controllers never open files themselves - they ask the DataManager.
 *
 * Files (all inside the "data" folder):
 *   courses.csv, professors.csv, degrees.csv, degree_requirements.csv  -> read at startup
 *   students.json, schedules.json                                       -> read at startup AND saved after changes
 */
public class DataManager {

    public static final String TERM = "Fall 2027";   // the term every schedule is planned for

    private final Path folder;
    private final List<User> users = new ArrayList<>();          // students AND admins
    private final List<Course> courses = new ArrayList<>();
    private final List<Professor> professors = new ArrayList<>();
    private final Map<String, Integer> degreeCredits = new LinkedHashMap<>();    // degree name -> credits required (keeps file order)
    private final Map<String, List<String>> degreeRequired = new HashMap<>();    // degree name -> required codes
    private final List<String> warnings = new ArrayList<>();

    /** @param folderName folder holding the data files, relative to where the app was started (normally "data") */
    public DataManager(String folderName) {
        this.folder = Path.of(folderName);
    }

    // =====================================================================
    //  LOADING  (order matters: courses need professors, students need courses)
    // =====================================================================

    /**
     * Reads every data file. Order matters: professors before courses (a course needs its professor),
     * and courses before students and schedules (they refer to course IDs).
     * @throws IOException if a file is missing or unreadable
     */
    public void loadAll() throws IOException {
        loadProfessors();
        loadCourses();
        loadDegrees();
        loadStudents();
        loadSchedules();
        for (String w : warnings) {
            System.out.println("[data warning] " + w);
        }
    }

    /** professors.csv has ONE ROW PER REVIEW, so the same professor can appear on many rows. */
    private void loadProfessors() throws IOException {
        for (String[] row : readCsv("professors.csv")) {
            String id = row[0];
            Professor prof = findProfessor(id);
            if (prof == null) {                       // first time we see this professor
                prof = new Professor(id, row[1], row[2]);
                professors.add(prof);
            }
            if (!row[3].isEmpty() && !row[4].isEmpty()) {   // empty courseId/rating = no review yet
                prof.addReview(new Review(row[3], Integer.parseInt(row[4]), row[5]));
            }
        }
    }

    /** Reads courses.csv. Rows with an unknown professor are skipped with a [data warning]. */
    private void loadCourses() throws IOException {
        for (String[] row : readCsv("courses.csv")) {
            Professor prof = findProfessor(row[9]);
            if (prof == null) {
                warnings.add("courses.csv: " + row[0] + " has unknown professor " + row[9] + ", skipped");
                continue;
            }
            Location location = new Location(row[6], row[7], row[8]);
            courses.add(new Course(
                    row[0],                         // courseId
                    row[1],                         // title
                    Integer.parseInt(row[2]),       // credits
                    row[3],                         // days
                    LocalTime.parse(row[4]),        // startTime
                    LocalTime.parse(row[5]),        // endTime
                    location,
                    prof,
                    Integer.parseInt(row[10]),      // seatsOpen
                    Double.parseDouble(row[11])));  // difficulty
        }
    }

    /** Reads degrees.csv and degree_requirements.csv (used when a new student signs up). */
    private void loadDegrees() throws IOException {
        Map<String, String> idToName = new HashMap<>();
        for (String[] row : readCsv("degrees.csv")) {
            idToName.put(row[0], row[1]);
            degreeCredits.put(row[1], Integer.parseInt(row[2]));
            degreeRequired.put(row[1], new ArrayList<>());
        }
        for (String[] row : readCsv("degree_requirements.csv")) {
            String degreeName = idToName.get(row[0]);
            String category = row[1].toLowerCase();
            // Rows in "choose", "elective", "option" or "concentration" categories are OPTIONS, not required.
            boolean isOption = category.contains("choose") || category.contains("elective")
                    || category.contains("option") || category.contains("concentration");
            if (degreeName != null && !isOption) {
                degreeRequired.get(degreeName).add(row[2]);
            }
        }
    }

    /** Reads students.json into Student and Admin objects, including degree progress and reminders. */
    private void loadStudents() throws IOException {
        JsonArray array = readJson("students.json");
        for (JsonElement element : array) {
            JsonObject o = element.getAsJsonObject();
            String role = o.get("role").getAsString();

            if (role.equals("ADMIN")) {
                users.add(new Admin(text(o, "userId"), text(o, "username"), text(o, "passwordHash"),
                        text(o, "email"), text(o, "adminLevel")));
                continue;
            }

            Student s = new Student(text(o, "userId"), text(o, "username"), text(o, "passwordHash"),
                    text(o, "email"), text(o, "major"), text(o, "preferredDays"), text(o, "preferredCampus"));

            // Degree progress: the file stores course IDs, we turn them into real Course objects.
            JsonObject d = o.getAsJsonObject("degree");
            s.setProgress(new DegreeProgress(
                    text(d, "name"),
                    d.get("creditsRequired").getAsInt(),
                    toStringList(d.getAsJsonArray("requiredCodes")),
                    idsToCourses(d.getAsJsonArray("completedIds")),
                    idsToCourses(d.getAsJsonArray("inProgressIds"))));

            if (o.has("reminders")) {
                for (JsonElement r : o.getAsJsonArray("reminders")) {
                    JsonObject ro = r.getAsJsonObject();
                    s.addReminder(new Reminder(text(ro, "title"), LocalDate.parse(text(ro, "dueDate")), text(ro, "type")));
                }
            }
            // Every student starts with an empty schedule; loadSchedules() fills it in.
            s.setSchedule(new Schedule("SCH-" + s.getUserId(), TERM));
            users.add(s);
        }
    }

    /** Reads schedules.json and gives each student their planned schedule and notes. */
    private void loadSchedules() throws IOException {
        JsonArray array = readJson("schedules.json");
        for (JsonElement element : array) {
            JsonObject o = element.getAsJsonObject();
            Student student = findStudentById(text(o, "studentId"));
            if (student == null) {
                warnings.add("schedules.json: unknown student " + text(o, "studentId") + ", skipped");
                continue;
            }
            Schedule schedule = new Schedule(text(o, "scheduleId"), text(o, "term"));
            for (Course c : idsToCourses(o.getAsJsonArray("courseIds"))) {
                if (!schedule.addCourse(c)) {
                    warnings.add("schedules.json: " + c.getCourseId() + " conflicts in " + schedule.getScheduleId() + ", skipped");
                }
            }
            JsonObject notes = o.getAsJsonObject("notes");
            for (String courseId : notes.keySet()) {
                schedule.setNote(courseId, notes.get(courseId).getAsString());
            }
            student.setSchedule(schedule);
        }
    }

    // =====================================================================
    //  SAVING
    // =====================================================================

    /** Writes every user (students and admins) back to students.json. */
    public void saveStudents() {
        JsonArray array = new JsonArray();
        for (User u : users) {
            JsonObject o = new JsonObject();
            o.addProperty("userId", u.getUserId());
            o.addProperty("username", u.getUsername());
            o.addProperty("passwordHash", u.getPasswordHash());
            o.addProperty("email", u.getEmail());
            o.addProperty("role", u.getRole());

            if (u instanceof Admin admin) {
                o.addProperty("adminLevel", admin.getAdminLevel());
            } else if (u instanceof Student s) {
                o.addProperty("major", s.getMajor());
                o.addProperty("preferredDays", s.getPreferredDays());
                o.addProperty("preferredCampus", s.getPreferredCampus());

                DegreeProgress p = s.getProgress();
                JsonObject d = new JsonObject();
                d.addProperty("name", p.getDegreeName());
                d.addProperty("creditsRequired", p.getCreditsRequired());
                d.add("requiredCodes", toJsonArray(p.getRequiredCodes()));
                d.add("completedIds", toJsonArray(coursesToIds(p.getCompleted())));
                d.add("inProgressIds", toJsonArray(coursesToIds(p.getInProgress())));
                o.add("degree", d);

                JsonArray reminders = new JsonArray();
                for (Reminder r : s.getReminders()) {
                    JsonObject ro = new JsonObject();
                    ro.addProperty("title", r.getTitle());
                    ro.addProperty("dueDate", r.getDueDate().toString());
                    ro.addProperty("type", r.getType());
                    reminders.add(ro);
                }
                o.add("reminders", reminders);
            }
            array.add(o);
        }
        writeJson("students.json", array);
    }

    /** Writes every student's schedule to schedules.json. */
    public void saveSchedules() {
        JsonArray array = new JsonArray();
        for (Student s : getStudents()) {
            Schedule schedule = s.getSchedule();
            JsonObject o = new JsonObject();
            o.addProperty("scheduleId", schedule.getScheduleId());
            o.addProperty("studentId", s.getUserId());
            o.addProperty("term", schedule.getTerm());
            o.add("courseIds", toJsonArray(coursesToIds(schedule.getCourses())));
            JsonObject notes = new JsonObject();
            for (Map.Entry<String, String> note : schedule.getNotes().entrySet()) {
                notes.addProperty(note.getKey(), note.getValue());
            }
            o.add("notes", notes);
            array.add(o);
        }
        writeJson("schedules.json", array);
    }

    /** Writes the course catalog back to courses.csv (only admins change it). */
    public void saveCourses() {
        List<String> lines = new ArrayList<>();
        lines.add("courseId,title,credits,days,startTime,endTime,building,room,campus,professorId,seatsOpen,difficulty");
        for (Course c : courses) {
            Location l = c.getLocation();
            lines.add(String.join(",",
                    c.getCourseId(), csvSafe(c.getTitle()), String.valueOf(c.getCredits()), c.getDays(),
                    c.getStartTime().toString(), c.getEndTime().toString(),
                    csvSafe(l.getBuilding()), csvSafe(l.getRoom()), l.getCampus(),
                    c.getProfessor().getProfessorId(), String.valueOf(c.getSeatsOpen()),
                    String.valueOf(c.getDifficulty())));
        }
        try {
            Files.write(folder.resolve("courses.csv"), lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Could not save courses.csv: " + e.getMessage());
        }
    }

    // =====================================================================
    //  CREATE ACCOUNT
    // =====================================================================

    /** Makes a new student, saves it, and returns it. Returns null if the username is taken. */
    public Student createStudent(String username, String password, String email, String major) {
        if (findUser(username) != null) {
            return null;
        }
        String newId = String.format("S%03d", getStudents().size() + 1);
        while (findStudentById(newId) != null) {                 // make sure the ID is unique
            newId = "S" + (Integer.parseInt(newId.substring(1)) + 1);
        }
        Student s = new Student(newId, username, User.hash(password), email, major, "MW", "Main Campus");
        s.setProgress(new DegreeProgress(major, degreeCredits.getOrDefault(major, 120),
                new ArrayList<>(degreeRequired.getOrDefault(major, new ArrayList<>())),
                new ArrayList<>(), new ArrayList<>()));
        s.setSchedule(new Schedule("SCH-" + newId, TERM));
        users.add(s);
        saveStudents();
        saveSchedules();
        return s;
    }

    // =====================================================================
    //  LOOKUPS (getters)
    // =====================================================================

    /** @return the user with this username (ignoring case), or null */
    public User findUser(String username) {
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username.trim())) return u;
        }
        return null;
    }

    /** @return the student with this user ID, or null */
    public Student findStudentById(String userId) {
        for (Student s : getStudents()) {
            if (s.getUserId().equals(userId)) return s;
        }
        return null;
    }

    /** @return the section with this ID (for example CS3443-01), or null */
    public Course findCourse(String courseId) {
        for (Course c : courses) {
            if (c.getCourseId().equals(courseId)) return c;
        }
        return null;
    }

    /** @return the professor with this ID (for example P001), or null */
    public Professor findProfessor(String professorId) {
        for (Professor p : professors) {
            if (p.getProfessorId().equals(professorId)) return p;
        }
        return null;
    }

    /** All sections of one course code, e.g. "CS3443" -> CS3443-01 and CS3443-02. */
    public List<Course> getSections(String code) {
        List<Course> sections = new ArrayList<>();
        for (Course c : courses) {
            if (c.getCode().equals(code)) sections.add(c);
        }
        return sections;
    }

    public List<Student> getStudents() {
        List<Student> students = new ArrayList<>();
        for (User u : users) {
            if (u instanceof Student s) students.add(s);
        }
        return students;
    }

    public List<String> getDegreeNames() { return new ArrayList<>(degreeCredits.keySet()); }
    public List<Course> getCourses() { return courses; }
    public List<Professor> getProfessors() { return professors; }
    public List<User> getUsers() { return users; }

    // =====================================================================
    //  SMALL FILE HELPERS
    // =====================================================================

    /** Reads a CSV file and returns each row (except the header) as an array of columns. */
    private List<String[]> readCsv(String fileName) throws IOException {
        List<String> lines = Files.readAllLines(folder.resolve(fileName), StandardCharsets.UTF_8);
        List<String[]> rows = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {         // start at 1 to skip the header line
            if (!lines.get(i).isBlank()) {
                rows.add(splitCsvLine(lines.get(i)));
            }
        }
        return rows;
    }

    /**
     * Splits one CSV line into columns. Text inside "double quotes" may contain commas,
     * e.g.  P001,Dr. Morgan Lee,Computer Science,CS3443,5,"Clear lectures, fair projects"
     */
    static String[] splitCsvLine(String line) {
        List<String> columns = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean insideQuotes = false;
        for (char ch : line.toCharArray()) {
            if (ch == '"') {
                insideQuotes = !insideQuotes;          // flip in/out of a quoted part
            } else if (ch == ',' && !insideQuotes) {
                columns.add(current.toString());       // end of a column
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        columns.add(current.toString());               // the last column
        return columns.toArray(new String[0]);
    }

    /** Wraps a value in quotes if it contains a comma, so the CSV stays valid. */
    private static String csvSafe(String value) {
        return value.contains(",") ? "\"" + value + "\"" : value;
    }

    /** Reads a JSON file from the data folder as a list. */
    private JsonArray readJson(String fileName) throws IOException {
        String text = Files.readString(folder.resolve(fileName), StandardCharsets.UTF_8);
        return JsonParser.parseString(text).getAsJsonArray();
    }

    /** Writes a list to a JSON file in the data folder, nicely indented. */
    private void writeJson(String fileName, JsonArray array) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try {
            Files.writeString(folder.resolve(fileName), gson.toJson(array), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Could not save " + fileName + ": " + e.getMessage());
        }
    }

    /** Reads a text field from a JSON object, or "" if it is missing. */
    private static String text(JsonObject o, String key) {
        return o.has(key) && !o.get(key).isJsonNull() ? o.get(key).getAsString() : "";
    }

    /** Converts a JSON list of strings to a Java list (an empty list if it is missing). */
    private static List<String> toStringList(JsonArray array) {
        List<String> list = new ArrayList<>();
        if (array != null) {
            for (JsonElement e : array) list.add(e.getAsString());
        }
        return list;
    }

    /** Converts a Java list of strings to a JSON list. */
    private static JsonArray toJsonArray(List<String> list) {
        JsonArray array = new JsonArray();
        for (String s : list) array.add(s);
        return array;
    }

    /** Turns course IDs from a file into Course objects (unknown IDs are skipped with a warning). */
    private List<Course> idsToCourses(JsonArray ids) {
        List<Course> list = new ArrayList<>();
        for (String id : toStringList(ids)) {
            Course c = findCourse(id);
            if (c == null) {
                warnings.add("unknown course ID " + id + ", skipped");
            } else {
                list.add(c);
            }
        }
        return list;
    }

    /** Turns a list of courses into their section IDs, for saving. */
    private static List<String> coursesToIds(List<Course> list) {
        List<String> ids = new ArrayList<>();
        for (Course c : list) ids.add(c.getCourseId());
        return ids;
    }
}
