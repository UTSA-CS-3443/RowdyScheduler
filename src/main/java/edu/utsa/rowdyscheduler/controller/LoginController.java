package edu.utsa.rowdyscheduler.controller;

import edu.utsa.rowdyscheduler.RowdySchedulerApp;
import edu.utsa.rowdyscheduler.model.Student;
import edu.utsa.rowdyscheduler.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** login-view.fxml - log in, or CREATE a new student account. */
public class LoginController extends BaseController {

    // @FXML connects each field to the control with the same fx:id in the FXML file.
    @FXML private TextField usernameField;
    @FXML private PasswordField pwField;
    @FXML private TextField emailField;
    @FXML private ComboBox<String> majorChoice;
    @FXML private Label messageLabel;

    /** Fills the major drop-down with the degrees from degrees.csv. */
    @Override
    public void refresh() {
        majorChoice.getItems().setAll(dataManager.getDegreeNames());
    }

    /** Log In button: checks the username and password, then opens the main window. */
    @FXML
    private void onLogin() {
        User found = dataManager.findUser(usernameField.getText());
        if (found == null || !found.checkPassword(pwField.getText())) {
            messageLabel.setText("Wrong username or password.");
            return;
        }
        openMainWindow(found);
    }

    /** Create Account button: makes a new student (saved to students.json) and logs them in (Create). */
    @FXML
    private void onCreateAccount() {
        String username = usernameField.getText().trim();
        String password = pwField.getText();
        if (username.isEmpty() || password.isEmpty() || majorChoice.getValue() == null) {
            messageLabel.setText("To sign up, fill in username, password and pick a major.");
            return;
        }
        Student created = dataManager.createStudent(username, password, emailField.getText().trim(), majorChoice.getValue());
        if (created == null) {
            messageLabel.setText("That username is already taken.");
            return;
        }
        openMainWindow(created);
    }

    /** Replaces the login screen with the main window (sidebar + content area). */
    private void openMainWindow(User loggedIn) {
        try {
            FXMLLoader loader = RowdySchedulerApp.loader("main-view.fxml");
            Parent root = loader.load();
            MainController mainController = loader.getController();
            usernameField.getScene().setRoot(root);
            mainController.setContext(loggedIn, dataManager, mainController);
        } catch (Exception e) {
            showAlert("Could not open the main window: " + e.getMessage());
        }
    }
}
