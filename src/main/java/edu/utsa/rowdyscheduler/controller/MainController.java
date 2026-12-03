package edu.utsa.rowdyscheduler.controller;

import edu.utsa.rowdyscheduler.RowdySchedulerApp;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * main-view.fxml - the window "shell": sidebar on the left, top bar, and a content area.
 * Every other screen is loaded INTO contentPane by loadView().
 */
public class MainController extends BaseController {

    @FXML private StackPane contentPane;
    @FXML private VBox navBox;          // holds the sidebar buttons
    @FXML private Label userLabel;

    /**
     * Shows the sidebar buttons for this user's role and opens their first screen
     * (Dashboard for students, Manage Courses for admins).
     */
    @Override
    public void refresh() {
        boolean isStudent = (student != null);
        userLabel.setText(user.getUsername() + "  •  " + user.getRole());

        // Show student buttons to students and admin buttons to admins.
        for (Node button : navBox.getChildren()) {
            boolean show = isStudent ? button.getStyleClass().contains("student-only")
                                     : button.getStyleClass().contains("admin-only");
            button.setVisible(show);
            button.setManaged(show);    // managed=false means "take up no space"
        }
        loadView(isStudent ? "dashboard-view.fxml" : "admin-view.fxml");
    }

    /**
     * Loads a screen into the content area and returns its controller,
     * so the caller can pass it extra data (for example which course to show).
     */
    public BaseController loadView(String fxmlFile) {
        try {
            FXMLLoader loader = RowdySchedulerApp.loader(fxmlFile);
            Parent view = loader.load();
            contentPane.getChildren().setAll(view);
            highlightNavButton(fxmlFile);
            BaseController controller = loader.getController();
            controller.setContext(user, dataManager, this);
            return controller;
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Could not open " + fxmlFile + ": " + e.getMessage());
            return null;
        }
    }

    /** Colors the sidebar button that belongs to the open screen. */
    private void highlightNavButton(String fxmlFile) {
        for (Node button : navBox.getChildren()) {
            button.getStyleClass().remove("nav-active");
            if (fxmlFile.equals(button.getUserData())) {
                button.getStyleClass().add("nav-active");
            }
        }
    }

    /** Log Out button: goes back to the login screen. */
    @FXML
    private void onLogout() {
        try {
            FXMLLoader loader = RowdySchedulerApp.loader("login-view.fxml");
            Parent root = loader.load();
            LoginController login = loader.getController();
            contentPane.getScene().setRoot(root);
            login.setContext(null, dataManager, null);
        } catch (Exception e) {
            showAlert("Could not log out: " + e.getMessage());
        }
    }
}
