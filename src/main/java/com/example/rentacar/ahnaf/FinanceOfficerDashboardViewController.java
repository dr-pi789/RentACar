package com.example.rentacar.ahnaf;

import com.example.rentacar.User;
import com.example.rentacar.alishba.CustomerViewCarsViewController;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;

import javax.imageio.IIOException;
import java.io.IOException;
import java.util.Optional;

public class FinanceOfficerDashboardViewController
{
    @javafx.fxml.FXML
    private Label financeIdLabel;
    @javafx.fxml.FXML
    private Label financeNameLabel;

    private User loggedInUser;
    public void setUser(User user) {
        this.loggedInUser = user;

        financeIdLabel.setText(String.valueOf(loggedInUser.getId()));
        financeNameLabel.setText(loggedInUser.getName());
    }

    @javafx.fxml.FXML
    private AnchorPane financeOfficerPane;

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
            financeOfficerPane.getChildren().setAll(node);
        }
    }

    @javafx.fxml.FXML
    public void refundRequestsButtonOA(ActionEvent actionEvent) throws IOException{

        FXMLLoader loader = new FXMLLoader(getClass().getResource("FinanceOfficerRefundRequestsView.fxml"));
        Node node = loader.load();
        financeOfficerPane.getChildren().setAll(node);

        FinanceOfficerRefundRequestsViewController controller = loader.getController();
        controller.setUser(loggedInUser);

    }

    @javafx.fxml.FXML
    public void paymentRecordsButtonOA(ActionEvent actionEvent) throws IOException{

        FXMLLoader loader = new FXMLLoader(getClass().getResource("FinanceOfficerPaymentRecordsView.fxml"));
        Node node = loader.load();
        financeOfficerPane.getChildren().setAll(node);

        FinanceOfficerPaymentRecordsViewController controller = loader.getController();
        controller.setUser(loggedInUser);

    }
}