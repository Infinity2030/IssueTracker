package com.example.issuetracker.controller;

import com.example.issuetracker.model.Ticket;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;

public class TicketFormController {

    @FXML private ComboBox<String> typeBox;
    @FXML private TextField titleField;
    @FXML private TextArea descriptionArea;
    @FXML private ComboBox<String> priorityBox;
    @FXML private ComboBox<String> statusBox;
    @FXML private ComboBox<String> severityBox;
    @FXML private TextField requestedByField;

    private Ticket createdTicket;

    public Ticket getCreatedTicket() {
        return createdTicket;
    }

    public void setTicketForEdit(Ticket existing) {
        typeBox.setValue(existing.getType());
        titleField.setText(existing.getTitle());
        descriptionArea.setText(existing.getDescription());
        priorityBox.setValue(existing.getPriority());
        statusBox.setValue(existing.getStatus());
    }

    @FXML
    private void initialize() {
        typeBox.getItems().setAll("Bug", "Feature");
        typeBox.setValue("Bug");

        priorityBox.getItems().setAll("Low", "Medium", "High");
        priorityBox.setValue("Medium");

        statusBox.getItems().setAll("Open", "In Progress", "Closed");
        statusBox.setValue("Open");

        severityBox.getItems().setAll("1", "2", "3", "4", "5");
        severityBox.setValue("3");
    }

    @FXML
    private void onSave() {
        String title = titleField.getText();
        if (title == null || title.trim().isEmpty()) {
            Alert a = new Alert(Alert.AlertType.ERROR, "Title is required.");
            a.setHeaderText("Validation Error");
            a.showAndWait();
            return;
        }

        createdTicket = new Ticket(
                0,
                typeBox.getValue(),
                title.trim(),
                descriptionArea.getText(),
                priorityBox.getValue(),
                statusBox.getValue(),
                LocalDate.now()
        );

        ((Stage) titleField.getScene().getWindow()).close();
    }

    @FXML
    private void onCancel() {
        createdTicket = null;
        ((Stage) titleField.getScene().getWindow()).close();
    }
}