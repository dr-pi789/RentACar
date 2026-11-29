package com.example.rentacar.alishba;

import com.example.rentacar.AppendableObjectOutputStream;
import com.example.rentacar.Car;
import com.example.rentacar.Payment;
import com.example.rentacar.Reservation;
import com.example.rentacar.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.event.ActionEvent;

import java.io.*;
import java.util.ArrayList;
import java.util.Optional;

public class RentalAgentManageReservationsViewController
{
    private User loggedInUser;

    public void setUser(User user) {
        this.loggedInUser = user;
    }

    @javafx.fxml.FXML
    private TableColumn<Reservation, String> carTC;
    @javafx.fxml.FXML
    private AnchorPane rentalAgentManageReservationsPane;
    @javafx.fxml.FXML
    private TableColumn<Reservation, String> bookingStatusTC;
    @javafx.fxml.FXML
    private TableColumn<Reservation, String> bookingIdTC;
    @javafx.fxml.FXML
    private TableColumn<Reservation, String> customerTC;
    @javafx.fxml.FXML
    private TableView<Reservation> reservationTV;
    @javafx.fxml.FXML
    private Label errorLabel;

    @javafx.fxml.FXML
    public void initialize() {

        bookingIdTC.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getBookingId())));

        carTC.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getCar().getModel()
                                + " (ID: " + data.getValue().getCar().getCarId() + ")"
                ));

        customerTC.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getCustomer().getName()
                                + " (ID: " + data.getValue().getCustomer().getId() + ")"
                ));

        bookingStatusTC.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getBookingStatus()));

    }

    @javafx.fxml.FXML
    public void rejectSelectedReservationButtonOA(ActionEvent actionEvent) {

        Reservation selectedReservation = reservationTV.getSelectionModel().getSelectedItem();

        if (selectedReservation == null) {
            errorLabel.setText("Please select a reservation first");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Reject Reservation");
        dialog.setHeaderText(null);
        dialog.setContentText("Are you sure you want to reject this reservation?");

        ButtonType yesButton = new ButtonType("Yes");
        ButtonType noButton = new ButtonType("No");

        dialog.getDialogPane().getButtonTypes().addAll(yesButton, noButton);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == yesButton) {

            ArrayList<Reservation> reservations = new ArrayList<>();

            try {
                FileInputStream fis = new FileInputStream("Reservation.bin");
                ObjectInputStream ois = new ObjectInputStream(fis);

                while (true) {
                    try {
                        Reservation r = (Reservation) ois.readObject();

                        if (r.getBookingId() != selectedReservation.getBookingId()) {
                            reservations.add(r);
                        }

                    } catch (EOFException eof) {
                        break;
                    }
                }

                ois.close();

                FileOutputStream fos = new FileOutputStream("Reservation.bin");
                ObjectOutputStream oos = new ObjectOutputStream(fos);

                for (Reservation r : reservations) {
                    oos.writeObject(r);
                }

                oos.close();

                reservationTV.getItems().remove(selectedReservation);
                errorLabel.setText("Reservation rejected successfully");

            } catch (Exception e) {
                e.printStackTrace();
                errorLabel.setText(e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
    }

    @javafx.fxml.FXML
    public void previousPageButtonOA(ActionEvent actionEvent) throws IOException{

        FXMLLoader loader = new FXMLLoader(getClass().getResource("RentalAgentDashboardView.fxml"));
        Node node = loader.load();
        rentalAgentManageReservationsPane.getChildren().setAll(node);

        RentalAgentDashboardViewController controller = loader.getController();
        controller.setUser(loggedInUser);

    }

    @javafx.fxml.FXML
    public void confirmSelectedReservationButtonOA(ActionEvent actionEvent) {

        Reservation selectedReservation = reservationTV.getSelectionModel().getSelectedItem();
        if (selectedReservation == null) {
            errorLabel.setText("Please select a reservation first");
            return;
        }
        if (!selectedReservation.getBookingStatus().equals("Pending")) {
            errorLabel.setText("Only pending reservations can be confirmed");
            return;
        }
        ArrayList<Reservation> reservations = new ArrayList<>();
        ArrayList<Customer> customers = new ArrayList<>();
        try {
            ObjectInputStream ois = new ObjectInputStream(new FileInputStream("Reservation.bin"));
            Reservation targetReservation = null;
            while (true) {
                try {
                    Reservation r = (Reservation) ois.readObject();
                    if (r.getBookingId() == selectedReservation.getBookingId()) {
                        targetReservation = r;
                    }
                    reservations.add(r);

                } catch (EOFException eof) {
                    break;
                }
            }
            ois.close();

            if (targetReservation == null) {
                errorLabel.setText("Reservation not found");
                return;
            }
            Customer reservationCustomer = targetReservation.getCustomer();
            Car reservationCar = targetReservation.getCar();
            float rentalPrice = reservationCar.getRentalPrice();
            ois = new ObjectInputStream(new FileInputStream("Customer.bin"));
            Customer updatedCustomer = null;
            while (true) {
                try {
                    Customer c = (Customer) ois.readObject();
                    if (c.getId() == reservationCustomer.getId()) {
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
            if (updatedCustomer.getBalance() < rentalPrice) {
                errorLabel.setText("Customer has insufficient balance");
                return;
            }
            updatedCustomer.setBalance(updatedCustomer.getBalance() - rentalPrice);
            targetReservation.setBookingStatus("Confirmed");
            ArrayList<Car> cars = new ArrayList<>();
            ois = new ObjectInputStream(new FileInputStream("Car.bin"));
            boolean carFound = false;
            while (true) {
                try {
                    Car c = (Car) ois.readObject();
                    if (c.getCarId() == reservationCar.getCarId()) {
                        c.setRentalStatus("Rented");
                        carFound = true;
                    }
                    cars.add(c);
                } catch (EOFException eof) {
                    break;
                }
            }
            ois.close();

            if (!carFound) {
                errorLabel.setText("Car not found");
                return;
            }
            ObjectOutputStream oos = new ObjectOutputStream(
                    new FileOutputStream("Customer.bin"));
            for (Customer c : customers) {
                oos.writeObject(c);
            }
            oos.close();

            oos = new ObjectOutputStream(new FileOutputStream("Reservation.bin"));
            for (Reservation r : reservations) {
                oos.writeObject(r);
            }
            oos.close();

            oos = new ObjectOutputStream(new FileOutputStream("Car.bin"));

            for (Car c : cars) {
                oos.writeObject(c);
            }
            oos.close();

            Payment payment = new Payment(updatedCustomer, reservationCar, rentalPrice);
            File paymentFile = new File("Payment.bin");
            if (paymentFile.exists() && paymentFile.length() > 0) {
                oos = new AppendableObjectOutputStream(
                        new FileOutputStream(paymentFile, true));
            } else {
                oos = new ObjectOutputStream(new FileOutputStream(paymentFile));
            }
            oos.writeObject(payment);
            oos.close();

            reservationTV.refresh();
            errorLabel.setText("Reservation confirmed and payment recorded successfully");
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    @javafx.fxml.FXML
    public void viewReservationsButtonOA(ActionEvent actionEvent) {

        reservationTV.getItems().clear();

        try {
            FileInputStream fis = new FileInputStream("Reservation.bin");
            ObjectInputStream ois = new ObjectInputStream(fis);

            while (true) {
                try {
                    Reservation r = (Reservation) ois.readObject();
                    reservationTV.getItems().add(r);

                } catch (EOFException eof) {
                    break;
                }
            }

            ois.close();

            if (reservationTV.getItems().isEmpty()) {
                errorLabel.setText("No Reservations Found");
            } else {
                errorLabel.setText("");
            }

        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    @javafx.fxml.FXML
    public void viewSelectedReservationInformationButtonOA(ActionEvent actionEvent) {

        Reservation r = reservationTV.getSelectionModel().getSelectedItem();

        if (r == null) {
            errorLabel.setText("Please select a reservation first");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Reservation Information");
        dialog.setHeaderText("Booking ID: " + r.getBookingId());

        String information =
                "Customer Name: " + r.getCustomer().getName() +
                        "\nCustomer ID: " + r.getCustomer().getId() +
                        "\n\nCar Model: " + r.getCar().getModel() +
                        "\nCar ID: " + r.getCar().getCarId() +
                        "\nRental Price: " + r.getCar().getRentalPrice() +
                        "\n\nBooking Status: " + r.getBookingStatus();

        dialog.setContentText(information);

        dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);

        dialog.showAndWait();
    }
}