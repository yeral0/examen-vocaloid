module org.example.systrack {
    requires javafx.controls;
    requires javafx.fxml;

    // Permitir utilizar el JDBC
    requires java.sql;

    opens org.example.systrack to javafx.fxml;
    opens org.example.systrack.controller to javafx.fxml;
    opens org.example.systrack.model to javafx.base;
    exports org.example.systrack;
}
