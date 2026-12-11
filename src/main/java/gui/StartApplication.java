package gui;

import domain.validators.ValidationException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import repository.RepositoryException;
import service.ServiceFactory;

import java.io.IOException;


/**
 * Entry point of the JavaFX application.
 * JavaFX creates an object of this class when the application starts
 * and calls {@link #start(Stage)} to open the main window of the social network.
 */
public class StartApplication extends Application {
    /**
     * Creates the application object. It is called by JavaFX (through reflection)
     * when the application starts, so it must stay public and without parameters.
     */
    public StartApplication() {
    }

    /**
     * Builds the services through {@link ServiceFactory}, loads the main window from the "main-view.fxml" file,
     * gives the services to its controller and shows the window.
     * Called by JavaFX after the application object is created.
     * If the services cannot be built (for example because "config.properties" is missing or has invalid values)
     * or the FXML file cannot be loaded, the error is shown with a {@link MessageAlert} without an owner window
     * (none exists yet) and the application is closed with {@link Platform#exit()}.
     *
     * @param stage the main window of the application, created by JavaFX
     */
    @Override
    public void start(Stage stage) {
        try {
            ServiceFactory services = ServiceFactory.getInstance();

            FXMLLoader loader = new FXMLLoader(StartApplication.class.getResource("main-view.fxml"));
            Scene scene = new Scene(loader.load());

            MainController controller = loader.getController();
            controller.setServices(services.getUserService(),
                    services.getFriendshipService(), services.getFriendRequestService(),
                    services.getReportService(), services.getPageSize());

            stage.setScene(scene);
            stage.setTitle("Social Network");
            stage.show();
        } catch (ValidationException | RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(null, "The application could not start: " + e.getMessage());
            Platform.exit();
        } catch (IOException e) {
            MessageAlert.showErrorMessage(null, "The main window could not be loaded: " + e.getMessage());
            Platform.exit();
        }
    }

    /**
     * Starts the JavaFX application. The method returns only after the main window is closed.
     *
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}