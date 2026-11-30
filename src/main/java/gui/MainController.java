package gui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import service.FriendshipService;
import service.UserService;
import utils.events.EntityChangeEvent;
import utils.observer.Observer;

/**
 * Controller of the main window ("main-view.fxml").
 * It receives the services through {@link #setServices(UserService, FriendshipService, int)},
 * uses only the services (never the repositories or SQL), and observes them,
 * so the window is reloaded every time the users or the friendships change.
 */
public class MainController implements Observer<EntityChangeEvent> {

    @FXML
    private Label infoLabel;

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
     * Called by an observed service after its data has changed; reloads the data shown in the window.
     *
     * @param event the change that happened (its type and the entity that was changed)
     */
    @Override
    public void update(EntityChangeEvent event) {
        loadData();
    }

    /**
     * Asks the user service for the total number of users and shows it in the window.
     */
    private void loadData() {
        int total = userService.getUsersOnPage(0, pageSize).getTotalNumberOfElements();
        infoLabel.setText("Users in the database: " + total);
    }
}
