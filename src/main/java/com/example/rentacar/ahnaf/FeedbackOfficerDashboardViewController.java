package com.example.rentacar.ahnaf;

import com.example.rentacar.User;
import com.example.rentacar.alishba.CustomerDashboardViewController;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;
import java.util.Optional;

public class FeedbackOfficerDashboardViewController
{
    private User loggedInUser;
    public void setUser(User user) {
        this.loggedInUser = user;

        feedbackIdLabel.setText(String.valueOf(loggedInUser.getId()));
        feedbackNameLabel.setText(loggedInUser.getName());
    }

    @javafx.fxml.FXML
    private Label feedbackIdLabel;
    @javafx.fxml.FXML
    private Label feedbackNameLabel;
    @javafx.fxml.FXML
    private AnchorPane feedbackOfficerPane;

    @javafx.fxml.FXML
    public void initialize() {
    }

    @javafx.fxml.FXML
    public void signOutButtonOA(ActionEvent actionEvent) throws IOException {
        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Sign Out");
        dialog.setHeaderText(null);
        dialog.setContentText("Would you like to sign out?");
        ButtonType yesButton = new ButtonType("Yes");
        ButtonType noButton = new ButtonType("No");

        dialog.getDialogPane().getButtonTypes().addAll(yesButton, noButton);
        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == yesButton) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/rentacar/FirstPageView.fxml"));
            Node node = loader.load();
            feedbackOfficerPane.getChildren().setAll(node);
        }
    }

    @javafx.fxml.FXML
    public void manageReviewsButtonOA(ActionEvent actionEvent) throws IOException{

        FXMLLoader loader = new FXMLLoader(getClass().getResource("FeedbackOfficerManageReviewsView.fxml"));
        Node node = loader.load();
        feedbackOfficerPane.getChildren().setAll(node);

        FeedbackOfficerManageReviewsViewController controller = loader.getController();
        controller.setUser(loggedInUser);

    }

    @javafx.fxml.FXML
    public void manageRatingsButtonOA(ActionEvent actionEvent) throws IOException{

        FXMLLoader loader = new FXMLLoader(getClass().getResource("FeedbackOfficerManageRatingsView.fxml"));
        Node node = loader.load();
        feedbackOfficerPane.getChildren().setAll(node);

        FeedbackOfficerManageRatingsViewController controller = loader.getController();
        controller.setUser(loggedInUser);

    }
}