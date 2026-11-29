package com.example.rentacar.ahnaf;

import com.example.rentacar.Payment;
import com.example.rentacar.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;

import java.io.EOFException;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;

public class FinanceOfficerPaymentRecordsViewController
{
    private User loggedInUser;

    public void setUser(User user) {
        this.loggedInUser = user;
    }

    @javafx.fxml.FXML
    private TableColumn<Payment, String> carTC;
    @javafx.fxml.FXML
    private TableView<Payment> viewPaymentTV;
    @javafx.fxml.FXML
    private TableColumn<Payment, String> paymentAmountTC;
    @javafx.fxml.FXML
    private TableColumn<Payment, String> customerTC;
    @javafx.fxml.FXML
    private ComboBox<String> paymentModelFilteringCB;
    @javafx.fxml.FXML
    private Label errorLabel;
    @javafx.fxml.FXML
    private AnchorPane financeOfficerPaymentPane;

    @javafx.fxml.FXML
    public void initialize() {

        paymentModelFilteringCB.getItems().addAll("Hyundai", "Nissan", "Honda", "Toyota", "Volkswagen", "Ford", "Audi", "BMW");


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

        paymentAmountTC.setCellValueFactory(data ->
                new SimpleStringProperty(
                        String.valueOf(data.getValue().getPaymentAmount())
                ));
    }

    @javafx.fxml.FXML
    public void viewPaymentsButtonOA(ActionEvent actionEvent) {

        viewPaymentTV.getItems().clear();

        try {
            FileInputStream fis = new FileInputStream("Payment.bin");
            ObjectInputStream ois = new ObjectInputStream(fis);

            while (true) {
                try {
                    Payment p = (Payment) ois.readObject();
                    viewPaymentTV.getItems().add(p);

                } catch (EOFException eof) {
                    break;
                }
            }

            ois.close();

            if (viewPaymentTV.getItems().isEmpty()) {
                errorLabel.setText("No Payment Records Found");
            } else {
                errorLabel.setText("");
            }

        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    @javafx.fxml.FXML
    public void previousPageButtonOA(ActionEvent actionEvent) throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("FinanceOfficerDashboardView.fxml"));
        Node node = loader.load();
        financeOfficerPaymentPane.getChildren().setAll(node);

        FinanceOfficerDashboardViewController controller = loader.getController();
        controller.setUser(loggedInUser);

    }

    @javafx.fxml.FXML
    public void otherFunctionsButtonOA(ActionEvent actionEvent) throws IOException{

        FXMLLoader loader = new FXMLLoader(getClass().getResource("FinanceOfficerOtherFunctionsView.fxml"));
        Node node = loader.load();
        financeOfficerPaymentPane.getChildren().setAll(node);

        FinanceOfficerOtherFunctionsViewController controller = loader.getController();
        controller.setUser(loggedInUser);

    }

    @javafx.fxml.FXML
    public void filterButtonOA(ActionEvent actionEvent) {

        String selectedModel = paymentModelFilteringCB.getValue();

        if (selectedModel == null) {
            errorLabel.setText("Please select a car model");
            return;
        }

        viewPaymentTV.getItems().clear();

        try {
            FileInputStream fis = new FileInputStream("Payment.bin");
            ObjectInputStream ois = new ObjectInputStream(fis);

            while (true) {
                try {
                    Payment p = (Payment) ois.readObject();

                    if (p.getCar().getModel().equalsIgnoreCase(selectedModel)) {
                        viewPaymentTV.getItems().add(p);
                    }

                } catch (EOFException eof) {
                    break;
                }
            }

            ois.close();

            if (viewPaymentTV.getItems().isEmpty()) {
                errorLabel.setText("No Payment Records Found for " + selectedModel);
            } else {
                errorLabel.setText("");
            }

        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}