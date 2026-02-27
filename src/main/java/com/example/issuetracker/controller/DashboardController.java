package com.example.issuetracker.controller;

import com.example.issuetracker.model.Ticket;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import com.example.issuetracker.repository.TicketStorage;


import java.time.LocalDate;

public class DashboardController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private ComboBox<String> priorityFilter;

    @FXML private Label summaryOpenLabel;
    @FXML private Label summaryInProgressLabel;
    @FXML private Label summaryClosedLabel;
    @FXML private Label summaryHighLabel;

    @FXML private TableView<Ticket> ticketTable;

    @FXML private TableColumn<Ticket, Integer> idCol;
    @FXML private TableColumn<Ticket, String> typeCol;
    @FXML private TableColumn<Ticket, String> titleCol;
    @FXML private TableColumn<Ticket, String> priorityCol;
    @FXML private TableColumn<Ticket, String> statusCol;
    @FXML private TableColumn<Ticket, LocalDate> createdCol;

    private final ObservableList<Ticket> tickets = FXCollections.observableArrayList();
    private int nextId = 1;

    private FilteredList<Ticket> filteredTickets;
    private SortedList<Ticket> sortedTickets;

    @FXML
    private void initialize() {

        statusFilter.getItems().setAll("All", "Open", "In Progress", "Closed");
        statusFilter.setValue("All");

        priorityFilter.getItems().setAll("All", "Low", "Medium", "High");
        priorityFilter.setValue("All");

        filteredTickets = new FilteredList<>(tickets, t -> true);
        sortedTickets = new SortedList<>(filteredTickets);

        sortedTickets.comparatorProperty().bind(ticketTable.comparatorProperty());
        ticketTable.setItems(sortedTickets);

        // my table columns
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        priorityCol.setCellValueFactory(new PropertyValueFactory<>("priority"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        createdCol.setCellValueFactory(new PropertyValueFactory<>("created"));

        ticketTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel == null) {
                descriptionPreview.clear();
            } else {
                descriptionPreview.setText(newSel.getDescription());
            }
        });

        // live filtering
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        statusFilter.valueProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        priorityFilter.valueProperty().addListener((obs, oldVal, newVal) -> applyFilters());


        tickets.addAll(TicketStorage.loadTickets());

        nextId = tickets.stream()
                .mapToInt(Ticket::getId)
                .max()
                .orElse(0) + 1;


        applyFilters();
    }

    @FXML
    private void onClearFilters() {
        searchField.clear();
        statusFilter.setValue("All");
        priorityFilter.setValue("All");
        applyFilters();
    }

    // filtering logic
    private void applyFilters() {
        String search = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String status = statusFilter.getValue();
        String priority = priorityFilter.getValue();

        filteredTickets.setPredicate(ticket -> {
            if (ticket == null) return false;

            // ill have search match title or description (easir tracking)
            boolean matchesSearch = search.isEmpty()
                    || (ticket.getTitle() != null && ticket.getTitle().toLowerCase().contains(search))
                    || (ticket.getDescription() != null && ticket.getDescription().toLowerCase().contains(search));

            boolean matchesStatus = (status == null || status.equals("All"))
                    || status.equals(ticket.getStatus());

            boolean matchesPriority = (priority == null || priority.equals("All"))
                    || priority.equals(ticket.getPriority());

            return matchesSearch && matchesStatus && matchesPriority;
        });

        refreshSummary();
    }

    @FXML
    private void onAdd() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/issuetracker/ticket-form-view.fxml")
            );

            Parent root = loader.load();
            TicketFormController formController = loader.getController();

            Stage stage = new Stage();
            stage.setTitle("Add Ticket");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            Ticket created = formController.getCreatedTicket();
            if (created != null) {
                Ticket toAdd = new Ticket(
                        nextId++,
                        created.getType(),
                        created.getTitle(),
                        created.getDescription(),
                        created.getPriority(),
                        created.getStatus(),
                        created.getCreated()
                );

                tickets.add(toAdd);
                TicketStorage.saveTickets(tickets);
                applyFilters();
            }

        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Could not open form:\n" + e.getMessage());
            alert.setHeaderText("Error");
            alert.showAndWait();
            e.printStackTrace();
        }
    }

    @FXML
    private void onEdit() {
        Ticket selected = ticketTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            Alert a = new Alert(Alert.AlertType.INFORMATION, "Please select a ticket to edit.");
            a.setHeaderText("Nothing selected");
            a.showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/issuetracker/ticket-form-view.fxml")
            );

            Parent root = loader.load();
            TicketFormController formController = loader.getController();

            formController.setTicketForEdit(selected);

            Stage stage = new Stage();
            stage.setTitle("Edit Ticket");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            Ticket edited = formController.getCreatedTicket();
            if (edited != null) {
                selected.setType(edited.getType());
                selected.setTitle(edited.getTitle());
                selected.setDescription(edited.getDescription());
                selected.setPriority(edited.getPriority());
                selected.setStatus(edited.getStatus());

                TicketStorage.saveTickets(tickets);
                applyFilters();
            }

        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Could not open form:\n" + e.getMessage());
            alert.setHeaderText("Error");
            alert.showAndWait();
            e.printStackTrace();
        }
    }

    @FXML
    private void onDelete() {
        Ticket selected = ticketTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            Alert a = new Alert(Alert.AlertType.INFORMATION, "Please select a ticket to delete.");
            a.setHeaderText("Nothing selected");
            a.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Issue Tracker");
        confirm.setHeaderText("Delete ticket #" + selected.getId() + "?");
        confirm.setContentText("This cannot be undone.");

        ButtonType result = confirm.showAndWait().orElse(ButtonType.CANCEL);
        if (result == ButtonType.OK) {
            tickets.remove(selected);
            TicketStorage.saveTickets(tickets);
            applyFilters();
        }
    }

    @FXML
    private void onReport() {
        String report = buildReportText();

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Issue Tracker Report");
        alert.setHeaderText("Summary Report");

        // need to create a scroll/drop box for report
        TextArea area = new TextArea(report);
        area.setEditable(false);
        area.setWrapText(true);
        area.setPrefColumnCount(60);
        area.setPrefRowCount(18);

        alert.getDialogPane().setContent(area);
        alert.showAndWait();
    }

    private String buildReportText() {
        int total = tickets.size();

        long open = countByStatus("Open");
        long inProg = countByStatus("In Progress");
        long closed = countByStatus("Closed");

        long low = countByPriority("Low");
        long med = countByPriority("Medium");
        long high = countByPriority("High");

        long bugs = countByType("Bug");
        long features = countByType("Feature");

        return ""
                + "TOTAL TICKETS: " + total + "\n\n"
                + "By Status:\n"
                + "  Open: " + open + "\n"
                + "  In Progress: " + inProg + "\n"
                + "  Closed: " + closed + "\n\n"
                + "By Priority:\n"
                + "  Low: " + low + "\n"
                + "  Medium: " + med + "\n"
                + "  High: " + high + "\n\n"
                + "By Type:\n"
                + "  Bug: " + bugs + "\n"
                + "  Feature: " + features + "\n";
    }

    private long countByStatus(String status) {
        return tickets.stream().filter(t -> status.equals(t.getStatus())).count();
    }

    private long countByPriority(String priority) {
        return tickets.stream().filter(t -> priority.equals(t.getPriority())).count();
    }

    private long countByType(String type) {
        return tickets.stream().filter(t -> type.equals(t.getType())).count();
    }

    private void refreshSummary() {
        long open = tickets.stream().filter(t -> "Open".equals(t.getStatus())).count();
        long inProg = tickets.stream().filter(t -> "In Progress".equals(t.getStatus())).count();
        long closed = tickets.stream().filter(t -> "Closed".equals(t.getStatus())).count();
        long high = tickets.stream().filter(t -> "High".equals(t.getPriority())).count();

        summaryOpenLabel.setText("Open: " + open);
        summaryInProgressLabel.setText("In Progress: " + inProg);
        summaryClosedLabel.setText("Closed: " + closed);
        summaryHighLabel.setText("High Priority: " + high);
    }

    @FXML private TextArea descriptionPreview;

    private void info(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Issue Tracker");
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();
    }
}