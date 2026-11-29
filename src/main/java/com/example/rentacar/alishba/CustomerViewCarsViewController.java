package com.example.rentacar.alishba;

import com.example.rentacar.User;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import com.example.rentacar.Car;
import javafx.event.ActionEvent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;

import java.io.*;

public class CustomerViewCarsViewController
{
    private User loggedInUser;

    public void setUser(User user) {
        this.loggedInUser = user;
    }

    @javafx.fxml.FXML
    private AnchorPane customerViewCarsPane;
    @javafx.fxml.FXML
    private TableColumn<Car, Integer> carIdTC;
    @javafx.fxml.FXML
    private TableColumn<Car, String> rentalStatusTC;
    @javafx.fxml.FXML
    private TableColumn<Car, String> modelTC;
    @javafx.fxml.FXML
    private TableColumn<Car, Float> rentalPriceTC;
    @javafx.fxml.FXML
    private ComboBox<String> modelFilteringCB;
    @javafx.fxml.FXML
    private TableColumn<Car, String> availabilityStatusTC;
    @javafx.fxml.FXML
    private TableView<Car> viewCarTV;
    @javafx.fxml.FXML
    private Label errorLabel;

    @javafx.fxml.FXML
    public void initialize() {

        modelFilteringCB.getItems().addAll("Hyundai", "Nissan", "Honda", "Toyota", "Volkswagen", "Ford", "Audi", "BMW");

        carIdTC.setCellValueFactory(new PropertyValueFactory<>("carId"));
        modelTC.setCellValueFactory(new PropertyValueFactory<>("model"));
        rentalPriceTC.setCellValueFactory(new PropertyValueFactory<>("rentalPrice"));
        rentalStatusTC.setCellValueFactory(new PropertyValueFactory<>("rentalStatus"));
        availabilityStatusTC.setCellValueFactory(new PropertyValueFactory<>("availabilityStatus"));

    }

    @javafx.fxml.FXML
    public void viewCarsButtonOA(ActionEvent actionEvent) {

        viewCarTV.getItems().clear();
        try {
            File carFile = new File("Car.bin");
            FileInputStream fis = new FileInputStream(carFile);
            ObjectInputStream ois = new ObjectInputStream(fis);
            while(true) {
                try {
                    Car c = (Car) ois.readObject();
                    viewCarTV.getItems().add(c);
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

        viewCarTV.getItems().clear();
        String selectedModel = modelFilteringCB.getValue();
        viewCarTV.getItems().clear();
        try {
            FileInputStream fis = new FileInputStream("Car.bin");
            ObjectInputStream ois = new ObjectInputStream(fis);
            while(true) {
                try {
                    Car c = (Car) ois.readObject();
                    switch(selectedModel) {
                        case "Hyundai":
                            if(c.getModel().equals("Hyundai")) {
                                viewCarTV.getItems().add(c);
                            }
                            break;

                        case "Nissan":
                            if(c.getModel().equals("Nissan")) {
                                viewCarTV.getItems().add(c);
                            }
                            break;

                        case "Honda":
                            if(c.getModel().equals("Honda")) {
                                viewCarTV.getItems().add(c);
                            }
                            break;

                        case "Toyota":
                            if(c.getModel().equals("Toyota")) {
                                viewCarTV.getItems().add(c);
                            }
                            break;

                        case "Volkswagen":
                            if(c.getModel().equals("Volkswagen")) {
                                viewCarTV.getItems().add(c);
                            }
                            break;

                        case "Ford":
                            if(c.getModel().equals("Ford")) {
                                viewCarTV.getItems().add(c);
                            }
                            break;

                        case "Audi":
                            if(c.getModel().equals("Audi")) {
                                viewCarTV.getItems().add(c);
                            }
                            break;

                        case "BMW":
                            if(c.getModel().equals("BMW")) {
                                viewCarTV.getItems().add(c);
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

    @javafx.fxml.FXML
    public void viewSelectedCarInformationButtonOA(ActionEvent actionEvent) {

        Car selectedCar = viewCarTV.getSelectionModel().getSelectedItem();

        if(selectedCar == null) {
            errorLabel.setText("Please Select a Car");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Car Details");
        dialog.setHeaderText("Selected Car Information");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);

        grid.add(new Label("Car ID:"), 0, 0);
        grid.add(new Label(String.valueOf(selectedCar.getCarId())), 1, 0);

        grid.add(new Label("Model:"), 0, 1);
        grid.add(new Label(selectedCar.getModel()), 1, 1);

        grid.add(new Label("Rental Price:"), 0, 2);
        grid.add(new Label(String.valueOf(selectedCar.getRentalPrice())), 1, 2);

        grid.add(new Label("Rental Status:"), 0, 3);
        grid.add(new Label(selectedCar.getRentalStatus()), 1, 3);

        grid.add(new Label("Availability Status:"), 0, 4);
        grid.add(new Label(selectedCar.getAvailabilityStatus()), 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);

        dialog.showAndWait();

    }

    @javafx.fxml.FXML
    public void previousPageButtonOA(ActionEvent actionEvent) throws IOException {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("CustomerDashboardView.fxml"));
        Node node = loader.load();
        customerViewCarsPane.getChildren().setAll(node);

        CustomerDashboardViewController controller = loader.getController();
        controller.setUser(loggedInUser);

    }
}