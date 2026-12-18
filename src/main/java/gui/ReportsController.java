package gui;

import domain.ActivityEntry;
import domain.User;
import domain.UserStat;
import domain.validators.ValidationException;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Window;
import repository.RepositoryException;
import service.ReportService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Controller of the reports window ("reports-view.fxml"), opened from the main window for the current user.
 * The window has one tab for every report of {@link ReportService}; every report is computed only when
 * its button is pressed, and is shown in a table or in charts.
 * Invalid input (such as a missing date or a start date after the end date) and empty reports are not
 * shown as exceptions, but as messages with {@link MessageAlert}.
 */
public class ReportsController {
    @FXML
    private Label titleLabel;
    @FXML
    private TableView<ActivityEntry> historyTable;
    @FXML
    private TableColumn<ActivityEntry,String> historyDateColumn;
    @FXML
    private TableColumn<ActivityEntry,String> historyTypeColumn;
    @FXML
    private TableColumn<ActivityEntry,String> historyUserColumn;
    @FXML
    private TableColumn<ActivityEntry,String> historyStatusColumn;
    @FXML
    private DatePicker fromPicker;
    @FXML
    private DatePicker toPicker;
    @FXML
    private TableView<UserStat> topTable;
    @FXML
    private Spinner<Integer> topSpinner;
    @FXML
    private TableColumn<UserStat, String> topNameColumn;
    @FXML
    private TableColumn<UserStat, Long> topFriendsColumn;

    private final ObservableList<ActivityEntry> historyModel = FXCollections.observableArrayList();
    private final ObservableList<UserStat> topModel = FXCollections.observableArrayList();
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private ReportService reportService;
    private User user;

    /**
     * Creates the controller. It is called by the FXMLLoader (through reflection)
     * when "reports-view.fxml" is loaded, so it must stay public and without parameters.
     * The service and the current user are given later, through {@link #setService(ReportService, User)}.
     */
    public ReportsController(){}

    /**
     * Gives the controller the service that computes the reports and the user the reports are for,
     * and shows the name of that user at the top of the window.
     * Must be called after the FXML file is loaded, because the controller is created by the FXMLLoader.
     *
     * @param reportService the service that computes the reports
     * @param user          the current user of the main window, for whom the reports are computed
     */
    public void setService(ReportService reportService, User user){
        this.reportService = reportService;
        this.user = user;

        titleLabel.setText("Reports for " + user.getFirstName() + " " + user.getLastName());
    }

    /**
     * Prepares the tables of the window: tells every column which text of a row it shows and connects
     * every table to the list it displays. The rows are records, whose getters have no "get" prefix
     * and whose users are nested, so every column receives its text through a lambda instead of a
     * {@code PropertyValueFactory}. The period of the history report starts as the last month, and the
     * spinner for the number of top users allows values from 1 to 100 and starts at 3.
     * Called automatically by the FXMLLoader after the {@code @FXML} fields are set,
     * before {@link #setService(ReportService, User)}, so it must not use the service.
     */
    @FXML
    public void initialize(){
        fromPicker.setValue(LocalDate.now().minusMonths(1));
        toPicker.setValue(LocalDate.now());

        topSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 3));

        historyDateColumn.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().date().format(DATE_FORMAT)));
        historyTypeColumn.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().type().toString()));
        historyStatusColumn.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().status() == null ? "" : c.getValue().status().toString()));
        historyUserColumn.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().otherUser().getFirstName() + " " + c.getValue().otherUser().getLastName()));

        historyTable.setItems(historyModel);

        topNameColumn.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().user().getFirstName() + " " + c.getValue().user().getLastName()));
        topFriendsColumn.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().friendCount()));

        topTable.setItems(topModel);

    }

    /**
     * Handles the click on the "Show" button of the history tab (R1): computes the history of the current user
     * between the two chosen dates and shows it in the table, ordered chronologically.
     * If a date is missing, a warning is shown and nothing is computed. If the service refuses the period
     * (the start date is after the end date) or the data cannot be read, the table is emptied and the error
     * is shown. If there was no activity in the period, an information message says so.
     */
    @FXML
    public void onShowHistory(){
        var from = fromPicker.getValue();
        var to = toPicker.getValue();

        if(from == null || to == null) {
            MessageAlert.showMessage(getWindow(), Alert.AlertType.WARNING, "No dates selected",
                    "Please select both dates first.");
            return;
        }

        try{
            var r = reportService.activityHistory(user.getId(), from, to);
            historyModel.setAll(r);
            if(r.isEmpty()){
                MessageAlert.showMessage(getWindow(), Alert.AlertType.INFORMATION,"No activity", "There was no activity in this time period.");
            }
        }
        catch (ValidationException | RepositoryException | IllegalArgumentException e){
            historyModel.clear();
            MessageAlert.showErrorMessage(getWindow(), e.getMessage());
        }
    }

    /**
     * Handles the click on the "Show" button of the top users tab (R2): computes the top N users of the network
     * by number of friends, with N taken from the spinner, and shows them in the table.
     * If N is larger than the number of users, all the users are shown.
     * If the data cannot be read, the table is emptied and the error is shown;
     * if there are no users at all, an information message says so.
     */
    @FXML
    public void onShowTopUsers(){
        int n = topSpinner.getValue();

        try{
            var r = reportService.topUsers(n);
            topModel.setAll(r);
            if(r.isEmpty()){
                MessageAlert.showMessage(getWindow(), Alert.AlertType.INFORMATION,"No users", "There are no users.");
            }
        }
        catch (ValidationException | RepositoryException | IllegalArgumentException e){
            topModel.clear();
            MessageAlert.showErrorMessage(getWindow(), e.getMessage());
        }
    }

    /**
     * Returns the reports window, used as the owner of the messages shown by this controller.
     *
     * @return the window that contains the report tabs
     */
    private Window getWindow() {
        return historyTable.getScene().getWindow();
    }
}
