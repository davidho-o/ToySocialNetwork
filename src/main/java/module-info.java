/**
 * The social network application: users, friendships and friend requests,
 * stored in a PostgreSQL database and shown in a JavaFX graphical interface.
 */
module socialnetwork {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;

    opens gui to javafx.fxml;
    opens domain to javafx.base;
    exports gui;
}