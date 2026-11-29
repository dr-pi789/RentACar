package com.example.rentacar;

import com.example.rentacar.ahnaf.FeedbackOfficerDashboardViewController;
import com.example.rentacar.ahnaf.FinanceOfficerDashboardViewController;
import com.example.rentacar.alishba.Customer;
import com.example.rentacar.alishba.CustomerDashboardViewController;
import com.example.rentacar.alishba.RentalAgentDashboardViewController;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;

import java.io.EOFException;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;

public class LoginViewController
{
    @javafx.fxml.FXML
    private AnchorPane loginPane;
    @javafx.fxml.FXML
    private PasswordField passwordPF;
    @javafx.fxml.FXML
    private Label loginLabel;
    @javafx.fxml.FXML
    private TextField idTF;
    @javafx.fxml.FXML
    private Label rentalIdLabel;

    @javafx.fxml.FXML
    private Label rentalNameLabel;

    private User loggedInUser;

    @javafx.fxml.FXML
    public void initialize() {
    }

    private User getUser(String fileName, int id, String password) {
        try {
            ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileName));

            while (true) {
                try {
                    User user = (User) ois.readObject();

                    if (user.getId() == id && user.getPassword().equals(password)) {
                        ois.close();
                        return user;
                    }

                } catch (EOFException e) {
                    ois.close();
                    return null;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private boolean verifyLogin(String fileName, int id, String password) {
        return getUser(fileName, id, password) != null;
    }


    @javafx.fxml.FXML
    public void loadAccountButtonOA(ActionEvent actionEvent) {

        if (idTF.getText().isBlank() || passwordPF.getText().isBlank()) {
            loginLabel.setText("Please fill in all fields");
            return;
        }

        loginLabel.setText("");

        int id = Integer.parseInt(idTF.getText());
        String password = passwordPF.getText();

        User loggedInUser;

        if ((loggedInUser = getUser("Customer.bin", id, password)) != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(
                        "/com/example/rentacar/alishba/CustomerDashboardView.fxml"));

                Node node = loader.load();

                CustomerDashboardViewController controller = loader.getController();
                controller.setUser(loggedInUser);

                loginPane.getChildren().setAll(node);
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }

        else if ((loggedInUser = getUser("RentalAgent.bin", id, password)) != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(
                        "/com/example/rentacar/alishba/RentalAgentDashboardView.fxml"));

                Node node = loader.load();

                RentalAgentDashboardViewController controller = loader.getController();
                controller.setUser(loggedInUser);

                loginPane.getChildren().setAll(node);
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }

        else if ((loggedInUser = getUser("FinanceOfficer.bin", id, password)) != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(
                        "/com/example/rentacar/ahnaf/FinanceOfficerDashboardView.fxml"));

                Node node = loader.load();

                FinanceOfficerDashboardViewController controller = loader.getController();
                controller.setUser(loggedInUser);

                loginPane.getChildren().setAll(node);
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }

        else if ((loggedInUser = getUser("FeedbackOfficer.bin", id, password)) != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(
                        "/com/example/rentacar/ahnaf/FeedbackOfficerDashboardView.fxml"));

                Node node = loader.load();

                FeedbackOfficerDashboardViewController controller = loader.getController();
                controller.setUser(loggedInUser);

                loginPane.getChildren().setAll(node);
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }

        else {
            loginLabel.setText("Invalid ID or Password");
        }
    }

    @javafx.fxml.FXML
    public void previousPageButtonOA(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("FirstPageView.fxml"));
            Node node = loader.load();
            loginPane.getChildren().setAll(node);
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }
}