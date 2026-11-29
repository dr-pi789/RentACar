package com.example.rentacar.alishba;

import com.example.rentacar.User;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import java.util.Optional;

import com.example.rentacar.Car;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;

import java.io.*;
import java.util.ArrayList;

public class RentalAgentOtherFunctionsViewController
{
    private User loggedInUser;

    public void setUser(User user) {
        this.loggedInUser = user;
    }

    @javafx.fxml.FXML
    private AnchorPane rentalAgentOtherFunctionsPane;
    @javafx.fxml.FXML
    private TableColumn<Car, Integer> carIdTC;
    @javafx.fxml.FXML
    private TableColumn<Car, String> rentalStatusTC;
    @javafx.fxml.FXML
    private TableColumn<Car, String> modelTC;
    @javafx.fxml.FXML
    private TableColumn<Car, Float> rentalPriceTC;
    @javafx.fxml.FXML
    private TableColumn<Car, String> availabilityStatusTC;
    @javafx.fxml.FXML
    private TableView<Car> removeAndEditCarTV;
    @javafx.fxml.FXML
    private ComboBox<String> rentalPriceFilteringCB;
    @javafx.fxml.FXML
    private Label errorLabel;

    @javafx.fxml.FXML
    public void initialize() {

        rentalPriceFilteringCB.getItems().addAll("500 <= Price <= 1000", "1000 <= Price <= 2000", "Price > 2000");

        carIdTC.setCellValueFactory(new PropertyValueFactory<>("carId"));
        modelTC.setCellValueFactory(new PropertyValueFactory<>("model"));
        rentalPriceTC.setCellValueFactory(new PropertyValueFactory<>("rentalPrice"));
        rentalStatusTC.setCellValueFactory(new PropertyValueFactory<>("rentalStatus"));
        availabilityStatusTC.setCellValueFactory(new PropertyValueFactory<>("availabilityStatus"));

    }

    @javafx.fxml.FXML
    public void previousPageButtonOA(ActionEvent actionEvent) throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("RentalAgentManageCarsView.fxml"));
        Node node = loader.load();
        rentalAgentOtherFunctionsPane.getChildren().setAll(node);

        RentalAgentManageCarsViewController controller = loader.getController();
        controller.setUser(loggedInUser);

    }

    @javafx.fxml.FXML
    public void viewCarsButtonOA(ActionEvent actionEvent) {
        removeAndEditCarTV.getItems().clear();
        try {
            File carFile = new File("Car.bin");
            FileInputStream fis = new FileInputStream(carFile);
            ObjectInputStream ois = new ObjectInputStream(fis);
            while(true) {
                try {
                    Car c = (Car) ois.readObject();
                    removeAndEditCarTV.getItems().add(c);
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
    public void filterButtonOA(ActionEvent actionEvent) {
        removeAndEditCarTV.getItems().clear();
        String selectedPrice = rentalPriceFilteringCB.getValue();
        removeAndEditCarTV.getItems().clear();
        try {
            FileInputStream fis = new FileInputStream("Car.bin");
            ObjectInputStream ois = new ObjectInputStream(fis);
            while(true) {
                try {
                    Car c = (Car) ois.readObject();
                    switch(selectedPrice) {
                        case "500 <= Price <= 1000":
                            if(c.getRentalPrice() >= 500 && c.getRentalPrice() <= 1000) {
                                removeAndEditCarTV.getItems().add(c);
                            }
                            break;

                        case "1000 <= Price <= 2000":
                            if(c.getRentalPrice() > 1000 && c.getRentalPrice() <= 2000) {
                                removeAndEditCarTV.getItems().add(c);
                            }
                            break;

                        case "Price > 2000":
                            if(c.getRentalPrice() > 2000) {
                                removeAndEditCarTV.getItems().add(c);
                            }
                            break;
                    }
                } catch(EOFException eof) {
                    break;
                }
            }
            ois.close();
        } catch(Exception e) {
            e.printStackTrace();
        }

    }

    public void updateCar(Car updatedCar) {
        ArrayList<Car> carList = new ArrayList<>();
        try {
            FileInputStream fis = new FileInputStream("Car.bin");
            ObjectInputStream ois = new ObjectInputStream(fis);
            while(true) {
                try {
                    Car c = (Car) ois.readObject();
                    if(c.getCarId() == updatedCar.getCarId()) {
                        carList.add(updatedCar);
                    }
                    else {
                        carList.add(c);
                    }
                }
                catch(EOFException eof) {
                    break;
                }
            }
            ois.close();
            FileOutputStream fos = new FileOutputStream("Car.bin");
            ObjectOutputStream oos = new ObjectOutputStream(fos);
            for(Car c : carList) {
                oos.writeObject(c);
            }
            oos.close();
        }
        catch(Exception e) {
            e.printStackTrace();
        }
    }

    @javafx.fxml.FXML
    public void editCarButtonOA(ActionEvent actionEvent) {

        Car selectedCar = removeAndEditCarTV.getSelectionModel().getSelectedItem();

        if(selectedCar == null) {
            errorLabel.setText("Please Select a Car");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Edit Car");
        dialog.setHeaderText("Update Car Information");

        TextField priceTF = new TextField(String.valueOf(selectedCar.getRentalPrice()));

        ComboBox<String> rentalCB = new ComboBox<>();
        rentalCB.getItems().addAll("Rented", "Available");
        rentalCB.setValue(selectedCar.getRentalStatus());

        ComboBox<String> availabilityCB = new ComboBox<>();
        availabilityCB.getItems().addAll("Active", "Inactive");
        availabilityCB.setValue(selectedCar.getAvailabilityStatus());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Rental Price:"), 0, 0);
        grid.add(priceTF, 1, 0);

        grid.add(new Label("Rental Status:"), 0, 1);
        grid.add(rentalCB, 1, 1);

        grid.add(new Label("Availability Status:"), 0, 2);
        grid.add(availabilityCB, 1, 2);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if(result.isPresent() && result.get() == ButtonType.OK) {
            try {
                float newPrice = Float.parseFloat(priceTF.getText());
                if(newPrice <= 0 || rentalCB.getValue() == null ||
                        availabilityCB.getValue() == null) {
                    errorLabel.setText("Invalid or Missing Information");
                    return;
                }
                selectedCar.setRentalPrice(newPrice);
                selectedCar.setRentalStatus(rentalCB.getValue());
                selectedCar.setAvailabilityStatus(availabilityCB.getValue());

                updateCar(selectedCar);

                removeAndEditCarTV.refresh();
                errorLabel.setText("Car Updated Successfully");
            } catch(NumberFormatException e) {
                errorLabel.setText("Invalid Rental Price");
            }
        }
    }

    @javafx.fxml.FXML
    public void removeCarButtonOA(ActionEvent actionEvent) {

        Car selectedCar = removeAndEditCarTV.getSelectionModel().getSelectedItem();
        if(selectedCar == null) {
            errorLabel.setText("Please Select a Car");
            return;
        }
        ArrayList<Car> carList = new ArrayList<>();
        try {
            FileInputStream fis = new FileInputStream("Car.bin");
            ObjectInputStream ois = new ObjectInputStream(fis);
            while(true) {
                try {
                    Car c = (Car) ois.readObject();
                    if(c.getCarId() != selectedCar.getCarId()) {
                        carList.add(c);
                    }
                } catch(EOFException eof) {
                    break;
                }
            }
            ois.close();
            FileOutputStream fos = new FileOutputStream("Car.bin");
            ObjectOutputStream oos = new ObjectOutputStream(fos);
            for(Car c : carList) {
                oos.writeObject(c);
            }
            oos.close();
            removeAndEditCarTV.getItems().remove(selectedCar);
            errorLabel.setText("Car Removed Successfully");

        } catch(Exception e) {
            e.printStackTrace();
            errorLabel.setText("Unable to Remove Car");
        }
    }
}