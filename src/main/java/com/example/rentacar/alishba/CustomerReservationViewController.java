package com.example.rentacar.alishba;

import com.example.rentacar.AppendableObjectOutputStream;
import com.example.rentacar.Car;
import com.example.rentacar.Reservation;
import com.example.rentacar.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;

import java.io.*;
import java.util.Optional;

public class CustomerReservationViewController
{
    private User loggedInUser;

    public void setUser(User user) {
        this.loggedInUser = user;
    }

    @javafx.fxml.FXML
    private TableColumn<Car, Integer> carIdTC;
    @javafx.fxml.FXML
    private TableColumn<Car, String> rentalStatusTC;
    @javafx.fxml.FXML
    private AnchorPane customerReservationPane;
    @javafx.fxml.FXML
    private TableColumn<Car, String> modelTC;
    @javafx.fxml.FXML
    private TableView<Car> reserveCarTV;
    @javafx.fxml.FXML
    private TableColumn<Car, Float> rentalPriceTC;
    @javafx.fxml.FXML
    private TableColumn<Car, String> availabilityStatusTC;
    @javafx.fxml.FXML
    private Label errorLabel;

    @javafx.fxml.FXML
    public void initialize() {

        carIdTC.setCellValueFactory(new PropertyValueFactory<>("carId"));
        modelTC.setCellValueFactory(new PropertyValueFactory<>("model"));
        rentalPriceTC.setCellValueFactory(new PropertyValueFactory<>("rentalPrice"));
        rentalStatusTC.setCellValueFactory(new PropertyValueFactory<>("rentalStatus"));
        availabilityStatusTC.setCellValueFactory(new PropertyValueFactory<>("availabilityStatus"));

    }

    @javafx.fxml.FXML
    public void showReservationsButtonOA(ActionEvent actionEvent) throws IOException{

        FXMLLoader loader = new FXMLLoader(getClass().getResource("CustomerShowReservationView.fxml"));
        Node node = loader.load();
        customerReservationPane.getChildren().setAll(node);

        CustomerShowReservationViewController controller = loader.getController();
        controller.setUser(loggedInUser);
    }

    @javafx.fxml.FXML
    public void selectCarForReservationButtonOA(ActionEvent actionEvent) {

        Car selectedCar = reserveCarTV.getSelectionModel().getSelectedItem();
        if(selectedCar == null) {
            errorLabel.setText("Please Select a Car");
            return;
        }
        if(selectedCar.getRentalStatus().equalsIgnoreCase("Rented") ||
                selectedCar.getAvailabilityStatus().equalsIgnoreCase("Inactive")) {

            errorLabel.setText("This Car Is Not Available For Reservation");
            return;
        }
        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Car Reservation");
        dialog.setHeaderText("Enter Reservation Information");

        TextField bookingIdTF = new TextField();
        TextField customerIdTF = new TextField();
        PasswordField passwordPF = new PasswordField();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Booking ID:"), 0, 0);
        grid.add(bookingIdTF, 1, 0);

        grid.add(new Label("Customer ID:"), 0, 1);
        grid.add(customerIdTF, 1, 1);

        grid.add(new Label("Password:"), 0, 2);
        grid.add(passwordPF, 1, 2);

        grid.add(new Label("Selected Car ID:"), 0, 3);
        grid.add(new Label(String.valueOf(selectedCar.getCarId())), 1, 3);

        grid.add(new Label("Car Model:"), 0, 4);
        grid.add(new Label(selectedCar.getModel()), 1, 4);

        grid.add(new Label("Rental Price:"), 0, 5);
        grid.add(new Label(String.valueOf(selectedCar.getRentalPrice())), 1, 5);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if(result.isEmpty() || result.get() != ButtonType.OK) {
            return;
        }
        String bookingIdText = bookingIdTF.getText().trim();
        String customerId = customerIdTF.getText().trim();
        String password = passwordPF.getText();
        if(!bookingIdText.matches("\\d{3}") ||
                customerId.isBlank() || password.isBlank()) {
            errorLabel.setText("Please Enter Valid Information. Booking ID Must Be 1-3 Digits.");
            return;
        }
        int bookingId = Integer.parseInt(bookingIdText);
        try {
            Customer loggedInCustomer = null;
            File customerFile = new File("Customer.bin");
            FileInputStream fis = new FileInputStream(customerFile);
            ObjectInputStream ois = new ObjectInputStream(fis);
            while(true) {
                try {
                    Customer c = (Customer) ois.readObject();
                    if(String.valueOf(c.getId()).equals(customerId) &&
                            c.getPassword().equals(password)) {
                        loggedInCustomer = c;
                        break;
                    }
                } catch(EOFException eof) {
                    break;
                }
            }
            ois.close();
            if(loggedInCustomer == null) {
                errorLabel.setText("Invalid Customer ID or Password");
                return;
            }
            File reservationFile = new File("Reservation.bin");
            if(reservationFile.exists() && reservationFile.length() > 0) {
                fis = new FileInputStream(reservationFile);
                ois = new ObjectInputStream(fis);
                while(true) {
                    try {
                        Reservation r = (Reservation) ois.readObject();
                        if(r.getBookingId() == bookingId) {
                            ois.close();
                            errorLabel.setText("Booking ID Already Exists");
                            return;
                        }
                        if(r.getCar().getCarId() == selectedCar.getCarId() &&
                                (r.getBookingStatus().equalsIgnoreCase("Pending") ||
                                        r.getBookingStatus().equalsIgnoreCase("Confirmed"))) {
                            ois.close();
                            errorLabel.setText("This Car Already Has An Active Reservation");
                            return;
                        }
                    } catch(EOFException eof) {
                        break;
                    }
                }
                ois.close();
            }

            Reservation reservation = new Reservation(
                    bookingId, loggedInCustomer, selectedCar, "Pending");

            FileOutputStream fos;
            ObjectOutputStream oos;
            if(reservationFile.exists() && reservationFile.length() > 0) {
                fos = new FileOutputStream(reservationFile, true);
                oos = new AppendableObjectOutputStream(fos);
            } else {
                fos = new FileOutputStream(reservationFile);
                oos = new ObjectOutputStream(fos);
            }
            oos.writeObject(reservation);
            oos.close();
            errorLabel.setText("Reservation Submitted Successfully. Booking Status: Pending");
        } catch(Exception e) {
            e.printStackTrace();
            errorLabel.setText("Unable To Process Reservation");
        }
    }

    @javafx.fxml.FXML
    public void viewCarListButtonOA(ActionEvent actionEvent) {

        reserveCarTV.getItems().clear();
        try {
            File carFile = new File("Car.bin");
            FileInputStream fis = new FileInputStream(carFile);
            ObjectInputStream ois = new ObjectInputStream(fis);
            while(true) {
                try {
                    Car c = (Car) ois.readObject();
                    reserveCarTV.getItems().add(c);
                }
                catch(EOFException eof){
                    break;
                }
            }
        }
        catch(Exception e){
            e.printStackTrace();
        }

    }

    @javafx.fxml.FXML
    public void previousPageButtonOA(ActionEvent actionEvent) throws IOException{

        FXMLLoader loader = new FXMLLoader(getClass().getResource("CustomerDashboardView.fxml"));
        Node node = loader.load();
        customerReservationPane.getChildren().setAll(node);

        CustomerDashboardViewController controller = loader.getController();
        controller.setUser(loggedInUser);

    }
}