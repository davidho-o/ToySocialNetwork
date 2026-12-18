package gui;

import domain.User;
import domain.validators.ValidationException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import repository.RepositoryException;
import service.FriendshipService;
import service.ReportService;
import service.UserService;
import utils.events.EntityChangeEvent;
import utils.observer.Observer;
import utils.paging.Page;

import java.io.IOException;
import domain.FriendRequestDTO;
import domain.StatusRequest;
import service.FriendRequestService;

/**
 * Controller of the main window ("main-view.fxml").
 * On the left it shows the users in a table, one page at a time, with buttons for the previous and the next page,
 * and lets the user add, edit (in a separate window) and delete (after a confirmation) users.
 * The user selected in the table is the current user: on the right, the window shows the friends
 * of the current user (one page at a time) and the friend requests they received, which can be accepted
 * or rejected, and lets the current user send a friend request and see their reports (each in a separate window).
 * It receives the services through {@link #setServices(UserService, FriendshipService,FriendRequestService, ReportService, int)},
 * uses only the services (never the repositories or SQL), and observes them,
 * so everything shown is reloaded every time the users, the friendships or the friend requests change.
 */
public class MainController implements Observer<EntityChangeEvent> {

    @FXML
    private Label infoLabel;
    @FXML
    private TableView<User> usersTable;
    @FXML
    private TableColumn<User, Long> idColumn;
    @FXML
    private TableColumn<User, String> firstNameColumn;
    @FXML
    private TableColumn<User, String> lastNameColumn;
    @FXML
    private Label pageLabel;
    @FXML
    private Button previousButton;
    @FXML
    private Button nextButton;
    @FXML
    private Label currentUserLabel;
    @FXML
    private TableView<User> friendsTable;
    @FXML
    private TableColumn<User, String> friendFirstNameColumn;
    @FXML
    private TableColumn<User, String> friendLastNameColumn;
    @FXML
    private Label friendsPageLabel;
    @FXML
    private Button previousFriendsButton;
    @FXML
    private Button nextFriendsButton;
    @FXML
    private TableView<FriendRequestDTO> requestsTable;
    @FXML
    private TableColumn<FriendRequestDTO, String> requestFromColumn;
    @FXML
    private TableColumn<FriendRequestDTO, String> requestDateColumn;
    @FXML
    private TableColumn<FriendRequestDTO, StatusRequest> requestStatusColumn;

    private final ObservableList<User> usersModel = FXCollections.observableArrayList();
    private int currentPage = 0;
    private int totalPages = 0;

    private UserService userService;
    private FriendshipService friendshipService;
    private ReportService reportService;
    private int pageSize;

    private final ObservableList<User> friendsModel = FXCollections.observableArrayList();
    private final ObservableList<FriendRequestDTO> requestsModel = FXCollections.observableArrayList();
    private User currentUser = null;
    private int friendsPage = 0;
    private int friendsTotalPages = 0;

    private FriendRequestService friendRequestService;

    /**
     * Creates the controller. It is called by the FXMLLoader (through reflection)
     * when "main-view.fxml" is loaded, so it must stay public and without parameters.
     * The services are given later, through {@link #setServices(UserService, FriendshipService,FriendRequestService, ReportService, int)}.
     */
    public MainController() {
    }

    /**
     * Gives the controller the services it works with, registers the controller as an observer
     * of all three services and loads the data shown in the window for the first time
     * (no user is selected yet, so the right side only asks for a selection).
     * Must be called after the FXML file is loaded, because the controller is created by the FXMLLoader.
     *
     * @param userService          the service that manages the users
     * @param friendshipService    the service that manages the friendships
     * @param friendRequestService the service that manages the friend requests
     * @param reportService        the service that computes the reports of the current user
     * @param pageSize             the number of elements shown on a page, for both the users and the friends
     */
    public void setServices(UserService userService, FriendshipService friendshipService,
                            FriendRequestService friendRequestService, ReportService reportService,int pageSize) {
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.friendRequestService = friendRequestService;
        this.reportService = reportService;
        this.pageSize = pageSize;

        userService.addObserver(this);
        friendshipService.addObserver(this);
        friendRequestService.addObserver(this);

        loadData();
        loadCurrentUserData();
    }

    /**
     * Prepares the three tables (users, friends and received requests): tells every column which property
     * of a row it shows and connects every table to the list it displays. It also registers a listener
     * on the selection of the users table, so the current user changes every time another user is selected.
     * Called automatically by the FXMLLoader after the {@code @FXML} fields are set,
     * before {@link #setServices(UserService, FriendshipService,FriendRequestService, ReportService, int)}, so it must not use the services.
     */
    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        usersTable.setItems(usersModel);

        friendFirstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        friendLastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        friendsTable.setItems(friendsModel);

        requestFromColumn.setCellValueFactory(new PropertyValueFactory<>("fromName"));
        requestDateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        requestStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        requestsTable.setItems(requestsModel);

        usersTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldUser, newUser) -> onCurrentUserChanged(newUser));
    }

    /**
     * Called by an observed service after its data has changed; reloads the data shown in the window:
     * the current page of users and the friends and requests of the current user.
     *
     * @param event the change that happened (its type and the entity that was changed)
     */
    @Override
    public void update(EntityChangeEvent event) {
        loadData();
        loadCurrentUserData();
    }

    /**
     * Loads the current page of users from the user service and shows it in the table,
     * together with the total number of users and the text "Page x of y".
     * If the current page no longer exists (for example after the last user on it was removed),
     * the last existing page is shown instead. The previous / next buttons are disabled
     * on the first / last page.
     * If the users cannot be loaded (for example because the database is not reachable), the error is shown
     * with a {@link MessageAlert} and the label above the table says so. The error is handled here, and not by
     * the callers, because this method is also called by {@link #update(EntityChangeEvent)} after an action
     * that succeeded: a failed reload must not look like a failed action.
     */
    private void loadData() {
        try {
            Page<User> page = userService.getUsersOnPage(currentPage, pageSize);
            int total = page.getTotalNumberOfElements();
            totalPages = numberOfPages(total);

            if (totalPages > 0 && currentPage >= totalPages) {
                currentPage = totalPages - 1;
                page = userService.getUsersOnPage(currentPage, pageSize);
            }

            usersModel.setAll(page.getElementsOnPage());

            infoLabel.setText("Users in the database: " + total);
            if (totalPages == 0) {
                pageLabel.setText("There are no users.");
            } else {
                pageLabel.setText("Page " + (currentPage + 1) + " of " + totalPages);
            }

            previousButton.setDisable(currentPage == 0);
            nextButton.setDisable(currentPage >= totalPages - 1);
        } catch (ValidationException | RepositoryException | IllegalArgumentException e) {
            infoLabel.setText("The users could not be loaded.");
            MessageAlert.showErrorMessage(getWindow(), e.getMessage());
        }
    }

    /**
     * Computes how many pages are needed for the given number of elements, rounding up
     * (for example 7 elements with 2 on a page need 4 pages).
     *
     * @param totalNumberOfElements the total number of elements
     * @return the number of pages, 0 if there are no elements
     */
    private int numberOfPages(int totalNumberOfElements) {
        return (totalNumberOfElements + pageSize - 1) / pageSize;
    }

    /**
     * Called by the selection listener of the users table every time the selected user changes.
     * The selected user becomes the current user, and their friends are shown from the first page.
     * When the users table is reloaded, the selection is cleared and then the same user is selected again
     * (users are equal by ID); when the selected user is no longer in the table (deleted, or another page
     * is shown), the selection stays empty and there is no current user.
     *
     * @param user the user selected now, or null if no user is selected
     */
    private void onCurrentUserChanged(User user) {
        currentUser = user;
        friendsPage = 0;
        loadCurrentUserData();
    }

    /**
     * Shows the right side of the window for the current user: their name, their friends and their received
     * friend requests. If there is no current user, the tables are emptied, the friends paging buttons are
     * disabled and a message asks for a user to be selected.
     * If the friends or the requests cannot be loaded, both tables are emptied (so they never show the data
     * of the previous user) and a single error message is shown with a {@link MessageAlert}.
     * It is the only method that calls {@link #loadFriends()} and {@link #loadRequests()}, so their errors
     * are always handled here.
     */
    private void loadCurrentUserData() {
        if (currentUser == null) {
            currentUserLabel.setText("No user selected. Select a user in the table.");
            friendsModel.clear();
            requestsModel.clear();
            friendsPageLabel.setText("");
            previousFriendsButton.setDisable(true);
            nextFriendsButton.setDisable(true);
            return;
        }

        currentUserLabel.setText("Current user: " + currentUser.getFirstName() + " " + currentUser.getLastName());
        try{
            loadFriends();
            loadRequests();
        }catch(ValidationException | RepositoryException | IllegalArgumentException e){
            friendsModel.clear();
            requestsModel.clear();
            friendsPageLabel.setText("");
            MessageAlert.showErrorMessage(getWindow(), e.getMessage());
        }
    }

    /**
     * Loads the current page of friends of the current user from the friendship service and shows it,
     * together with the text "Page x of y" (or "No friends yet."). It works like the paging of the users:
     * if the current page of friends no longer exists, the last existing page is shown instead,
     * and the previous / next buttons are disabled on the first / last page.
     * Must be called only when there is a current user.
     */
    private void loadFriends() {
        Page<User> page = friendshipService.getFriendsOnPage(currentUser.getId(), friendsPage, pageSize);
        int total = page.getTotalNumberOfElements();
        friendsTotalPages = numberOfPages(total);

        if (friendsTotalPages > 0 && friendsPage >= friendsTotalPages) {
            friendsPage = friendsTotalPages - 1;
            page = friendshipService.getFriendsOnPage(currentUser.getId(), friendsPage, pageSize);
        }

        friendsModel.setAll(page.getElementsOnPage());

        if (friendsTotalPages == 0) {
            friendsPageLabel.setText("No friends yet.");
        } else {
            friendsPageLabel.setText("Page " + (friendsPage + 1) + " of " + friendsTotalPages);
        }

        previousFriendsButton.setDisable(friendsPage == 0);
        nextFriendsButton.setDisable(friendsPage >= friendsTotalPages - 1);
    }

    /**
     * Loads all the friend requests received by the current user, with any status, and shows them in the table.
     * The service gives them as {@link FriendRequestDTO} objects, which already contain the sender's name.
     * Must be called only when there is a current user.
     */
    private void loadRequests() {
        requestsModel.setAll(friendRequestService.getReceivedRequestDTOs(currentUser.getId()));
    }

    /**
     * Handles the click on the "Previous" button under the friends table:
     * shows the previous page of friends of the current user, if there is one.
     * The data is reloaded through {@link #loadCurrentUserData()}, which handles the errors.
     */
    @FXML
    private void onPreviousFriendsPage() {
        if (friendsPage > 0) {
            friendsPage--;
            loadCurrentUserData();
        }
    }

    /**
     * Handles the click on the "Next" button under the friends table:
     * shows the next page of friends of the current user, if there is one.
     * The data is reloaded through {@link #loadCurrentUserData()}, which handles the errors.
     */
    @FXML
    private void onNextFriendsPage() {
        if (friendsPage < friendsTotalPages - 1) {
            friendsPage++;
            loadCurrentUserData();
        }
    }

    /**
     * Handles the click on the "Accept" button: the current user accepts the friend request selected in the table.
     */
    @FXML
    private void onAcceptRequest() {
        answerSelectedRequest(true);
    }

    /**
     * Handles the click on the "Reject" button: the current user rejects the friend request selected in the table.
     */
    @FXML
    private void onRejectRequest() {
        answerSelectedRequest(false);
    }

    /**
     * Answers the friend request selected in the requests table, in the name of the current user.
     * The rules (only the receiver answers, and only once) are checked by the service; if it refuses,
     * its message is shown. The window is not refreshed here: the service notifies this controller.
     * If no request is selected, a warning is shown instead.
     *
     * @param accept true to accept the request, false to reject it
     */
    private void answerSelectedRequest(boolean accept) {
        FriendRequestDTO selected = requestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageAlert.showMessage(getWindow(), Alert.AlertType.WARNING, "No request selected",
                    "Select a friend request first.");
            return;
        }

        try {
            if (accept) {
                friendRequestService.acceptRequest(selected.getId(), currentUser.getId());
            } else {
                friendRequestService.rejectRequest(selected.getId(), currentUser.getId());
            }
        } catch (ValidationException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(getWindow(), e.getMessage());
        }
    }

    /**
     * Handles the click on the "Send friend request..." button: opens the window used to send a friend request
     * ("send-request-view.fxml") as a modal window above the main window, with the current user as the sender.
     * If there is no current user, a warning is shown instead. If the window cannot be loaded, or the users
     * shown in it cannot be read, an error message is shown and the window is not opened.
     */
    @FXML
    private void onSendRequest() {
        if (currentUser == null) {
            MessageAlert.showMessage(getWindow(), Alert.AlertType.WARNING, "No user selected",
                    "Select in the table the user who sends the request.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(MainController.class.getResource("send-request-view.fxml"));
            Scene scene = new Scene(loader.load());

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Send friend request");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(getWindow());
            dialogStage.setScene(scene);

            SendRequestController controller = loader.getController();
            controller.setService(userService, friendRequestService, dialogStage, currentUser);

            dialogStage.show();
        } catch (IOException e) {
            MessageAlert.showErrorMessage(getWindow(), "The send request window could not be opened: " + e.getMessage());
        }catch (ValidationException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(getWindow(), e.getMessage());
        }
    }

    /**
     * Handles the click on the "Previous" button: shows the previous page of users, if there is one.
     */
    @FXML
    private void onPreviousPage() {
        if (currentPage > 0) {
            currentPage--;
            loadData();
        }
    }

    /**
     * Handles the click on the "Next" button: shows the next page of users, if there is one.
     */
    @FXML
    private void onNextPage() {
        if (currentPage < totalPages - 1) {
            currentPage++;
            loadData();
        }
    }

    /**
     * Handles the click on the "Add" button: opens the edit window with empty fields, to add a new user.
     */
    @FXML
    private void onAddUser() {
        showEditWindow(null);
    }

    /**
     * Handles the click on the "Edit" button: opens the edit window filled with the user selected in the table.
     * If no user is selected, a warning is shown instead.
     */
    @FXML
    private void onEditUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageAlert.showMessage(getWindow(), Alert.AlertType.WARNING, "No user selected",
                    "Select a user in the table first.");
            return;
        }
        showEditWindow(selected);
    }

    /**
     * Handles the click on the "Delete" button: asks for a confirmation and then removes the user
     * selected in the table, together with their friendships.
     * If no user is selected, a warning is shown instead; if the user cannot be removed, an error message is shown.
     */
    @FXML
    private void onDeleteUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageAlert.showMessage(getWindow(), Alert.AlertType.WARNING, "No user selected",
                    "Select a user in the table first.");
            return;
        }

        boolean confirmed = MessageAlert.showConfirmation(getWindow(),
                "Delete " + selected.getFirstName() + " " + selected.getLastName()
                        + "? Their friendships will be deleted too.");
        if (!confirmed) {
            return;
        }

        try {
            userService.removeUser(selected.getId());
        } catch (ValidationException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(getWindow(), e.getMessage());
        }
    }

    /**
     * Opens the window used to add or edit a user ("edit-user-view.fxml") as a modal window
     * above the main window, and gives its controller the user service, the new window and the user.
     * The table is not refreshed here: the user service notifies this controller after the user is saved.
     *
     * @param user the user to edit, or null to add a new user
     */
    private void showEditWindow(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(MainController.class.getResource("edit-user-view.fxml"));
            Scene scene = new Scene(loader.load());

            Stage dialogStage = new Stage();
            dialogStage.setTitle(user == null ? "Add user" : "Edit user");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(getWindow());
            dialogStage.setScene(scene);

            EditUserController controller = loader.getController();
            controller.setService(userService, dialogStage, user);

            dialogStage.show();
        } catch (IOException e) {
            MessageAlert.showErrorMessage(getWindow(), "The edit window could not be opened: " + e.getMessage());
        }
    }

    /**
     * Returns the main window, used as the owner of the messages and of the edit window.
     *
     * @return the window that contains the users table
     */
    private Window getWindow() {
        return usersTable.getScene().getWindow();
    }

    /**
     * Handles the click on the "Reports..." button: opens the reports window ("reports-view.fxml")
     * as a modal window above the main window, with the reports computed for the current user.
     * If there is no current user, a warning is shown instead. If the window cannot be loaded,
     * an error message is shown and the window is not opened.
     */
    @FXML
    private void onOpenReports() {
        if (currentUser == null) {
            MessageAlert.showMessage(getWindow(), Alert.AlertType.WARNING, "No user selected",
                    "Select in the table the user who you want to see the reports on.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(MainController.class.getResource("reports-view.fxml"));
            Scene scene = new Scene(loader.load());

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Reports");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(getWindow());
            dialogStage.setScene(scene);

            ReportsController controller = loader.getController();
            controller.setService(reportService,currentUser);

            dialogStage.show();
        } catch (IOException e) {
            MessageAlert.showErrorMessage(getWindow(), "The request window could not be opened: " + e.getMessage());
        }catch (ValidationException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(getWindow(), e.getMessage());
        }
    }
}
