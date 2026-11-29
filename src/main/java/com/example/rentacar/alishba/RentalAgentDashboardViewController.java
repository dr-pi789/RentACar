package com.example.rentacar.alishba;

import com.example.rentacar.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;
import java.util.Optional;

public class RentalAgentDashboardViewController
{
    private User loggedInUser;


    @javafx.fxml.FXML
    private Label rentalIdLabel;
    @javafx.fxml.FXML
    private Label rentalNameLabel;
    @javafx.fxml.FXML
    private AnchorPane rentalAgentPane;

    public void setUser(User user) {
        this.loggedInUser = user;

        rentalIdLabel.setText(String.valueOf(loggedInUser.getId()));
        rentalNameLabel.setText(loggedInUser.getName());
    }

    @javafx.fxml.FXML
    public void initialize() {

    }

    @javafx.fxml.FXML
    public void manageReservationsButtonOA(ActionEvent actionEvent) throws IOException{

        FXMLLoader loader = new FXMLLoader(getClass().getResource("RentalAgentManageReservationsView.fxml"));
        Node node = loader.load();
        rentalAgentPane.getChildren().setAll(node);

        RentalAgentManageReservationsViewController controller = loader.getController();
        controller.setUser(loggedInUser);

    }

    @javafx.fxml.FXML
    public void manageCarsButtonOA(ActionEvent actionEvent) throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("RentalAgentManageCarsView.fxml"));
        Node node = loader.load();
        rentalAgentPane.getChildren().setAll(node);

        RentalAgentManageCarsViewController controller = loader.getController();
        controller.setUser(loggedInUser);

    }

    @javafx.fxml.FXML
    public void signOutButtonOA(ActionEvent actionEvent) throws IOException{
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
            rentalAgentPane.getChildren().setAll(node);
        }
    }
}