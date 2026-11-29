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
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

public class FeedbackOfficerOtherFunctionsViewController
{
    private User loggedInUser;
    public void setUser(User user) {
        this.loggedInUser = user;
    }

    @javafx.fxml.FXML
    private AnchorPane feedbackOtherFunctionsPane;
    @javafx.fxml.FXML
    private TableColumn<Feedback, String> carTC;
    @javafx.fxml.FXML
    private TableColumn<Feedback, String> ratingTC;
    @javafx.fxml.FXML
    private Label outputLabel;
    @javafx.fxml.FXML
    private TableView<Feedback> ratingOtherFunctionsTV;
    @javafx.fxml.FXML
    private TableColumn<Feedback, String> customerTC;
    @javafx.fxml.FXML
    private Label errorLabel;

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
        ratingTC.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getRating()));
    }

    private ArrayList<Feedback> readAllFeedbacks() throws Exception {

        ArrayList<Feedback> feedbacks = new ArrayList<>();
        ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream("Feedback.bin"));
        while (true) {
            try {
                Feedback f = (Feedback) ois.readObject();
                feedbacks.add(f);
            } catch (EOFException eof) {
                break;
            }
        }
        ois.close();
        return feedbacks;
    }

    @javafx.fxml.FXML
    public void calculateAverageRatingButtonOA(ActionEvent actionEvent) {

        try {
            ArrayList<Feedback> feedbacks = readAllFeedbacks();
            if (feedbacks.isEmpty()) {
                outputLabel.setText("Result: $0");
                errorLabel.setText("No ratings available");
                return;
            }
            float totalRating = 0;
            for (Feedback f : feedbacks) {
                totalRating += Integer.parseInt(f.getRating());
            }
            float averageRating = totalRating / feedbacks.size();
            outputLabel.setText("Result: " + averageRating);
            errorLabel.setText("Average rating calculated successfully");
        } catch (FileNotFoundException e) {
            outputLabel.setText("Result: 0");
            errorLabel.setText("No feedback records found");
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    @javafx.fxml.FXML
    public void previousPageButtonOA(ActionEvent actionEvent) throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("FeedbackOfficerManageRatingsView.fxml"));
        Node node = loader.load();
        feedbackOtherFunctionsPane.getChildren().setAll(node);

        FeedbackOfficerManageRatingsViewController controller = loader.getController();
        controller.setUser(loggedInUser);

    }

    @javafx.fxml.FXML
    public void viewRatingsButtonOA(ActionEvent actionEvent) {

        ratingOtherFunctionsTV.getItems().clear();
        try {
            ArrayList<Feedback> feedbacks = readAllFeedbacks();
            ratingOtherFunctionsTV.getItems().addAll(feedbacks);
            errorLabel.setText("All ratings loaded successfully");
        } catch (FileNotFoundException e) {
            errorLabel.setText("No feedback records found");
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    @javafx.fxml.FXML

    public void viewHighestRatedCarsButtonOA(ActionEvent actionEvent) {

        ratingOtherFunctionsTV.getItems().clear();
        try {
            ArrayList<Feedback> feedbacks = readAllFeedbacks();
            if (feedbacks.isEmpty()) {
                errorLabel.setText("No ratings available");
                return;
            }
            Collections.sort(feedbacks, (f1, f2) ->
                    Integer.compare(
                            Integer.parseInt(f2.getRating()),
                            Integer.parseInt(f1.getRating())
                    )
            );
            ratingOtherFunctionsTV.getItems().addAll(feedbacks);
            errorLabel.setText("Highest-rated cars displayed successfully");
        } catch (FileNotFoundException e) {
            errorLabel.setText("No feedback records found");
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText(
                    e.getClass().getSimpleName() + ": " + e.getMessage()
            );
        }
    }

    @javafx.fxml.FXML
    public void calculateTotalRatingsButtonOA(ActionEvent actionEvent) {

        try {
            ArrayList<Feedback> feedbacks = readAllFeedbacks();
            int totalRatings = feedbacks.size();
            outputLabel.setText("Result: " + totalRatings);
            errorLabel.setText("Total ratings calculated successfully");
        } catch (FileNotFoundException e) {
            outputLabel.setText("Result: 0");
            errorLabel.setText("No feedback records found");
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}