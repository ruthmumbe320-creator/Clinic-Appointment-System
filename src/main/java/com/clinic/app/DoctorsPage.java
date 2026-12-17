
package com.clinic.app;

import java.sql.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class DoctorsPage {

    private TextField name;
    private TextField specialization;
    private TextField phone;
    private TextField searchField;
    private TextField deleteId;

    private Button save;
    private Button update;
    private Button cancelEdit;

    private TableView<DoctorRecord> table;
    private ObservableList<DoctorRecord> doctorRecords =
            FXCollections.observableArrayList();

    private int selectedDoctorId = -1;

    public Stage show() {

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(25));
        layout.setStyle("-fx-background-color: #F4F7FB;");

        Label heading = new Label("Doctor Management");
        heading.setStyle(
                "-fx-font-size: 26px; -fx-font-weight: bold;");

        // Doctor input fields
        name = new TextField();
        name.setPromptText("Doctor's full name");

        specialization = new TextField();
        specialization.setPromptText("Specialization");

        phone = new TextField();
        phone.setPromptText("Phone number");

        save = new Button("Save Doctor");
        update = new Button("Update Doctor");
        cancelEdit = new Button("Cancel Edit");

        update.setDisable(true);
        cancelEdit.setDisable(true);

        HBox formButtons = new HBox(10, save, update, cancelEdit);

        VBox form = new VBox(10,
                new Label("Register / Edit Doctor"),
                new Label("Full Name"), name,
                new Label("Specialization"), specialization,
                new Label("Phone Number"), phone,
                formButtons
        );

        form.setPadding(new Insets(18));
        form.setStyle(
                "-fx-background-color: white; -fx-background-radius: 10;");

        // Search controls
        searchField = new TextField();
        searchField.setPromptText(
                "Search by ID, name or specialization");

        Button search = new Button("Search");
        Button showAll = new Button("Show All");

        HBox searchArea = new HBox(10, searchField, search, showAll);

        // Doctor records table
        table = new TableView<>();
        table.setItems(doctorRecords);
        table.setPlaceholder(new Label("No doctors found."));
        table.setPrefHeight(300);

        TableColumn<DoctorRecord, Integer> idColumn =
                new TableColumn<>("ID");
        idColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(
                        data.getValue().getId()).asObject());

        TableColumn<DoctorRecord, String> nameColumn =
                new TableColumn<>("Full Name");
        nameColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getName()));

        TableColumn<DoctorRecord, String> specializationColumn =
                new TableColumn<>("Specialization");
        specializationColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getSpecialization()));

        TableColumn<DoctorRecord, String> phoneColumn =
                new TableColumn<>("Phone Number");
        phoneColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getPhone()));

        idColumn.setPrefWidth(60);
        nameColumn.setPrefWidth(220);
        specializationColumn.setPrefWidth(220);
        phoneColumn.setPrefWidth(150);

        table.getColumns().addAll(
                idColumn,
                nameColumn,
                specializationColumn,
                phoneColumn
        );

        // Delete controls
        deleteId = new TextField();
        deleteId.setPromptText("Enter doctor ID to delete");

        Button delete = new Button("Delete Doctor");
        delete.setStyle(
                "-fx-background-color: #B91C1C; -fx-text-fill: white;");

        HBox deleteArea = new HBox(10, deleteId, delete);

        // Save new doctor
        save.setOnAction(event -> saveDoctor());

        // Edit selected doctor
        Button edit = new Button("Edit Selected");
        edit.setOnAction(event -> editSelectedDoctor());

        // Update doctor
        update.setOnAction(event -> updateDoctor());

        // Cancel editing
        cancelEdit.setOnAction(event -> resetForm());

        // Search doctor
        search.setOnAction(event ->
                loadDoctors(searchField.getText().trim()));

        searchField.setOnAction(event ->
                loadDoctors(searchField.getText().trim()));

        // Show all doctors
        showAll.setOnAction(event -> {
            searchField.clear();
            loadDoctors("");
        });

        // Delete doctor
        delete.setOnAction(event -> deleteDoctor());

        layout.getChildren().addAll(
                heading,
                form,
                new Label("Search Doctors"),
                searchArea,
                new Label("Doctor Records"),
                table,
                edit,
                new Label("Delete Doctor"),
                deleteArea
        );

        loadDoctors("");

        Stage stage = new Stage();
        stage.setTitle("Clinic Care - Doctors");
        stage.setScene(new Scene(layout, 850, 850));
        stage.setMinWidth(700);
        stage.show();

        return stage;
    }

    // Register a new doctor
    private void saveDoctor() {

        if (name.getText().isBlank()
                || specialization.getText().isBlank()
                || phone.getText().isBlank()) {

            message("Missing Information",
                    "Complete all doctor details.");
            return;
        }

        String sql = """
            INSERT INTO doctors (name, specialization, phone)
            VALUES (?, ?, ?)
            """;

        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name.getText().trim());
            ps.setString(2, specialization.getText().trim());
            ps.setString(3, phone.getText().trim());

            ps.executeUpdate();

            message("Success", "Doctor registered successfully!");

            resetForm();
            loadDoctors(searchField.getText().trim());

        } catch (SQLException e) {
            message("Saving Failed", e.getMessage());
        }
    }

    // Load selected doctor's details into the form
    private void editSelectedDoctor() {

        DoctorRecord selected = table.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {
            message("No Selection",
                    "Select a doctor from the table first.");
            return;
        }

        selectedDoctorId = selected.getId();

        name.setText(selected.getName());
        specialization.setText(selected.getSpecialization());
        phone.setText(selected.getPhone());

        save.setDisable(true);
        update.setDisable(false);
        cancelEdit.setDisable(false);
    }

    // Save changes to an existing doctor
    private void updateDoctor() {

        if (selectedDoctorId == -1) {
            message("No Doctor Selected",
                    "Select a doctor to edit first.");
            return;
        }

        if (name.getText().isBlank()
                || specialization.getText().isBlank()
                || phone.getText().isBlank()) {

            message("Missing Information",
                    "Complete all doctor details.");
            return;
        }

        String sql = """
            UPDATE doctors
            SET name = ?, specialization = ?, phone = ?
            WHERE doctor_id = ?
            """;

        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name.getText().trim());
            ps.setString(2, specialization.getText().trim());
            ps.setString(3, phone.getText().trim());
            ps.setInt(4, selectedDoctorId);

            int updated = ps.executeUpdate();

            if (updated > 0) {
                message("Success",
                        "Doctor details updated successfully!");

                resetForm();
                loadDoctors(searchField.getText().trim());
            } else {
                message("Not Found",
                        "The selected doctor could not be found.");
            }

        } catch (SQLException e) {
            message("Update Failed", e.getMessage());
        }
    }

    // Clear the form and return to registration mode
    private void resetForm() {

        name.clear();
        specialization.clear();
        phone.clear();

        selectedDoctorId = -1;

        save.setDisable(false);
        update.setDisable(true);
        cancelEdit.setDisable(true);

        table.getSelectionModel().clearSelection();
    }

    // Load doctors into the table
    private void loadDoctors(String keyword) {

        doctorRecords.clear();

        String sql = """
            SELECT * FROM doctors
            WHERE CAST(doctor_id AS TEXT) LIKE ?
               OR name LIKE ?
               OR specialization LIKE ?
            ORDER BY doctor_id DESC
            """;

        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            ps.setString(1, search);
            ps.setString(2, search);
            ps.setString(3, search);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    doctorRecords.add(new DoctorRecord(
                            rs.getInt("doctor_id"),
                            rs.getString("name"),
                            rs.getString("specialization"),
                            rs.getString("phone")
                    ));
                }
            }

        } catch (SQLException e) {
            message("Database Error", e.getMessage());
        }
    }

    // Delete a doctor using their ID
    private void deleteDoctor() {

        String id = deleteId.getText().trim();

        if (id.isEmpty()) {
            message("Missing ID",
                    "Enter the doctor ID first.");
            return;
        }

        int doctorId;

        try {
            doctorId = Integer.parseInt(id);
        } catch (NumberFormatException e) {
            message("Invalid ID",
                    "Doctor ID must be a number.");
            return;
        }

        Alert confirmation =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Confirm Deletion");
        confirmation.setHeaderText("Delete doctor?");
        confirmation.setContentText(
                "This action cannot be undone. Continue?");

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {
            return;
        }

        try (Connection con = Database.connect()) {

            // Prevent deletion if the doctor has appointments
            try (PreparedStatement check = con.prepareStatement(
                    "SELECT COUNT(*) FROM appointments WHERE doctor_id = ?")) {

                check.setInt(1, doctorId);

                try (ResultSet rs = check.executeQuery()) {

                    if (rs.next() && rs.getInt(1) > 0) {
                        message("Deletion Not Allowed",
                                "This doctor has appointments. "
                                + "Handle those appointments first.");
                        return;
                    }
                }
            }

            try (PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM doctors WHERE doctor_id = ?")) {

                ps.setInt(1, doctorId);

                int deleted = ps.executeUpdate();

                if (deleted > 0) {
                    message("Success",
                            "Doctor deleted successfully.");

                    if (selectedDoctorId == doctorId) {
                        resetForm();
                    }
                } else {
                    message("Not Found",
                            "No doctor has that ID.");
                }
            }

            deleteId.clear();
            loadDoctors(searchField.getText().trim());

        } catch (SQLException e) {
            message("Deletion Failed", e.getMessage());
        }
    }

    // Display messages
    private void message(String title, String content) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // Represents one doctor in the table
    public static class DoctorRecord {

        private final int id;
        private final String name;
        private final String specialization;
        private final String phone;

        public DoctorRecord(int id, String name,
                String specialization, String phone) {

            this.id = id;
            this.name = name;
            this.specialization = specialization;
            this.phone = phone;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getSpecialization() {
            return specialization;
        }

        public String getPhone() {
            return phone;
        }
    }
}
