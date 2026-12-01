package gui;

import domain.User;
import domain.validators.ValidationException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import repository.RepositoryException;
import service.FriendRequestService;
import service.UserService;

/**
 * Controller of the window used to send a friend request ("send-request-view.fxml").
 * The sender is the current user of the main window; the window lists all the other users,
 * and the one selected in the table receives the request. The request is sent only through the
 * friend request service, which checks the rules and notifies the main window after the request is saved.
 */
public class SendRequestController {

    @FXML
    private Label titleLabel;
    @FXML
    private TableView<User> usersTable;
    @FXML
    private TableColumn<User, Long> idColumn;
    @FXML
    private TableColumn<User, String> firstNameColumn;
    @FXML
    private TableColumn<User, String> lastNameColumn;

    private final ObservableList<User> usersModel = FXCollections.observableArrayList();

    private FriendRequestService requestService;
    private Stage stage;
    private User sender;

    /**
     * Creates the controller. It is called by the FXMLLoader (through reflection)
     * when "send-request-view.fxml" is loaded, so it must stay public and without parameters.
     * The data it works with is given later, through
     * {@link #setService(UserService, FriendRequestService, Stage, User)}.
     */
    public SendRequestController() {
    }

    /**
     * Prepares the table of users: tells every column which property of a {@link User} it shows
     * and connects the table to the list of users it displays.
     * Called automatically by the FXMLLoader after the {@code @FXML} fields are set,
     * before {@link #setService(UserService, FriendRequestService, Stage, User)}, so it must not use the services.
     */
    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        usersTable.setItems(usersModel);
    }

    /**
     * Gives the controller the services, its own window and the sender, shows the sender's name in the title
     * and fills the table with all the users except the sender.
     * Must be called after the FXML file is loaded, because the controller is created by the FXMLLoader.
     *
     * @param userService    the service used to read all the users shown in the table
     * @param requestService the service used to send the request (the same one the main window observes)
     * @param stage          the window of this controller, closed after the request is sent or the action is cancelled
     * @param sender         the user who sends the request (the current user of the main window)
     * @throws repository.RepositoryException if the users cannot be read; the main window handles it
     *                                        and does not open this window
     */
    public void setService(UserService userService, FriendRequestService requestService, Stage stage, User sender) {
        this.requestService = requestService;
        this.stage = stage;
        this.sender = sender;

        titleLabel.setText("Send a friend request from " + sender.getFirstName() + " " + sender.getLastName() + " to:");

        for (User user : userService.getAllUsers()) {
            if (!user.equals(sender)) {
                usersModel.add(user);
            }
        }
    }

    /**
     * Handles the click on the "Send" button (or the Enter key): sends a friend request from the sender
     * to the user selected in the table, shows a confirmation and closes the window.
     * If no user is selected, a warning is shown; if the service refuses the request (for example because
     * a PENDING request already exists or the users are already friends), its message is shown
     * and the window stays open, so another user can be chosen.
     */
    @FXML
    private void onSend() {
        User receiver = usersTable.getSelectionModel().getSelectedItem();
        if (receiver == null) {
            MessageAlert.showMessage(stage, Alert.AlertType.WARNING, "No user selected",
                    "Select the user who receives the request.");
            return;
        }

        try {
            requestService.sendRequest(sender.getId(), receiver.getId());
            MessageAlert.showMessage(stage, Alert.AlertType.INFORMATION, "Request sent",
                    "The friend request was sent to " + receiver.getFirstName() + " " + receiver.getLastName() + ".");
            stage.close();
        } catch (ValidationException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(stage, e.getMessage());
        }
    }

    /**
     * Handles the click on the "Cancel" button (or the Escape key): closes the window without sending anything.
     */
    @FXML
    private void onCancel() {
        stage.close();
    }
}