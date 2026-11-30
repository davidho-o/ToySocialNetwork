package gui;

import domain.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import service.FriendshipService;
import service.UserService;
import utils.events.EntityChangeEvent;
import utils.observer.Observer;
import utils.paging.Page;

/**
 * Controller of the main window ("main-view.fxml").
 * It shows the users in a table, one page at a time, with buttons for the previous and the next page.
 * It receives the services through {@link #setServices(UserService, FriendshipService, int)},
 * uses only the services (never the repositories or SQL), and observes them,
 * so the table and the number of pages are reloaded every time the users or the friendships change.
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

    private final ObservableList<User> usersModel = FXCollections.observableArrayList();
    private int currentPage = 0;
    private int totalPages = 0;

    private UserService userService;
    private FriendshipService friendshipService;
    private int pageSize;

    /**
     * Creates the controller. It is called by the FXMLLoader (through reflection)
     * when "main-view.fxml" is loaded, so it must stay public and without parameters.
     * The services are given later, through {@link #setServices(UserService, FriendshipService, int)}.
     */
    public MainController() {
    }

    /**
     * Gives the controller the services it works with, registers the controller as an observer
     * of both services and loads the data shown in the window for the first time.
     * Must be called after the FXML file is loaded, because the controller is created by the FXMLLoader.
     *
     * @param userService       the service that manages the users
     * @param friendshipService the service that manages the friendships
     * @param pageSize          the number of elements shown on a page
     */
    public void setServices(UserService userService, FriendshipService friendshipService, int pageSize) {
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.pageSize = pageSize;

        userService.addObserver(this);
        friendshipService.addObserver(this);

        loadData();
    }

    /**
     * Prepares the table: tells every column which property of a {@link User} it shows
     * and connects the table to the list of users it displays.
     * Called automatically by the FXMLLoader after the {@code @FXML} fields are set,
     * before {@link #setServices(UserService, FriendshipService, int)}, so it must not use the services.
     */
    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        usersTable.setItems(usersModel);
    }

    /**
     * Called by an observed service after its data has changed; reloads the data shown in the window.
     *
     * @param event the change that happened (its type and the entity that was changed)
     */
    @Override
    public void update(EntityChangeEvent event) {
        loadData();
    }

    /**
     * Loads the current page of users from the user service and shows it in the table,
     * together with the total number of users and the text "Page x of y".
     * If the current page no longer exists (for example after the last user on it was removed),
     * the last existing page is shown instead. The previous / next buttons are disabled
     * on the first / last page.
     */
    private void loadData() {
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
}
