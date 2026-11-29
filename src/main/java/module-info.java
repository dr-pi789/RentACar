module com.example.rentacar {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.desktop;
    requires javafx.base;

    opens com.example.rentacar to javafx.fxml;
    exports com.example.rentacar;
    exports com.example.rentacar.alishba;
    opens com.example.rentacar.alishba to javafx.fxml;
    exports com.example.rentacar.ahnaf;
    opens com.example.rentacar.ahnaf to javafx.fxml;
}