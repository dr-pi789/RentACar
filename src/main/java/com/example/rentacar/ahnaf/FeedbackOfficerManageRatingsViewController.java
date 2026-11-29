package com.example.rentacar.ahnaf;

import com.example.rentacar.Feedback;
import com.example.rentacar.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;

import java.io.*;

public class FeedbackOfficerManageRatingsViewController
{
    private User loggedInUser;
    public void setUser(User user) {
        this.loggedInUser = user;
    }

    @javafx.fxml.FXML
    private TableView<Feedback> ratingTV;
    @javafx.fxml.FXML
    private TableColumn<Feedback, String> carTC;
    @javafx.fxml.FXML
    private TableColumn<Feedback, String> ratingTC;
    @javafx.fxml.FXML
    private AnchorPane feedbackOfficerManageRatingsPane;
    @javafx.fxml.FXML
    private TableColumn<Feedback, String> customerTC;
    @javafx.fxml.FXML
    private ComboBox<String> ratingFilteringCB;
    @javafx.fxml.FXML
    private Label errorLabel;
    @javafx.fxml.FXML
    private ComboBox<String> ratingModelFilteringCB;

    @javafx.fxml.FXML
    public void initialize() {

        ratingFilteringCB.getItems().addAll("1", "2", "3", "4", "5", "6", "7", "8", "9", "10");
        ratingModelFilteringCB.getItems().addAll("Hyundai", "Nissan", "Honda", "Toyota", "Volkswagen", "Ford", "Audi", "BMW");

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

        ratingTC.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getRating()));
    }

    @javafx.fxml.FXML
    public void previousPageButtonOA(ActionEvent actionEvent) throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("FeedbackOfficerDashboardView.fxml"));
        Node node = loader.load();
        feedbackOfficerManageRatingsPane.getChildren().setAll(node);

        FeedbackOfficerDashboardViewController controller = loader.getController();
        controller.setUser(loggedInUser);

    }

    @javafx.fxml.FXML
    public void viewRatingsButtonOA(ActionEvent actionEvent) {

        ratingTV.getItems().clear();

        try {

            ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream("Feedback.bin"));

            while (true) {
                try {

                    Feedback f = (Feedback) ois.readObject();

                    ratingTV.getItems().add(f);

                } catch (EOFException eof) {
                    break;
                }
            }

            ois.close();

            errorLabel.setText("All ratings loaded successfully");

        } catch (FileNotFoundException e) {
            errorLabel.setText("No feedback records found");

        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    @javafx.fxml.FXML
    public void filterRatingsButtonOA(ActionEvent actionEvent) {

        String selectedRating = ratingFilteringCB.getValue();

        if (selectedRating == null) {
            errorLabel.setText("Please select a rating first");
            return;
        }

        ratingTV.getItems().clear();

        try {

            ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream("Feedback.bin"));

            while (true) {
                try {

                    Feedback f = (Feedback) ois.readObject();

                    if (f.getRating().equals(selectedRating)) {
                        ratingTV.getItems().add(f);
                    }

                } catch (EOFException eof) {
                    break;
                }
            }

            ois.close();

            errorLabel.setText("Ratings filtered successfully");

        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    @javafx.fxml.FXML
    public void filterModelButtonOA(ActionEvent actionEvent) {

        String selectedModel = ratingModelFilteringCB.getValue();

        if (selectedModel == null) {
            errorLabel.setText("Please select a car model first");
            return;
        }

        ratingTV.getItems().clear();

        try {

            ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream("Feedback.bin"));

            while (true) {
                try {

                    Feedback f = (Feedback) ois.readObject();

                    if (f.getCar().getModel().equalsIgnoreCase(selectedModel)) {
                        ratingTV.getItems().add(f);
                    }

                } catch (EOFException eof) {
                    break;
                }
            }

            ois.close();

            errorLabel.setText("Ratings filtered by car model successfully");

        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    @javafx.fxml.FXML
    public void otherFunctionsButtonOA(ActionEvent actionEvent) throws IOException{

        FXMLLoader loader = new FXMLLoader(getClass().getResource("FeedbackOfficerOtherFunctionsView.fxml"));
        Node node = loader.load();
        feedbackOfficerManageRatingsPane.getChildren().setAll(node);

        FeedbackOfficerOtherFunctionsViewController controller = loader.getController();
        controller.setUser(loggedInUser);

    }
}