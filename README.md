# RowdyScheduler

**CS 3443 Application Programming, Fall 2026 · Team 12: Genesis**

## Requirements

- **JDK 17 or newer.** JDK 21 was used for testing.
- **Maven.** IntelliJ IDEA comes with Maven, so you do not need to install it separately.
- **Internet access the first time you build.** Maven downloads JavaFX 21 and Gson.

## Description

RowdyScheduler is a JavaFX desktop app that helps UTSA students plan a semester in one place.
A student can:

- **Find classes:** search the course catalog and filter by day, time of day, campus and open seats.
- **Build a schedule:** add sections to a weekly grid. The app blocks time conflicts, full sections and
  duplicate sections of the same course. Students can switch sections, add notes and remove classes.
- **Track a degree:** see completed, in-progress and remaining requirements for their major, plus open
  sections that would fit their current schedule.
- **Check professors:** read average ratings and student reviews for each professor.
- **See class locations:** a simple campus map highlights where each planned class meets.
- **Set reminders:** keep registration, advising and payment dates, shown on the dashboard.

Admin accounts get a separate **Manage Courses** screen where they can create, update and delete course sections.

All data is stored in CSV and JSON files in the `data/` folder. The app reads them at startup and saves them
as soon as something changes.

## Contributors

- Juan Rendon
- Alexander Domingos
- Matthew Martinez
- Blessy Kalluri

## How to run

### Option A: IntelliJ IDEA (recommended)

1. Clone the repository, or download the ZIP from GitHub and unzip it.
2. In IntelliJ, choose **File → Open** and select the folder that contains `pom.xml`.
   Open it as a Maven project and wait for the dependencies to finish downloading.
3. Set the project SDK to JDK 17 or newer (**File → Project Structure → Project → SDK**).
4. Open the **Maven** tool window (right side), then go to **Plugins → javafx** and double-click **javafx:run**.

### Option B: Command line

From the folder that contains `pom.xml`:

```
mvn clean javafx:run
```

> **Important:** the app finds its data files using the path `data/`, relative to the folder it was started
> from. Both options above start it from the project folder. If you run it another way and see
> "Could not read the data files from: …", set the working directory to the project folder.

### Sample accounts

| Username | Password | Role |
| --- | --- | --- |
| `alex` | `cs12345` | Student (Computer Science B.S.) |
| `roadrunner` | `rowdy2027` | Student (General Business Administration B.B.A.) |
| `maya` | `arch2027` | Student (Architecture B.S.) |
| `admin` | `admin123` | Admin (manages the course catalog) |

You can also create a new student account on the login screen. Enter a username and password, pick a major,
and click **Create Account**.


## Data files

The app uses six files in `data/` (details in [`data/DATA_FILES.md`](data/DATA_FILES.md)):

| File | Contents | Written by the app? |
| --- | --- | --- |
| `courses.csv` | class sections: days, times, room, professor, seats, difficulty | yes, when an admin changes a course |
| `professors.csv` | professors and their reviews | no |
| `degrees.csv` | degrees and credits required | no |
| `degree_requirements.csv` | courses required for each degree | no |
| `students.json` | accounts, preferences, degree progress, reminders | yes |
| `schedules.json` | each student's planned classes and notes | yes |

`DataManager` (in `edu.utsa.rowdyscheduler.data`) is the only class that reads or writes these files.

## Design (MVC)

The UML class diagram is in [`uml/RowdyScheduler_UML.png`](uml/RowdyScheduler_UML.png).

- **Model** (`model/`, `data/`): `User` (abstract) → `Student`, `Admin`; `Schedule`, `DegreeProgress`, `Course`,
  `Location`, `Professor`, `Review`, `Reminder`, the `Searchable` interface and `DataManager` for file I/O.
  Model classes do not import JavaFX.
- **View** (`src/main/resources/edu/utsa/rowdyscheduler/view/`): one FXML file per screen, plus `styles.css`.
- **Controller** (`controller/`): one controller per FXML file. All of them extend `BaseController`, which
  holds the logged-in user, the `DataManager` and the `MainController` used to switch screens.

```
pom.xml                          Maven build (JavaFX 21 + Gson)
data/                            CSV and JSON data files
uml/                             UML class diagram
src/main/java/
  module-info.java
  edu/utsa/rowdyscheduler/
    RowdySchedulerApp.java       entry point: loads data, shows the login screen
    model/                       model classes
    data/DataManager.java        reads and writes the data files
    controller/                  BaseController + one controller per screen
src/main/resources/edu/utsa/rowdyscheduler/view/
    *.fxml, styles.css           screens and styling
```

## Known issues

- **Changes are saved to the data files permanently.** Running the app edits the files in `data/`.
  To go back to the original sample data, run `git checkout -- data/` or download the repository again.
- **The app must be started from the project folder.** See the note under *How to run*.
- **The data is sample data, not real UTSA data.** 
- **The campus map is a simplified drawing.** 
- **Some labels can be cut off at smaller window sizes.**
- **Passwords use a plain SHA-256 hash, with no salt.**
