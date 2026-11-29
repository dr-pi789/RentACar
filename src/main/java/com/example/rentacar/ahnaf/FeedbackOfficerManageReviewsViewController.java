package com.example.rentacar.ahnaf;

import com.example.rentacar.Feedback;
import com.example.rentacar.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;

import java.io.*;

public class FeedbackOfficerManageReviewsViewController
{
    private User loggedInUser;
    @javafx.fxml.FXML
    private TableColumn<Feedback, String> carTC;
    @javafx.fxml.FXML
    private TableView<Feedback> reviewTV;
    @javafx.fxml.FXML
    private TableColumn<Feedback, String> reviewTC;
    @javafx.fxml.FXML
    private TableColumn<Feedback, String> customerTC;
    @javafx.fxml.FXML
    private Label errorLabel;
    @javafx.fxml.FXML
    private AnchorPane feedbackOfficerManageReviewsPane;

    public void setUser(User user) {
        this.loggedInUser = user;
    }

    @javafx.fxml.FXML
    public void initialize() {

        customerTC.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getCustomer().getName()
                                + " (ID: " + data.getValue().getCustomer().getId() + ")"
                ));
        carTC.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getCar().getModel()
                                + " (ID: " + data.getValue().getCar().getCarId() + ")"
                ));
        reviewTC.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getReview()));
    }

    @javafx.fxml.FXML
    public void viewFeedbackButtonOA(ActionEvent actionEvent) {

        Feedback selectedFeedback = reviewTV.getSelectionModel().getSelectedItem();
        if (selectedFeedback == null) {
            errorLabel.setText("Please select a feedback record first");
            return;
        }
        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Feedback Information");
        dialog.setHeaderText("Selected Feedback Details");

        ButtonType closeButton = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);

        dialog.getDialogPane().getButtonTypes().add(closeButton);

        String customerInfo =
                selectedFeedback.getCustomer().getName()
                        + " (ID: " + selectedFeedback.getCustomer().getId() + ")";

        String carInfo =
                selectedFeedback.getCar().getModel()
                        + " (ID: " + selectedFeedback.getCar().getCarId() + ")";

        String ratingInfo = selectedFeedback.getRating();
        String reviewInfo = selectedFeedback.getReview();

        GridPane grid = new GridPane();

        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Customer:"), 0, 0);
        grid.add(new Label(customerInfo), 1, 0);

        grid.add(new Label("Car:"), 0, 1);
        grid.add(new Label(carInfo), 1, 1);

        grid.add(new Label("Rating:"), 0, 2);
        grid.add(new Label(ratingInfo + "/10"), 1, 2);

        grid.add(new Label("Review:"), 0, 3);
        grid.add(new Label(reviewInfo), 1, 3);

        dialog.getDialogPane().setContent(grid);
        dialog.showAndWait();
    }

    @javafx.fxml.FXML
    public void previousPageButtonOA(ActionEvent actionEvent) throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("FeedbackOfficerDashboardView.fxml"));
        Node node = loader.load();
        feedbackOfficerManageReviewsPane.getChildren().setAll(node);

        FeedbackOfficerDashboardViewController controller = loader.getController();
        controller.setUser(loggedInUser);

    }

    @javafx.fxml.FXML
    public void viewReviewsButtonOA(ActionEvent actionEvent) {

        reviewTV.getItems().clear();
        try {
            ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream("Feedback.bin"));
            while (true) {
                try {
                    Feedback f = (Feedback) ois.readObject();
                    reviewTV.getItems().add(f);
                } catch (EOFException eof) {
                    break;
                }
            }
            ois.close();
            errorLabel.setText("All reviews loaded successfully");
        } catch (FileNotFoundException e) {
            errorLabel.setText("No feedback records found");
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}