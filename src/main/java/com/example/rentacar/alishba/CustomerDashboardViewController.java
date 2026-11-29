package com.example.rentacar.alishba;

import com.example.rentacar.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;

import javax.imageio.IIOException;
import java.io.IOException;
import java.util.Optional;

public class CustomerDashboardViewController
{
    private User loggedInUser;
    @javafx.fxml.FXML
    private Label customerBalanceLabel;

    public void setUser(User user) {
        this.loggedInUser = user;

        customerIdLabel.setText(String.valueOf(loggedInUser.getId()));
        customerNameLabel.setText(loggedInUser.getName());
        Customer customer = (Customer) loggedInUser;
        customerBalanceLabel.setText(String.valueOf("$" + customer.getBalance()));
    }

    @javafx.fxml.FXML
    private AnchorPane customerPane;
    @javafx.fxml.FXML
    private Label customerIdLabel;
    @javafx.fxml.FXML
    private Label customerNameLabel;

    @javafx.fxml.FXML
    public void initialize() {
    }

    @javafx.fxml.FXML
    public void viewCarsButtonOA(ActionEvent actionEvent) throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("CustomerViewCarsView.fxml"));
        Node node = loader.load();
        customerPane.getChildren().setAll(node);

        CustomerViewCarsViewController controller = loader.getController();
        controller.setUser(loggedInUser);
    }

    @javafx.fxml.FXML
    public void reservationButtonOA(ActionEvent actionEvent) throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("CustomerReservationView.fxml"));
        Node node = loader.load();
        customerPane.getChildren().setAll(node);

        CustomerReservationViewController controller = loader.getController();
        controller.setUser(loggedInUser);
    }

    @javafx.fxml.FXML
    public void rateReviewButtonOA(ActionEvent actionEvent) throws IOException{

        FXMLLoader loader = new FXMLLoader(getClass().getResource("CustomerFeedbackView.fxml"));
        Node node = loader.load();
        customerPane.getChildren().setAll(node);

        CustomerFeedbackViewController controller = loader.getController();
        controller.setUser(loggedInUser);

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
            customerPane.getChildren().setAll(node);
        }
    }
}