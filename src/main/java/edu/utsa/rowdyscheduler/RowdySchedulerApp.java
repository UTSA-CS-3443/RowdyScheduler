package edu.utsa.rowdyscheduler;

import edu.utsa.rowdyscheduler.controller.LoginController;
import edu.utsa.rowdyscheduler.data.DataManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.nio.file.Path;

/**
 * The starting point of the app. JavaFX calls start() when the program launches.
 *
 * What happens at startup:
 *   1. DataManager reads every file in the "data" folder.
 *   2. The login screen (login-view.fxml) is shown.
 */
public class RowdySchedulerApp extends Application {

    /**
     * Loads all data files, then opens the login screen in a 1180x760 window.
     * @param stage the main window JavaFX creates for us
     */
    @Override
    public void start(Stage stage) throws Exception {
        DataManager dataManager = new DataManager("data");
        try {
            dataManager.loadAll();
        } catch (Exception e) {
            // Most common cause: the program was started from a folder that has no "data" folder in it.
            new Alert(Alert.AlertType.ERROR, "Could not read the data files from:\n"
                    + Path.of("data").toAbsolutePath() + "\n\n" + e).showAndWait();
            return;
        }

        FXMLLoader loader = loader("login-view.fxml");
        Scene scene = new Scene(loader.load(), 1180, 760);
        scene.getStylesheets().add(RowdySchedulerApp.class.getResource("view/styles.css").toExternalForm());

        LoginController login = loader.getController();
        login.setContext(null, dataManager, null);   // nobody is logged in yet

        stage.setTitle("RowdyScheduler");
        stage.setScene(scene);
        stage.show();
    }

    /** Creates a loader for one FXML file in the "view" folder, e.g. loader("dashboard-view.fxml"). */
    public static FXMLLoader loader(String fxmlFile) {
        return new FXMLLoader(RowdySchedulerApp.class.getResource("view/" + fxmlFile));
    }

    /** Program entry point: hands control to JavaFX, which then calls start(). */
    public static void main(String[] args) {
        launch();
    }
}
