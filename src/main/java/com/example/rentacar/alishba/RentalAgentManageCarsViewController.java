package com.example.rentacar.alishba;

import com.example.rentacar.AppendableObjectOutputStream;
import com.example.rentacar.Car;
import com.example.rentacar.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;

import java.io.*;
import java.util.ArrayList;

public class RentalAgentManageCarsViewController
{
    private User loggedInUser;

    public void setUser(User user) {
        this.loggedInUser = user;
    }

    @javafx.fxml.FXML
    private AnchorPane rentalAgentManageCarsPane;
    @javafx.fxml.FXML
    private TableColumn<Car, Integer> carIdTC;
    @javafx.fxml.FXML
    private ComboBox<String> rentalStatusCB;
    @javafx.fxml.FXML
    private ComboBox<String> modelCB;
    @javafx.fxml.FXML
    private TableColumn<Car, Float> rentalPriceTC;
    @javafx.fxml.FXML
    private TextField rentalPriceTF;
    @javafx.fxml.FXML
    private TableView<Car> manageCarTV;
    @javafx.fxml.FXML
    private TableColumn<Car, String> rentalStatusTC;
    @javafx.fxml.FXML
    private TableColumn<Car, String> modelTC;
    @javafx.fxml.FXML
    private TextField carIdTF;
    @javafx.fxml.FXML
    private ComboBox<String> availabilityStatusCB;
    @javafx.fxml.FXML
    private TableColumn<Car, String> availabilityStatusTC;
    @FXML
    private Label errorLabel;

    @javafx.fxml.FXML
    public void initialize() {

        modelCB.getItems().addAll("Hyundai", "Nissan", "Honda", "Toyota", "Volkswagen", "Ford", "Audi", "BMW");
        rentalStatusCB.getItems().addAll("Available", "Rented");
        availabilityStatusCB.getItems().addAll("Active", "Inactive");

        carIdTC.setCellValueFactory(new PropertyValueFactory<>("carId"));
        modelTC.setCellValueFactory(new PropertyValueFactory<>("model"));
        rentalPriceTC.setCellValueFactory(new PropertyValueFactory<>("rentalPrice"));
        rentalStatusTC.setCellValueFactory(new PropertyValueFactory<>("rentalStatus"));
        availabilityStatusTC.setCellValueFactory(new PropertyValueFactory<>("availabilityStatus"));

    }


    @javafx.fxml.FXML
    public void addCarButtonOA(ActionEvent actionEvent) {
        if(carIdTF.getText().isBlank() ||
                modelCB.getValue().isBlank() ||
                rentalPriceTF.getText().isBlank()) {
            errorLabel.setText("Please Fill In All Fields");
            return;
        }
        try {
            if(carIdTF.getText().length() != 4) {
                errorLabel.setText("Car ID Must Be Exactly 4 Digits");
                return;
            }
            int carID = Integer.parseInt(carIdTF.getText());
            float price = Float.parseFloat(rentalPriceTF.getText());
            File carFile = new File("Car.bin");

            if(carFile.exists() && carFile.length() > 0) {
                FileInputStream fis = new FileInputStream(carFile);
                ObjectInputStream ois = new ObjectInputStream(fis);
                while(true) {
                    try {
                        Car existingCar = (Car) ois.readObject();
                        if(existingCar.getCarId() == carID) {
                            ois.close();
                            errorLabel.setText("Car ID Already Exists");
                            return;
                        }
                    }
                    catch(EOFException eof) {
                        break;
                    }
                }
                ois.close();
            }
            Car c = new Car(
                    carID,
                    modelCB.getValue(),
                    price,
                    rentalStatusCB.getValue(),
                    availabilityStatusCB.getValue()
            );
            FileOutputStream fos;
            ObjectOutputStream oos;
            if(carFile.exists() && carFile.length() > 0) {
                fos = new FileOutputStream(carFile, true);
                oos = new AppendableObjectOutputStream(fos);
            }
            else {
                fos = new FileOutputStream(carFile);
                oos = new ObjectOutputStream(fos);
            }
            oos.writeObject(c);
            oos.close();
            errorLabel.setText("Car Added Successfully");
        }
        catch(NumberFormatException e) {
            errorLabel.setText("Invalid ID or Rental Price");
        }
        catch(Exception e) {
            e.printStackTrace();
        }
    }

    @javafx.fxml.FXML
    public void previousPageButtonOA(ActionEvent actionEvent) throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("RentalAgentDashboardView.fxml"));
        Node node = loader.load();
        rentalAgentManageCarsPane.getChildren().setAll(node);

        RentalAgentDashboardViewController controller = loader.getController();
        controller.setUser(loggedInUser);

    }

    @javafx.fxml.FXML
    public void otherFunctionsButtonOA(ActionEvent actionEvent) throws IOException{

        FXMLLoader loader = new FXMLLoader(getClass().getResource("RentalAgentOtherFunctionsView.fxml"));
        Node node = loader.load();
        rentalAgentManageCarsPane.getChildren().setAll(node);

        RentalAgentOtherFunctionsViewController controller = loader.getController();
        controller.setUser(loggedInUser);

    }

    @FXML
    public void viewCarsButtonOA(ActionEvent actionEvent) {
        manageCarTV.getItems().clear();
        try {
            File carFile = new File("Car.bin");
            FileInputStream fis = new FileInputStream(carFile);
            ObjectInputStream ois = new ObjectInputStream(fis);
            while(true) {
                try {
                    Car c = (Car) ois.readObject();
                    manageCarTV.getItems().add(c);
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
}