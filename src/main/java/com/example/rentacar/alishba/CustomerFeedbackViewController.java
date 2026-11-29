package com.example.rentacar.alishba;

import com.example.rentacar.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;

import java.io.*;
import java.util.Optional;

public class CustomerFeedbackViewController
{
    private User loggedInUser;

    public void setUser(User user) {
        this.loggedInUser = user;
    }

    @javafx.fxml.FXML
    private TableColumn<Reservation, String> carModelTC;
    @javafx.fxml.FXML
    private TableView<Reservation> showConfirmedReservationsTV;
    @javafx.fxml.FXML
    private TableColumn<Reservation, String> bookingStatusTC;
    @javafx.fxml.FXML
    private TableColumn<Reservation, String> bookingIdTC;
    @javafx.fxml.FXML
    private AnchorPane customerFeedbackPane;
    @javafx.fxml.FXML
    private Label errorLabel;

    @javafx.fxml.FXML
    public void initialize() {

        bookingIdTC.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getBookingId())));

        carModelTC.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getCar().getModel()));

        bookingStatusTC.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getBookingStatus()));
    }

    @javafx.fxml.FXML
    public void previousPageButtonOA(ActionEvent actionEvent) throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("CustomerDashboardView.fxml"));
        Node node = loader.load();
        customerFeedbackPane.getChildren().setAll(node);

        CustomerDashboardViewController controller = loader.getController();
        controller.setUser(loggedInUser);

    }

    @javafx.fxml.FXML
    public void viewReservationsButtonOA(ActionEvent actionEvent) {

        showConfirmedReservationsTV.getItems().clear();
        try {
            ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream("Reservation.bin"));
            while (true) {
                try {
                    Reservation r = (Reservation) ois.readObject();
                    if (r.getCustomer().getId() == loggedInUser.getId()
                            && r.getBookingStatus().equals("Confirmed")) {
                        showConfirmedReservationsTV.getItems().add(r);
                    }
                } catch (EOFException eof) {
                    break;
                }
            }
            ois.close();
            errorLabel.setText("Confirmed reservations loaded successfully");
        } catch (FileNotFoundException e) {
            errorLabel.setText("No reservations found");
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }


    @javafx.fxml.FXML
    public void giveFeedbackSelectedCarButtonOA(ActionEvent actionEvent) {
        Reservation selectedReservation =
                showConfirmedReservationsTV.getSelectionModel().getSelectedItem();
        if (selectedReservation == null) {
            errorLabel.setText("Please select a reservation first");
            return;
        }
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Give Feedback");
        dialog.setHeaderText("Submit your feedback for the selected car");

        ButtonType submitButton = new ButtonType("Submit", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(submitButton, cancelButton);

        ComboBox<String> ratingCB = new ComboBox<>();
        ratingCB.getItems().addAll(
                "1", "2", "3", "4", "5",
                "6", "7", "8", "9", "10"
        );
        ratingCB.setPromptText("Select rating");

        ComboBox<String> reviewCB = new ComboBox<>();
        reviewCB.getItems().addAll(
                "Very good", "Good", "Neutral", "Bad", "Very bad"
        );
        reviewCB.setPromptText("Select review");

        Label customerIdLabel = new Label(String.valueOf(loggedInUser.getId()));
        Label carInfoLabel = new Label(
                selectedReservation.getCar().getModel()
                        + " (ID: " + selectedReservation.getCar().getCarId() + ")"
        );

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Customer ID:"), 0, 0);
        grid.add(customerIdLabel, 1, 0);
        grid.add(new Label("Car:"), 0, 1);
        grid.add(carInfoLabel, 1, 1);
        grid.add(new Label("Rating:"), 0, 2);
        grid.add(ratingCB, 1, 2);
        grid.add(new Label("Review:"), 0, 3);
        grid.add(reviewCB, 1, 3);
        grid.add(new Label("Password:"), 0, 4);
        grid.add(passwordField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isEmpty() || result.get() != submitButton) {
            return;
        }
        if (ratingCB.getValue() == null
                || reviewCB.getValue() == null
                || passwordField.getText().isEmpty()) {

            errorLabel.setText("Please complete all fields");
            return;
        }
        try {
            ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream("Customer.bin"));
            Customer authenticatedCustomer = null;
            while (true) {
                try {
                    Customer c = (Customer) ois.readObject();
                    if (c.getId() == loggedInUser.getId()
                            && c.getPassword().equals(passwordField.getText())) {
                        authenticatedCustomer = c;
                        break;
                    }
                } catch (EOFException eof) {
                    break;
                }
            }
            ois.close();
            if (authenticatedCustomer == null) {
                errorLabel.setText("Incorrect password");
                return;
            }
            Feedback feedback = new Feedback(
                    selectedReservation.getCar(),
                    authenticatedCustomer,
                    ratingCB.getValue(),
                    reviewCB.getValue()
            );
            Payment matchingPayment = null;

            if (Integer.parseInt(ratingCB.getValue()) < 5) {

                File paymentFile = new File("Payment.bin");

                if (!paymentFile.exists() || paymentFile.length() == 0) {
                    errorLabel.setText("No matching payment found");
                    return;
                }
                ObjectInputStream paymentOis =
                        new ObjectInputStream(new FileInputStream(paymentFile));
                while (true) {
                    try {
                        Payment p = (Payment) paymentOis.readObject();
                        if (p.getCustomer().getId() == authenticatedCustomer.getId()
                                && p.getCar().getCarId()
                                == selectedReservation.getCar().getCarId()) {
                            matchingPayment = p;
                            break;
                        }
                    } catch (EOFException eof) {
                        break;
                    }
                }
                paymentOis.close();
                if (matchingPayment == null) {
                    errorLabel.setText("No matching payment found");
                    return;
                }
            }
            File feedbackFile = new File("Feedback.bin");
            ObjectOutputStream feedbackOos;
            if (feedbackFile.exists() && feedbackFile.length() > 0) {
                feedbackOos = new AppendableObjectOutputStream(
                        new FileOutputStream(feedbackFile, true));
            } else {
                feedbackOos = new ObjectOutputStream(
                        new FileOutputStream(feedbackFile));
            }
            feedbackOos.writeObject(feedback);
            feedbackOos.close();
            if (matchingPayment != null) {
                Refund refund = new Refund(
                        authenticatedCustomer,
                        selectedReservation.getCar(),
                        matchingPayment,
                        feedback,
                        "Pending"
                );
                File refundFile = new File("Refund.bin");
                ObjectOutputStream refundOos;

                if (refundFile.exists() && refundFile.length() > 0) {
                    refundOos = new AppendableObjectOutputStream(
                            new FileOutputStream(refundFile, true));
                } else {
                    refundOos = new ObjectOutputStream(
                            new FileOutputStream(refundFile));
                }
                refundOos.writeObject(refund);
                refundOos.close();

                errorLabel.setText("Feedback submitted and refund request created");
            } else {
                errorLabel.setText("Feedback submitted successfully");
            }
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText(
                    e.getClass().getSimpleName() + ": " + e.getMessage()
            );
        }
    }

}