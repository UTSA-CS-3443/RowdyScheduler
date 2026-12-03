// Tells Java which libraries this app needs and which packages JavaFX may look inside.
module edu.utsa.rowdyscheduler {
    requires javafx.controls;     // buttons, tables, lists...
    requires javafx.fxml;         // loading the .fxml screen files
    requires com.google.gson;     // reading and writing the .json files

    // FXML creates our controllers and fills in their @FXML fields, so it must be allowed in.
    opens edu.utsa.rowdyscheduler.controller to javafx.fxml;

    exports edu.utsa.rowdyscheduler;
}
