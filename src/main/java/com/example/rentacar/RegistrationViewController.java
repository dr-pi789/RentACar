package com.example.rentacar;

import com.example.rentacar.ahnaf.FeedbackOfficer;
import com.example.rentacar.ahnaf.FinanceOfficer;
import com.example.rentacar.alishba.Customer;
import com.example.rentacar.alishba.RentalAgent;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;

import java.io.*;

public class RegistrationViewController
{
    @javafx.fxml.FXML
    private Label registrationLabel;
    @javafx.fxml.FXML
    private TextField nameTF;
    @javafx.fxml.FXML
    private TextField passwordPF;
    @javafx.fxml.FXML
    private AnchorPane registrationPane;
    @javafx.fxml.FXML
    private TextField idTF;
    @javafx.fxml.FXML
    private ComboBox<String> userTypeCB;

    @javafx.fxml.FXML
    public void initialize() {

        userTypeCB.getItems().addAll("Finance Officer", "Feedback Officer", "Rental Agent", "Customer");

    }

    private boolean isDuplicateId(int id) throws IOException, ClassNotFoundException {

        String[] files = {
                "Customer.bin",
                "RentalAgent.bin",
                "FinanceOfficer.bin",
                "FeedbackOfficer.bin"
        };
        for (String fileName : files) {
            File file = new File(fileName);
            if (!file.exists() || file.length() == 0) {
                continue;
            }
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                while (true) {
                    User user = (User) ois.readObject();

                    if (user.getId() == id) {
                        return true;
                    }
                }
            } catch (EOFException e) {
                // Reached the end of this file
            }
        }
        return false;
    }

    @javafx.fxml.FXML
    public void createAccountButtonOA(ActionEvent actionEvent) {

        if (idTF.getText().isBlank() || nameTF.getText().isBlank() ||
                passwordPF.getText().isBlank() || userTypeCB.getValue() == null) {
            registrationLabel.setText("Please fill in all fields");
            return;
        }
        int id;
        try {
            id = Integer.parseInt(idTF.getText());
        } catch (NumberFormatException e) {
            registrationLabel.setText("Please enter a valid ID");
            return;
        }
        try {
            if (isDuplicateId(id)) {
                registrationLabel.setText("ID already exists");
                return;
            }
        } catch (Exception e) {
            e.printStackTrace();
            registrationLabel.setText("Error checking existing accounts");
            return;
        }
        if(userTypeCB.getValue().equals("Customer")){

            Customer c = new Customer(
                    id,
                    nameTF.getText(),
                    userTypeCB.getValue(),
                    passwordPF.getText()
            );
            try {
                File customerFile = new File("Customer.bin");
                FileOutputStream fos;
                ObjectOutputStream oos;

                if(customerFile.exists() && customerFile.length() > 0){
                    fos = new FileOutputStream(customerFile, true);
                    oos = new AppendableObjectOutputStream(fos);
                }
                else{
                    fos = new FileOutputStream(customerFile);
                    oos = new ObjectOutputStream(fos);
                }

                oos.writeObject(c);
                oos.close();
                registrationLabel.setText("Customer Account Created Successfully");
            }
            catch (Exception e){
                e.printStackTrace();
            }
        }
        else if (userTypeCB.getValue().equals("Rental Agent")) {

            RentalAgent c = new RentalAgent(
                    id,
                    nameTF.getText(),
                    userTypeCB.getValue(),
                    passwordPF.getText()
            );
            try {
                File rentalAgentFile = new File("RentalAgent.bin");
                FileOutputStream fos;
                ObjectOutputStream oos;

                if(rentalAgentFile.exists() && rentalAgentFile.length() > 0){
                    fos = new FileOutputStream(rentalAgentFile, true);
                    oos = new AppendableObjectOutputStream(fos);
                }
                else{
                    fos = new FileOutputStream(rentalAgentFile);
                    oos = new ObjectOutputStream(fos);
                }

                oos.writeObject(c);
                oos.close();
                registrationLabel.setText("Rental Agent Account Created Successfully");
            }
            catch (Exception e){
                e.printStackTrace();
            }

        }
        else if (userTypeCB.getValue().equals("Finance Officer")) {

            FinanceOfficer f = new FinanceOfficer(
                    id,
                    nameTF.getText(),
                    userTypeCB.getValue(),
                    passwordPF.getText()
            );
            try {
                File financeOfficerFile = new File("FinanceOfficer.bin");
                FileOutputStream fos;
                ObjectOutputStream oos;

                if (financeOfficerFile.exists() && financeOfficerFile.length() > 0) {
                    fos = new FileOutputStream(financeOfficerFile, true);
                    oos = new AppendableObjectOutputStream(fos);
                } else {
                    fos = new FileOutputStream(financeOfficerFile);
                    oos = new ObjectOutputStream(fos);
                }

                oos.writeObject(f);
                oos.close();
                registrationLabel.setText("Finance Officer Account Created Successfully");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        else if (userTypeCB.getValue().equals("Feedback Officer")) {

            FeedbackOfficer f = new FeedbackOfficer(
                    id,
                    nameTF.getText(),
                    userTypeCB.getValue(),
                    passwordPF.getText()
            );
            try {
                File feedbackOfficerFile = new File("FeedbackOfficer.bin");
                FileOutputStream fos;
                ObjectOutputStream oos;

                if (feedbackOfficerFile.exists() && feedbackOfficerFile.length() > 0) {
                    fos = new FileOutputStream(feedbackOfficerFile, true);
                    oos = new AppendableObjectOutputStream(fos);
                } else {
                    fos = new FileOutputStream(feedbackOfficerFile);
                    oos = new ObjectOutputStream(fos);
                }

                oos.writeObject(f);
                oos.close();
                registrationLabel.setText("Feedback Officer Account Created Successfully");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @javafx.fxml.FXML
    public void previousPageButtonOA(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("FirstPageView.fxml"));
            Node node = loader.load();
            registrationPane.getChildren().setAll(node);
        }
        catch(Exception e){
            e.printStackTrace();
        }

    }
}