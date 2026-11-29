package com.example.rentacar.ahnaf;

import com.example.rentacar.Refund;
import com.example.rentacar.User;
import com.example.rentacar.alishba.Customer;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;

import java.io.*;
import java.util.ArrayList;
import java.util.Optional;

public class FinanceOfficerRefundRequestsViewController
{
    private User loggedInUser;
    public void setUser(User user) {
        this.loggedInUser = user;
    }
    @javafx.fxml.FXML
    private AnchorPane financeOfficerRefundPane;
    @javafx.fxml.FXML
    private TableColumn<Refund, String> refundAmountTC;
    @javafx.fxml.FXML
    private TableColumn<Refund, String> carTC;
    @javafx.fxml.FXML
    private TableView<Refund> refundTV;
    @javafx.fxml.FXML
    private TableColumn<Refund, String> refundStatusTC;
    @javafx.fxml.FXML
    private ComboBox<String> refundCarModelFilteringCB;
    @javafx.fxml.FXML
    private TableColumn<Refund, String> customerTC;
    @javafx.fxml.FXML
    private Label errorLabel;

    @javafx.fxml.FXML
    public void initialize() {

        refundCarModelFilteringCB.getItems().addAll("Hyundai", "Nissan", "Honda", "Toyota", "Volkswagen", "Ford", "Audi", "BMW");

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
        refundAmountTC.setCellValueFactory(data ->
                new SimpleStringProperty(
                        String.valueOf(calculateRefundAmount(data.getValue()))
                ));
        refundStatusTC.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getRefundStatus()));
    }

    private float calculateRefundAmount(Refund refund) {

        int rating = Integer.parseInt(refund.getFeedback().getRating());
        float percentage = 0;
        if (rating == 4) {
            percentage = 20;
        } else if (rating == 3) {
            percentage = 40;
        } else if (rating == 2) {
            percentage = 60;
        } else if (rating == 1) {
            percentage = 80;
        }
        return refund.getPayment().getPaymentAmount() * percentage / 100;
    }

    private ArrayList<Refund> readAllRefunds() throws Exception {

        ArrayList<Refund> refunds = new ArrayList<>();
        ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream("Refund.bin"));
        while (true) {
            try {
                Refund r = (Refund) ois.readObject();
                refunds.add(r);
            } catch (EOFException eof) {
                break;
            }
        }
        ois.close();
        return refunds;
    }

    @javafx.fxml.FXML
    public void previousPageButtonOA(ActionEvent actionEvent) throws IOException{

        FXMLLoader loader = new FXMLLoader(getClass().getResource("FinanceOfficerDashboardView.fxml"));
        Node node = loader.load();
        financeOfficerRefundPane.getChildren().setAll(node);

        FinanceOfficerDashboardViewController controller = loader.getController();
        controller.setUser(loggedInUser);
    }

    @javafx.fxml.FXML
    public void viewRefundRequestsButtonOA(ActionEvent actionEvent) {

        refundTV.getItems().clear();
        try {
            ArrayList<Refund> refunds = readAllRefunds();
            refundTV.getItems().addAll(refunds);
            errorLabel.setText("All refund requests loaded successfully");
        } catch (FileNotFoundException e) {
            errorLabel.setText("No refund requests found");
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    @javafx.fxml.FXML
    public void viewSelectedRefundRequestInformationButtonOA(ActionEvent actionEvent) {

        Refund selectedRefund = refundTV.getSelectionModel().getSelectedItem();
        if (selectedRefund == null) {
            errorLabel.setText("Please select a refund request first");
            return;
        }
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Refund Request Information");
        dialog.setHeaderText("Selected Refund Request Details");
        ButtonType closeButton = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().add(closeButton);

        String customerInfo =
                selectedRefund.getCustomer().getName()
                        + " (ID: " + selectedRefund.getCustomer().getId() + ")";
        String carInfo =
                selectedRefund.getCar().getModel()
                        + " (ID: " + selectedRefund.getCar().getCarId() + ")";
        String paymentInfo =
                String.valueOf(selectedRefund.getPayment().getPaymentAmount());
        String ratingInfo = selectedRefund.getFeedback().getRating();
        String reviewInfo = selectedRefund.getFeedback().getReview();
        String refundInfo = String.valueOf(calculateRefundAmount(selectedRefund));

        GridPane grid = new GridPane();

        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Customer:"), 0, 0);
        grid.add(new Label(customerInfo), 1, 0);

        grid.add(new Label("Car:"), 0, 1);
        grid.add(new Label(carInfo), 1, 1);

        grid.add(new Label("Payment Amount:"), 0, 2);
        grid.add(new Label(paymentInfo), 1, 2);

        grid.add(new Label("Rating:"), 0, 3);
        grid.add(new Label(ratingInfo + "/10"), 1, 3);

        grid.add(new Label("Review:"), 0, 4);
        grid.add(new Label(reviewInfo), 1, 4);

        grid.add(new Label("Refund Amount:"), 0, 5);
        grid.add(new Label(refundInfo), 1, 5);

        grid.add(new Label("Refund Status:"), 0, 6);
        grid.add(new Label(selectedRefund.getRefundStatus()), 1, 6);

        dialog.getDialogPane().setContent(grid);
        dialog.showAndWait();
    }

    @javafx.fxml.FXML
    public void filterRefundModelButtonOA(ActionEvent actionEvent) {

        String selectedModel = refundCarModelFilteringCB.getValue();
        if (selectedModel == null) {
            errorLabel.setText("Please select a car model first");
            return;
        }
        refundTV.getItems().clear();
        try {
            ArrayList<Refund> refunds = readAllRefunds();
            for (Refund r : refunds) {

                if (r.getCar().getModel().equalsIgnoreCase(selectedModel)) {
                    refundTV.getItems().add(r);
                }
            }
            errorLabel.setText("Refund requests filtered successfully");
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    @javafx.fxml.FXML
    public void approveRefundRequestButtonOA(ActionEvent actionEvent) {

        Refund selectedRefund = refundTV.getSelectionModel().getSelectedItem();
        if (selectedRefund == null) {
            errorLabel.setText("Please select a refund request first");
            return;
        }
        if (!selectedRefund.getRefundStatus().equals("Pending")) {
            errorLabel.setText("This refund request has already been processed");
            return;
        }

        float refundAmount = calculateRefundAmount(selectedRefund);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Approve Refund Request");
        dialog.setHeaderText("Are you sure you want to approve this refund?");
        ButtonType yesButton = new ButtonType("Yes", ButtonBar.ButtonData.YES);
        ButtonType noButton = new ButtonType("No", ButtonBar.ButtonData.NO);
        dialog.getDialogPane().getButtonTypes().addAll(yesButton, noButton);
        GridPane grid = new GridPane();

        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Customer:"), 0, 0);
        grid.add(new Label(selectedRefund.getCustomer().getName()
                + " (ID: " + selectedRefund.getCustomer().getId() + ")"), 1, 0);

        grid.add(new Label("Car:"), 0, 1);
        grid.add(new Label(selectedRefund.getCar().getModel()
                + " (ID: " + selectedRefund.getCar().getCarId() + ")"), 1, 1);

        grid.add(new Label("Payment Amount:"), 0, 2);
        grid.add(new Label(String.valueOf(selectedRefund.getPayment().getPaymentAmount())), 1, 2);

        grid.add(new Label("Rating:"), 0, 3);
        grid.add(new Label(selectedRefund.getFeedback().getRating() + "/10"), 1, 3);

        grid.add(new Label("Review:"), 0, 4);
        grid.add(new Label(selectedRefund.getFeedback().getReview()), 1, 4);

        grid.add(new Label("Refund Amount:"), 0, 5);
        grid.add(new Label(String.valueOf(refundAmount)), 1, 5);

        dialog.getDialogPane().setContent(grid);
        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() != yesButton) {
            return;
        }
        try {
            ArrayList<Refund> refunds = readAllRefunds();
            Refund targetRefund = null;
            for (Refund r : refunds) {
                if (r.getPayment().getCar().getCarId()
                        == selectedRefund.getPayment().getCar().getCarId()
                        && r.getCustomer().getId() == selectedRefund.getCustomer().getId()
                        && r.getFeedback().getRating().equals(selectedRefund.getFeedback().getRating())
                        && r.getRefundStatus().equals("Pending")) {
                    targetRefund = r;
                    break;
                }
            }
            if (targetRefund == null) {
                errorLabel.setText("Refund request not found");
                return;
            }
            ArrayList<Customer> customers = new ArrayList<>();
            ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream("Customer.bin"));
            Customer updatedCustomer = null;
            while (true) {
                try {
                    Customer c = (Customer) ois.readObject();
                    if (c.getId() == targetRefund.getCustomer().getId()) {
                        updatedCustomer = c;
                    }
                    customers.add(c);
                } catch (EOFException eof) {
                    break;
                }
            }
            ois.close();
            if (updatedCustomer == null) {
                errorLabel.setText("Customer not found");
                return;
            }
            updatedCustomer.setBalance(updatedCustomer.getBalance() + refundAmount);
            targetRefund.getCustomer().setBalance(
                    targetRefund.getCustomer().getBalance() + refundAmount
            );
            targetRefund.setRefundStatus("Approved");
            ObjectOutputStream oos = new ObjectOutputStream(
                    new FileOutputStream("Customer.bin"));
            for (Customer c : customers) {
                oos.writeObject(c);
            }
            oos.close();
            oos = new ObjectOutputStream(
                    new FileOutputStream("Refund.bin"));
            for (Refund r : refunds) {
                oos.writeObject(r);
            }
            oos.close();
            refundTV.refresh();
            errorLabel.setText("Refund approved and customer balance updated successfully");
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    @javafx.fxml.FXML
    public void rejectRefundRequestButtonOA(ActionEvent actionEvent) {

        Refund selectedRefund = refundTV.getSelectionModel().getSelectedItem();
        if (selectedRefund == null) {
            errorLabel.setText("Please select a refund request first");
            return;
        }
        if (!selectedRefund.getRefundStatus().equals("Pending")) {
            errorLabel.setText("This refund request has already been processed");
            return;
        }
        float refundAmount = calculateRefundAmount(selectedRefund);
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Reject Refund Request");
        dialog.setHeaderText("Are you sure you want to reject this refund?");
        ButtonType yesButton = new ButtonType("Yes", ButtonBar.ButtonData.YES);
        ButtonType noButton = new ButtonType("No", ButtonBar.ButtonData.NO);
        dialog.getDialogPane().getButtonTypes().addAll(yesButton, noButton);
        GridPane grid = new GridPane();

        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Customer:"), 0, 0);
        grid.add(new Label(selectedRefund.getCustomer().getName()
                + " (ID: " + selectedRefund.getCustomer().getId() + ")"), 1, 0);

        grid.add(new Label("Car:"), 0, 1);
        grid.add(new Label(selectedRefund.getCar().getModel()
                + " (ID: " + selectedRefund.getCar().getCarId() + ")"), 1, 1);

        grid.add(new Label("Payment Amount:"), 0, 2);
        grid.add(new Label(String.valueOf(selectedRefund.getPayment().getPaymentAmount())), 1, 2);

        grid.add(new Label("Rating:"), 0, 3);
        grid.add(new Label(selectedRefund.getFeedback().getRating() + "/10"), 1, 3);

        grid.add(new Label("Review:"), 0, 4);
        grid.add(new Label(selectedRefund.getFeedback().getReview()), 1, 4);

        grid.add(new Label("Refund Amount:"), 0, 5);
        grid.add(new Label(String.valueOf(refundAmount)), 1, 5);

        dialog.getDialogPane().setContent(grid);
        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() != yesButton) {
            return;
        }
        try {
            ArrayList<Refund> refunds = readAllRefunds();
            Refund targetRefund = null;
            for (Refund r : refunds) {
                if (r.getPayment().getCar().getCarId()
                        == selectedRefund.getPayment().getCar().getCarId()
                        && r.getCustomer().getId() == selectedRefund.getCustomer().getId()
                        && r.getFeedback().getRating().equals(selectedRefund.getFeedback().getRating())
                        && r.getRefundStatus().equals("Pending")) {
                    targetRefund = r;
                    break;
                }
            }
            if (targetRefund == null) {
                errorLabel.setText("Refund request not found");
                return;
            }
            targetRefund.setRefundStatus("Rejected");
            ObjectOutputStream oos = new ObjectOutputStream(
                    new FileOutputStream("Refund.bin"));
            for (Refund r : refunds) {
                oos.writeObject(r);
            }
            oos.close();
            refundTV.refresh();
            errorLabel.setText("Refund request rejected successfully");
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}