module com.example.miems_gui {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.example.miems_gui to javafx.fxml;
    exports com.example.miems_gui;
}