package gui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

import java.net.URL;
import java.util.Optional;

/**
 * Helper class with static methods that show small message windows (alerts):
 * general messages, error messages and yes/no confirmations.
 * Every alert is shown above the given owner window and waits until the user closes it.
 * Every alert uses the application's style sheet ("style.css"), so it looks like the other windows.
 */
public class MessageAlert {

    /**
     * The style sheet of the application, the same one the windows load from their FXML files,
     * or null if it cannot be found.
     */
    private static final URL STYLESHEET = MessageAlert.class.getResource("style.css");

    /**
     * The class has only static methods, so no objects of it are created.
     */
    private MessageAlert() {
    }

    /**
     * Shows a message of the given type and waits until the user closes it.
     *
     * @param owner  the window the message is shown above
     * @param type   the type of the message (for example WARNING or INFORMATION), which decides its icon
     * @param header the short title shown inside the message, or null for none
     * @param text   the text of the message
     */
    public static void showMessage(Window owner, Alert.AlertType type, String header, String text) {
        Alert message = new Alert(type);
        message.initOwner(owner);
        applyStyle(message);
        message.setHeaderText(header);
        message.setContentText(text);
        message.showAndWait();
    }

    /**
     * Shows an error message and waits until the user closes it.
     *
     * @param owner the window the message is shown above
     * @param text  the text of the error, usually the message of the exception that was caught
     */
    public static void showErrorMessage(Window owner, String text) {
        Alert message = new Alert(Alert.AlertType.ERROR);
        message.initOwner(owner);
        applyStyle(message);
        message.setTitle("Error");
        message.setHeaderText(null);
        message.setContentText(text);
        message.showAndWait();
    }

    /**
     * Asks the user to confirm an action, with the buttons OK and Cancel, and waits for the answer.
     *
     * @param owner the window the question is shown above
     * @param text  the question shown to the user
     * @return true if the user pressed OK, false if they pressed Cancel or closed the window
     */
    public static boolean showConfirmation(Window owner, String text) {
        Alert message = new Alert(Alert.AlertType.CONFIRMATION);
        message.initOwner(owner);
        applyStyle(message);
        message.setTitle("Confirmation");
        message.setHeaderText(null);
        message.setContentText(text);
        Optional<ButtonType> answer = message.showAndWait();
        return answer.isPresent() && answer.get() == ButtonType.OK;
    }

    /**
     * Gives an alert the application's style sheet. An alert has its own window and scene,
     * so it does not get the style of the window it is shown above.
     * If the style sheet cannot be found, the alert keeps the default JavaFX look.
     *
     * @param alert the alert to style
     */
    private static void applyStyle(Alert alert) {
        if (STYLESHEET != null) {
            alert.getDialogPane().getStylesheets().add(STYLESHEET.toExternalForm());
        }
    }
}
