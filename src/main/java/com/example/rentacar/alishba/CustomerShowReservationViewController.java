package com.example.rentacar.alishba;
import com.example.rentacar.User;
import javafx.scene.layout.AnchorPane;

import com.example.rentacar.Reservation;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;

import java.io.*;
import java.util.ArrayList;
import java.util.Optional;

public class CustomerShowReservationViewController
{
    private User loggedInUser;
    @javafx.fxml.FXML
    private ComboBox<String> reservationModelFilteringCB;

    public void setUser(User user) {
        this.loggedInUser = user;
    }

    @javafx.fxml.FXML
    private AnchorPane customerShowReservationPane;
    @javafx.fxml.FXML
    private TableColumn<Reservation, String> carModelTC;
    @javafx.fxml.FXML
    private TableColumn<Reservation, String> bookingStatusTC;
    @javafx.fxml.FXML
    private TableColumn<Reservation, Integer> bookingIdTC;
    @javafx.fxml.FXML
    private TableView<Reservation> showReservationTV;
    @javafx.fxml.FXML
    private Label errorLabel;

    @javafx.fxml.FXML
    public void initialize() {

        reservationModelFilteringCB.getItems().addAll("Hyundai", "Nissan", "Honda", "Toyota", "Volkswagen", "Ford", "Audi", "BMW");

        bookingIdTC.setCellValueFactory( new PropertyValueFactory<>("bookingId"));
        carModelTC.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCar().getModel()));
        bookingStatusTC.setCellValueFactory( new PropertyValueFactory<>("bookingStatus"));

    }

    @javafx.fxml.FXML
    public void previousPageButtonOA(ActionEvent actionEvent) throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("CustomerReservationView.fxml"));
        Node node = loader.load();
        customerShowReservationPane.getChildren().setAll(node);

        CustomerReservationViewController controller = loader.getController();
        controller.setUser(loggedInUser);

    }

    @javafx.fxml.FXML
    public void viewReservationsButtonOA(ActionEvent actionEvent) {

        showReservationTV.getItems().clear();
        try {
            FileInputStream fis = new FileInputStream("Reservation.bin");
            ObjectInputStream ois = new ObjectInputStream(fis);
            while(true) {
                try {
                    Reservation r = (Reservation) ois.readObject();
                    if(r.getCustomer().getId() == loggedInUser.getId()) {
                        showReservationTV.getItems().add(r);
                    }
                } catch(EOFException eof) {
                    break;
                }
            }
            ois.close();
            if(showReservationTV.getItems().isEmpty()) {
                errorLabel.setText("No Reservations Found");
            }
            else {
                errorLabel.setText("");
            }
        } catch(Exception e) {
            e.printStackTrace();
            errorLabel.setText(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    @javafx.fxml.FXML
    public void cancelSelectedReservationButtonOA(ActionEvent actionEvent) {

        Reservation selectedReservation = showReservationTV.getSelectionModel().getSelectedItem();

        if (selectedReservation == null) {
            errorLabel.setText("Please select a reservation first");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Cancel Reservation");
        dialog.setHeaderText(null);
        dialog.setContentText("Are you sure you want to cancel this reservation?");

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

                showReservationTV.getItems().remove(selectedReservation);
                errorLabel.setText("Reservation cancelled successfully");

            } catch (Exception e) {
                e.printStackTrace();
                errorLabel.setText(e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }

    }

    @javafx.fxml.FXML
    public void filterButtonOA(ActionEvent actionEvent) {

        String selectedModel = reservationModelFilteringCB.getValue();

        if (selectedModel == null) {
            errorLabel.setText("Please select a car model");
            return;
        }

        showReservationTV.getItems().clear();

        try {
            FileInputStream fis = new FileInputStream("Reservation.bin");
            ObjectInputStream ois = new ObjectInputStream(fis);

            while (true) {
                try {
                    Reservation r = (Reservation) ois.readObject();

                    if (r.getCustomer().getId() == loggedInUser.getId()
                            && r.getCar().getModel().equalsIgnoreCase(selectedModel)) {

                        showReservationTV.getItems().add(r);
                    }

                } catch (EOFException eof) {
                    break;
                }
            }

            ois.close();

            if (showReservationTV.getItems().isEmpty()) {
                errorLabel.setText("No Reservations Found for " + selectedModel);
            } else {
                errorLabel.setText("");
            }

        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}