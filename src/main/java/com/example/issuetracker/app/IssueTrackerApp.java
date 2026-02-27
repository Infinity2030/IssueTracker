package com.example.issuetracker.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class IssueTrackerApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                IssueTrackerApp.class.getResource("/com/example/issuetracker/dashboard-view.fxml")
        );

        Scene scene = new Scene(loader.load(), 900, 600);
        stage.setTitle("Issue Tracker");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}