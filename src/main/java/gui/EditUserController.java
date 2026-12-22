package gui;

import domain.User;
import domain.validators.ValidationException;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import repository.RepositoryException;
import service.UserService;


/**
 * Controller of the window used both to add a new user and to edit an existing one ("edit-user-view.fxml").
 * It receives the user to edit (or null for a new user) through
 * {@link #setService(UserService, Stage, User)} and saves the changes only through the user service.
 * It does not refresh the main window itself: the service notifies its observers after every change.
 */
public class EditUserController {

    @FXML
    private TextField firstNameField;
    @FXML
    private TextField lastNameField;

    @FXML
    private Label usernameLabel;
    @FXML
    private TextField usernameField;
    @FXML
    private Label passwordLabel;
    @FXML
    private PasswordField passwordField;

    private UserService userService;
    private Stage stage;
    private User user;

    /**
     * Creates the controller. It is called by the FXMLLoader (through reflection)
     * when "edit-user-view.fxml" is loaded, so it must stay public and without parameters.
     * The data it works with is given later, through {@link #setService(UserService, Stage, User)}.
     */
    public EditUserController() {
    }

    /**
     * Gives the controller the service, its own window and the user to edit.
     * When a user is given, its names are shown in the text fields so they can be changed,
     * and the username and password fields are hidden, because they are used only to create an account.
     * Must be called after the FXML file is loaded, because the controller is created by the FXMLLoader.
     *
     * @param userService the service used to save the user (the same one the main window observes)
     * @param stage       the window of this controller, closed after the user is saved or the action is cancelled
     * @param user        the user to edit, or null to add a new user
     */
    public void setService(UserService userService, Stage stage, User user) {
        this.userService = userService;
        this.stage = stage;
        this.user = user;

        if (user != null) {
            firstNameField.setText(user.getFirstName());
            lastNameField.setText(user.getLastName());
            hide(usernameLabel, usernameField, passwordLabel, passwordField);
        }
    }

    /**
     * Hides the given controls and removes them from the layout, so they do not take up space.
     *
     * @param nodes the controls to hide
     */
    private void hide(Node... nodes) {
        for (Node node : nodes) {
            node.setVisible(false);
            node.setManaged(false);
        }
    }

    /**
     * Handles the click on the "Save" button (or the Enter key): creates the account of a new user,
     * or updates the names of the edited one, then closes the window.
     * If the data is not valid or the user cannot be saved, an error message is shown
     * and the window stays open, so the data can be corrected.
     */
    @FXML
    private void onSave() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();

        try {
            if (user == null) {
                String username = usernameField.getText().trim();
                String rawPassword = passwordField.getText();
                userService.addUser(new User(null, firstName, lastName, username, null), rawPassword);
            } else {
                userService.updateUser(new User(user.getId(), firstName, lastName));
            }
            stage.close();
        } catch (ValidationException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(stage, e.getMessage());
        }
    }

    /**
     * Handles the click on the "Cancel" button (or the Escape key): closes the window without saving anything.
     */
    @FXML
    private void onCancel() {
        stage.close();
    }
}
