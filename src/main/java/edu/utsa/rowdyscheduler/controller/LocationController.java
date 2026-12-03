package edu.utsa.rowdyscheduler.controller;

import edu.utsa.rowdyscheduler.model.Course;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

import java.util.HashMap;
import java.util.Map;

/** locations-view.fxml - shows where a class meets on a simple drawn campus map. */
public class LocationController extends BaseController {

    @FXML private Pane mapPane;
    @FXML private ListView<Course> classList;
    @FXML private Label detailLabel;

    // Where each building is drawn on the map: {x, y}. (Positions are illustrative, like the data.)
    private static final Map<String, double[]> BUILDING_SPOTS = new HashMap<>();
    private static final Map<String, String> BUILDING_NAMES = new HashMap<>();
    static {
        BUILDING_SPOTS.put("NPB", new double[]{70, 90});
        BUILDING_SPOTS.put("BB", new double[]{190, 80});
        BUILDING_SPOTS.put("SB", new double[]{110, 200});
        BUILDING_SPOTS.put("MB", new double[]{220, 210});
        BUILDING_SPOTS.put("DB", new double[]{420, 150});
        BUILDING_NAMES.put("NPB", "North Paseo Building");
        BUILDING_NAMES.put("BB", "Business Building");
        BUILDING_NAMES.put("SB", "Science Building");
        BUILDING_NAMES.put("MB", "Main Building");
        BUILDING_NAMES.put("DB", "Downtown Building");
    }

    /** Lists the student's planned classes; picking one highlights its building on the campus map. */
    @Override
    public void refresh() {
        classList.getItems().setAll(student.getSchedule().getCourses());
        classList.setPlaceholder(new Label("No planned classes."));
        // When the user clicks a class in the list, show it on the map.
        classList.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) showLocation(newValue);
        });
        drawMap(null);
        detailLabel.setText("Pick a class to see where it meets.");
    }

    /** Highlights the building of this course on the map. */
    public void showLocation(Course course) {
        drawMap(course.getLocation().getBuilding());
        String building = course.getLocation().getBuilding();
        detailLabel.setText(course.getCourseId() + " - " + course.getTitle() + "\n"
                + BUILDING_NAMES.getOrDefault(building, building) + ", room " + course.getLocation().getRoom() + "\n"
                + course.getLocation().getCampus() + "\n"
                + course.getDays() + "  " + course.getTimeText());
    }

    /** Draws the two campuses and every building. The highlighted building is drawn bigger and in orange. */
    private void drawMap(String highlightBuilding) {
        mapPane.getChildren().clear();

        Rectangle mainCampus = new Rectangle(20, 30, 270, 230);
        mainCampus.getStyleClass().add("map-campus");
        Rectangle downtown = new Rectangle(340, 70, 160, 150);
        downtown.getStyleClass().add("map-campus");
        mapPane.getChildren().addAll(mainCampus, downtown, mapLabel("MAIN CAMPUS", 30, 35), mapLabel("DOWNTOWN", 350, 75));

        for (String code : BUILDING_SPOTS.keySet()) {
            double[] spot = BUILDING_SPOTS.get(code);
            boolean highlighted = code.equals(highlightBuilding);
            Circle dot = new Circle(spot[0], spot[1], highlighted ? 14 : 8);
            dot.getStyleClass().add(highlighted ? "map-building-active" : "map-building");
            mapPane.getChildren().addAll(dot, mapLabel(code, spot[0] + 16, spot[1] - 8));
        }
    }

    /** Makes one text label placed at (x, y) on the campus map. */
    private Label mapLabel(String text, double x, double y) {
        Label label = new Label(text);
        label.getStyleClass().add("map-label");
        label.setLayoutX(x);
        label.setLayoutY(y);
        return label;
    }
}
