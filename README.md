
# IssueTracker – JavaFX Desktop Application

## Overview

IssueTracker is a desktop application built using JavaFX that allows users to create, manage, filter, and track issues within a structured system. The project focuses on applying object-oriented design principles, MVC-style separation, and persistent file storage to build a functional and maintainable application.

The goal was to design a clean user interface while implementing structured backend logic to handle ticket management, filtering, and data persistence.

## Architecture and Design

The application follows a clear separation of concerns between UI, controllers, and data handling:

* `IssueTrackerApp` – Entry point that loads the main dashboard view
* `DashboardController` – Manages the main interface, table view, filters, summaries, and user interactions
* `TicketFormController` – Handles ticket creation and editing logic
* `Ticket` – Data model representing an individual issue
* `TicketStorage` – Manages file-based persistence

The UI is built using FXML, separating layout from application logic. Controllers handle user events and interact with the data model and storage layer.

## Core Features

* Add, edit, and delete tickets
* Search functionality with dynamic filtering
* Status and priority filters using `FilteredList` and `SortedList`
* Summary labels displaying ticket statistics
* Description preview panel
* Persistent storage using structured text files

Ticket data is automatically loaded on startup and saved after modifications, ensuring state consistency across sessions.

## Data Management

Tickets are stored in a structured text file using a pipe-separated format with escaping and unescaping logic to preserve data integrity. The system determines the next available ticket ID dynamically based on existing records.

This approach reinforces understanding of persistence without relying on external databases.

## Key Concepts Applied

* JavaFX UI development with FXML
* MVC-style separation of concerns
* Event-driven programming
* File-based data persistence
* Collection transformation using `FilteredList` and `SortedList`
* Object-oriented design and state management

## Outcome

This project strengthened my ability to design and structure a full desktop application, manage state effectively, and implement clean separation between presentation and logic. It reflects practical experience building maintainable software with both frontend and backend components in Java.
