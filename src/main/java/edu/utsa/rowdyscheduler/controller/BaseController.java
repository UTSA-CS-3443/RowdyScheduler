package edu.utsa.rowdyscheduler.controller;

import edu.utsa.rowdyscheduler.data.DataManager;
import edu.utsa.rowdyscheduler.model.Student;
import edu.utsa.rowdyscheduler.model.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.function.Function;

/**
 * Every screen's controller extends this class, so they all share:
 *   - who is logged in (user / student)
 *   - the DataManager (to read and save data)
 *   - the MainController (to switch to another screen)
 *   - a few helper methods (alerts, table columns, navigation buttons)
 */
public abstract class BaseController {

    protected User user;                 // whoever is logged in
    protected Student student;           // same person if they are a Student, otherwise null
    protected DataManager dataManager;
    protected MainController main;       // the window "shell" that swaps screens

    /** Called right after a screen is loaded, then shows the data with refresh(). */
    public void setContext(User user, DataManager dataManager, MainController main) {
        this.user = user;
        this.student = (user instanceof Student s) ? s : null;
        this.dataManager = dataManager;
        this.main = main;
        refresh();
    }

    /** Each screen overrides this to fill its labels, lists and tables (polymorphism). */
    public void refresh() {
    }

    /**
     * Shared navigation: any Button whose userData is an FXML file name can use onAction="#onGo".
     * Example in FXML:  <Button text="Open Schedule" userData="schedule-view.fxml" onAction="#onGo"/>
     */
    @FXML
    public void onGo(ActionEvent event) {
        String fxmlFile = (String) ((Node) event.getSource()).getUserData();
        main.loadView(fxmlFile);
    }

    /** Shows a simple pop-up message. */
    protected void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    /** Shows an OK / Cancel pop-up and returns true if the user pressed OK. */
    protected boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message);
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    /**
     * Adds one text column to a table.
     * Example: addColumn(table, "Title", course -> course.getTitle());
     */
    protected static <T> void addColumn(TableView<T> table, String title, Function<T, String> value) {
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new SimpleStringProperty(value.apply(cell.getValue())));
        table.getColumns().add(column);
    }
}
