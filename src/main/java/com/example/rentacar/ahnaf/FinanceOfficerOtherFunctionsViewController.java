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

public class FinanceOfficerOtherFunctionsViewController
{
    private User loggedInUser;
    public void setUser(User user) {
        this.loggedInUser = user;
    }

    @javafx.fxml.FXML
    private TableColumn<Payment, String> carTC;
    @javafx.fxml.FXML
    private AnchorPane financeOfficerOtherFunctionsPane;
    @javafx.fxml.FXML
    private Label outputLabel;
    @javafx.fxml.FXML
    private TableColumn<Payment, String> paymentAmountTC;
    @javafx.fxml.FXML
    private TableColumn<Payment, String> customerTC;
    @javafx.fxml.FXML
    private Label errorLabel;
    @javafx.fxml.FXML
    private TableView<Payment> viewPaymentsTV;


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

        paymentAmountTC.setCellValueFactory(data ->
                new SimpleStringProperty(
                        String.valueOf(data.getValue().getPaymentAmount())
                ));

    }

    @javafx.fxml.FXML
    public void calculateTotalRevenueButtonOA(ActionEvent actionEvent) {

        float totalRevenue = 0;

        try {
            FileInputStream fis = new FileInputStream("Payment.bin");
            ObjectInputStream ois = new ObjectInputStream(fis);

            while (true) {
                try {
                    Payment p = (Payment) ois.readObject();
                    totalRevenue += p.getPaymentAmount();

                } catch (EOFException eof) {
                    break;
                }
            }

            ois.close();

            outputLabel.setText("Result: $" + totalRevenue);

        } catch (Exception e) {
            e.printStackTrace();
            outputLabel.setText("Unable to calculate revenue");
        }
    }

    @javafx.fxml.FXML
    public void viewPaymentsButtonOA(ActionEvent actionEvent) {
        viewPaymentsTV.getItems().clear();

        try {
            FileInputStream fis = new FileInputStream("Payment.bin");
            ObjectInputStream ois = new ObjectInputStream(fis);

            while (true) {
                try {
                    Payment p = (Payment) ois.readObject();
                    viewPaymentsTV.getItems().add(p);

                } catch (EOFException eof) {
                    break;
                }
            }

            ois.close();

            if (viewPaymentsTV.getItems().isEmpty()) {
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

        FXMLLoader loader = new FXMLLoader(getClass().getResource("FinanceOfficerPaymentRecordsView.fxml"));
        Node node = loader.load();
        financeOfficerOtherFunctionsPane.getChildren().setAll(node);

        FinanceOfficerPaymentRecordsViewController controller = loader.getController();
        controller.setUser(loggedInUser);

    }

    @javafx.fxml.FXML
    public void calculateAveragePaymentButtonOA(ActionEvent actionEvent) {

        float totalPayment = 0;
        int paymentCount = 0;

        try {
            FileInputStream fis = new FileInputStream("Payment.bin");
            ObjectInputStream ois = new ObjectInputStream(fis);

            while (true) {
                try {
                    Payment p = (Payment) ois.readObject();

                    totalPayment += p.getPaymentAmount();
                    paymentCount++;

                } catch (EOFException eof) {
                    break;
                }
            }

            ois.close();

            if (paymentCount == 0) {
                outputLabel.setText("Result: No Payment Records");
            } else {
                float averagePayment = totalPayment / paymentCount;
                outputLabel.setText("Result: $" + averagePayment);
            }

        } catch (Exception e) {
            e.printStackTrace();
            outputLabel.setText("Unable to calculate average payment");
        }
    }
}