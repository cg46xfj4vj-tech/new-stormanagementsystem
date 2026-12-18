module com.example.storemanagement {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;


    opens com.storemanagement.Front to javafx.fxml;
    exports com.storemanagement.Front;
}