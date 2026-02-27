module com.example.issuetracker {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.issuetracker.controller to javafx.fxml;
    opens com.example.issuetracker.model to javafx.base;
    exports com.example.issuetracker.app;
}