# RowdyScheduler Data Files (Milestone: Part 1)

Team Genesis: Juan Rendon, Alexander Domingos, Matthew Martinez, Blessy Kalluri

These six files are the data sources the RowdyScheduler application reads and writes. They match the
"Data Storage Method" section of our project proposal. The content is **sample data for development**.
It is not an export from UTSA systems: professors, reviews and student accounts are made up, and times,
rooms and seat counts are illustrative.

## What each file is used for

| File | Type | Used for | Read by | Written by |
| --- | --- | --- | --- | --- |
| `courses.csv` | CSV | The catalog of available class sections (26 rows): when and where each meets, its professor, open seats and difficulty. Feeds Find Classes, Class Details, Schedule Builder, Class Locations and the degree recommendations. | `DataManager.loadAll()` at startup | `DataManager.saveCourses()`, only when an admin creates, updates or deletes a course |
| `professors.csv` | CSV | Professor names, departments and student reviews (13 professors, 27 reviews). Feeds the Professor Info screen and the rating shown next to every class. | `DataManager.loadAll()` at startup | Not written in this milestone (read-only) |
| `degrees.csv` | CSV | The three degrees a student can pick (Computer Science B.S., Architecture B.S., General Business Administration B.B.A.): id, name, credits required, upper-division credits, notes. | `DataManager.loadAll()` via `DegreeCatalog` | Not written by the app |
| `degree_requirements.csv` | CSV | One row per course in each degree, with its requirement category, credits and notes. Rows in a "choose", "elective" or "Concentration" category are options, not required courses. | `DataManager.loadAll()` via `DegreeCatalog` | Not written by the app |
| `students.json` | JSON | User accounts: login name, hashed password, role (student or admin), major, preferred days and campus, degree progress (required, completed and in-progress courses) and reminders. | `DataManager.loadAll()` at startup | `DataManager.saveStudents()` after sign-up, preference changes and reminder changes |
| `schedules.json` | JSON | One planned schedule per student per term: the course IDs they added, plus their notes on each course. | `DataManager.loadAll()` at startup | `DataManager.saveSchedules()` after every add, edit, remove or delete |

## Columns and fields

### courses.csv (one row per class section)
`courseId, title, credits, days, startTime, endTime, building, room, campus, professorId, seatsOpen, difficulty`

- `courseId` is the course code plus a section, for example `CS3443-01`. Two sections of the same course share a code.
- `days` uses the letters M T W R F (Mon, Tue, Wed, Thu, Fri), for example `MW` or `TR`.
- `startTime` and `endTime` are 24-hour times such as `13:00`.
- `campus` is `Main Campus` or `Downtown Campus`. `building` codes (NPB, BB, SB, MB, DB) are illustrative.
- `difficulty` is 1.0 (easy) to 5.0 (hard). `seatsOpen` of 0 means the section is full.
- `professorId` must exist in `professors.csv`.

### professors.csv (one row per review)
`professorId, name, department, courseId, rating, comment`

- A professor appears on one row per review. `courseId` here is the course code **without** a section (for example `CS3443`) and `rating` is 1 to 5.
- A row with empty `courseId` and `rating` is a professor who has no reviews yet (`P011` is an example).
- Comments that contain commas are wrapped in double quotes.

### students.json (list of accounts)
- Student: `userId, username, passwordHash, email, role, major, preferredDays, preferredCampus, degree, reminders`
- `degree`: `name, creditsRequired, requiredCodes` (course codes still needed for the degree), `completedIds` and `inProgressIds` (section IDs from `courses.csv`)
- `reminders`: list of `title, dueDate (yyyy-mm-dd), type` (registration, advising, payment or other)
- Admin: `userId, username, passwordHash, email, role, adminLevel`
- `passwordHash` is a SHA-256 hash. No plain-text passwords are stored.

### schedules.json (list of schedules)
`scheduleId, studentId, term, courseIds, notes` where `notes` maps a section ID to the student's note.

## Rules that keep the files consistent

1. Every `professorId` in `courses.csv` exists in `professors.csv`.
2. Every course ID in `schedules.json` and in a student's `completedIds` / `inProgressIds` exists in `courses.csv`.
3. Every `studentId` in `schedules.json` matches a `userId` in `students.json`.
4. A schedule has no time conflicts and no two sections of the same course.

If a row breaks a rule, the app skips that row, shows a `[data warning]` at startup and keeps running.

## Sample accounts

| Username | Password | Role |
| --- | --- | --- |
| `roadrunner` | `rowdy2027` | Student (General Business Administration B.B.A.) |
| `alex` | `cs12345` | Student (Computer Science B.S.) |
| `maya` | `arch2027` | Student (Architecture B.S.) |
| `admin` | `admin123` | Admin (can create, update and delete courses) |
