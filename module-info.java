module Library {
    requires java.sql;

    requires javafx.controls;
    requires mysql.connector.j;

    opens org.example to javafx.fxml;
    exports org.example;
}