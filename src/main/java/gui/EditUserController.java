package gui;

import domain.User;
import domain.validators.ValidationException;
import javafx.fxml.FXML;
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
     * When a user is given, its names are shown in the text fields so they can be changed.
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
        }
    }

    /**
     * Handles the click on the "Save" button (or the Enter key): adds a new user, or updates the edited one
     * with the names from the text fields, then closes the window.
     * If the names are not valid or the user cannot be saved, an error message is shown
     * and the window stays open, so the names can be corrected.
     */
    @FXML
    private void onSave() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();

        try {
            if (user == null) {
                userService.addUser(new User(firstName, lastName));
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
