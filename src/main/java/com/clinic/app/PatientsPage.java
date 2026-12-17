
package com.clinic.app;

import java.sql.*;
import java.time.LocalDate;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class PatientsPage {

    private final ObservableList<PatientRecord> patientRecords =
            FXCollections.observableArrayList();

    private TableView<PatientRecord> table;

    private TextField name;
    private TextField phone;
    private TextField email;
    private ComboBox<String> gender;
    private DatePicker dob;

    private TextField searchField;
    private TextField deleteId;

    private Button save;
    private Button update;
    private Button edit;
    private Button cancelEdit;

    // Stores the ID of the patient currently being edited
    private int editingPatientId = -1;

    public Stage show() {

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(25));
        layout.setStyle("-fx-background-color: #F4F7FB;");

        Label heading = new Label("Patient Management");
        heading.setStyle(
                "-fx-font-size: 26px; -fx-font-weight: bold;"
        );

        // PATIENT FORM
        name = new TextField();
        name.setPromptText("Full name");

        phone = new TextField();
        phone.setPromptText("Phone number");

        email = new TextField();
        email.setPromptText("Email address");

        gender = new ComboBox<>();
        gender.getItems().addAll("Male", "Female", "Other");
        gender.setPromptText("Select gender");
        gender.setMaxWidth(Double.MAX_VALUE);

        dob = new DatePicker();
        dob.setPromptText("Date of birth");
        dob.setMaxWidth(Double.MAX_VALUE);

        save = new Button("Save Patient");
        update = new Button("Update Patient");
        edit = new Button("Edit Selected");
        cancelEdit = new Button("Cancel Edit");

        update.setDisable(true);
        cancelEdit.setDisable(true);
        edit.setDisable(true);

        save.setStyle(
                "-fx-background-color: #163B65;" +
                "-fx-text-fill: white;"
        );

        update.setStyle(
                "-fx-background-color: #15803D;" +
                "-fx-text-fill: white;"
        );

        edit.setStyle(
                "-fx-background-color: #2563EB;" +
                "-fx-text-fill: white;"
        );

        cancelEdit.setStyle(
                "-fx-background-color: #64748B;" +
                "-fx-text-fill: white;"
        );

        HBox formButtons = new HBox(10,
                save, update, cancelEdit
        );

        VBox form = new VBox(10,
                new Label("Register New Patient"),
                new Label("Full Name"), name,
                new Label("Phone"), phone,
                new Label("Email"), email,
                new Label("Gender"), gender,
                new Label("Date of Birth"), dob,
                formButtons
        );

        form.setPadding(new Insets(18));
        form.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10;"
        );

        // SEARCH AREA
        searchField = new TextField();
        searchField.setPromptText(
                "Search by patient ID, name or phone"
        );

        Button search = new Button("Search");
        Button showAll = new Button("Show All");

        HBox searchArea = new HBox(
                10, searchField, search, showAll
        );

        // DELETE AREA
        deleteId = new TextField();
        deleteId.setPromptText("Enter patient ID to delete");

        Button delete = new Button("Delete Patient");

        delete.setStyle(
                "-fx-background-color: #B91C1C;" +
                "-fx-text-fill: white;"
        );

        HBox deleteArea = new HBox(
                10, deleteId, delete
        );

        // PATIENT RECORDS TABLE
        table = new TableView<>();

        table.setItems(patientRecords);

        TableColumn<PatientRecord, String> idColumn =
                createColumn("Patient ID", "id");

        TableColumn<PatientRecord, String> nameColumn =
                createColumn("Full Name", "name");

        TableColumn<PatientRecord, String> phoneColumn =
                createColumn("Phone", "phone");

        TableColumn<PatientRecord, String> emailColumn =
                createColumn("Email", "email");

        TableColumn<PatientRecord, String> genderColumn =
                createColumn("Gender", "gender");

        TableColumn<PatientRecord, String> dobColumn =
                createColumn("Date of Birth", "dob");

        table.getColumns().addAll(
                idColumn,
                nameColumn,
                phoneColumn,
                emailColumn,
                genderColumn,
                dobColumn
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        table.setPlaceholder(
                new Label("No patient records found.")
        );

        table.setPrefHeight(300);

        // ENABLE EDIT BUTTON WHEN A PATIENT IS SELECTED
        table.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {
                    edit.setDisable(newValue == null);
                });

        // REGISTER PATIENT
        save.setOnAction(event -> savePatient());

        // LOAD SELECTED PATIENT INTO FORM
        edit.setOnAction(event -> editSelectedPatient());

        // UPDATE EXISTING PATIENT
        update.setOnAction(event -> updatePatient());

        // CANCEL EDITING
        cancelEdit.setOnAction(event -> resetForm());

        // SEARCH
        search.setOnAction(event ->
                loadPatients(searchField.getText().trim())
        );

        searchField.setOnAction(event ->
                loadPatients(searchField.getText().trim())
        );

        // SHOW ALL
        showAll.setOnAction(event -> {
            searchField.clear();
            loadPatients("");
        });

        // DELETE
        delete.setOnAction(event -> deletePatient());

        // PAGE LAYOUT
        layout.getChildren().addAll(
                heading,
                form,
                new Label("Search Patients"),
                searchArea,
                new Label("Patient Records"),
                edit,
                table,
                new Label("Delete Patient"),
                deleteArea
        );

        VBox.setVgrow(table, Priority.ALWAYS);

        loadPatients("");

        Stage stage = new Stage();

        stage.setTitle("Clinic Care - Patients");
        stage.setScene(new Scene(layout, 1050, 850));
        stage.setMinWidth(750);
        stage.setMinHeight(650);
        stage.show();

        return stage;
    }

    // CREATE TABLE COLUMNS
    private TableColumn<PatientRecord, String> createColumn(
            String title, String field) {

        TableColumn<PatientRecord, String> column =
                new TableColumn<>(title);

        column.setCellValueFactory(cellData -> {

            PatientRecord patient = cellData.getValue();

            String value;

            switch (field) {
                case "id":
                    value = String.valueOf(patient.id);
                    break;

                case "name":
                    value = patient.name;
                    break;

                case "phone":
                    value = patient.phone;
                    break;

                case "email":
                    value = patient.email;
                    break;

                case "gender":
                    value = patient.gender;
                    break;

                case "dob":
                    value = patient.dob;
                    break;

                default:
                    value = "";
            }

            return new ReadOnlyStringWrapper(value);
        });

        return column;
    }

    // SAVE A NEW PATIENT
    private void savePatient() {

        if (name.getText().isBlank()
                || phone.getText().isBlank()) {

            message(
                    "Missing Information",
                    "Patient name and phone number are required."
            );

            return;
        }

        String sql = """
            INSERT INTO patients
            (name, phone, email, gender, date_of_birth)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name.getText().trim());
            ps.setString(2, phone.getText().trim());
            ps.setString(3, email.getText().trim());
            ps.setString(4, gender.getValue());

            ps.setString(5,
                    dob.getValue() == null
                    ? null : dob.getValue().toString()
            );

            ps.executeUpdate();

            message(
                    "Success",
                    "Patient registered successfully!"
            );

            resetForm();
            loadPatients(searchField.getText().trim());

        } catch (SQLException e) {
            message("Saving Failed", e.getMessage());
        }
    }

    // LOAD SELECTED PATIENT DETAILS INTO THE FORM
    private void editSelectedPatient() {

        PatientRecord patient =
                table.getSelectionModel().getSelectedItem();

        if (patient == null) {
            message(
                    "No Selection",
                    "Please select a patient from the table first."
            );
            return;
        }

        editingPatientId = patient.id;

        name.setText(patient.name);
        phone.setText(patient.phone);
        email.setText(patient.email);

        gender.setValue(
                patient.gender.isBlank()
                ? null : patient.gender
        );

        if (patient.dob.isBlank()) {
            dob.setValue(null);
        } else {
            try {
                dob.setValue(LocalDate.parse(patient.dob));
            } catch (Exception e) {
                dob.setValue(null);
            }
        }

        save.setDisable(true);
        update.setDisable(false);
        cancelEdit.setDisable(false);

        message(
                "Edit Patient",
                "You can now change the selected patient's details."
        );
    }

    // UPDATE AN EXISTING PATIENT
    private void updatePatient() {

        if (editingPatientId == -1) {
            message(
                    "No Patient Selected",
                    "Select a patient and click Edit Selected first."
            );
            return;
        }

        if (name.getText().isBlank()
                || phone.getText().isBlank()) {

            message(
                    "Missing Information",
                    "Patient name and phone number are required."
            );

            return;
        }

        String sql = """
            UPDATE patients
            SET name = ?,
                phone = ?,
                email = ?,
                gender = ?,
                date_of_birth = ?
            WHERE patient_id = ?
            """;

        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name.getText().trim());
            ps.setString(2, phone.getText().trim());
            ps.setString(3, email.getText().trim());
            ps.setString(4, gender.getValue());

            ps.setString(5,
                    dob.getValue() == null
                    ? null : dob.getValue().toString()
            );

            ps.setInt(6, editingPatientId);

            int result = ps.executeUpdate();

            if (result > 0) {

                message(
                        "Update Successful",
                        "Patient details updated successfully!"
                );

                resetForm();
                loadPatients(searchField.getText().trim());

            } else {
                message(
                        "Not Found",
                        "The selected patient could not be found."
                );
            }

        } catch (SQLException e) {
            message("Update Failed", e.getMessage());
        }
    }

    // RESET FORM AFTER SAVING OR CANCELLING
    private void resetForm() {

        name.clear();
        phone.clear();
        email.clear();

        gender.setValue(null);
        dob.setValue(null);

        editingPatientId = -1;

        save.setDisable(false);
        update.setDisable(true);
        cancelEdit.setDisable(true);

        table.getSelectionModel().clearSelection();
    }

    // LOAD PATIENT RECORDS FROM DATABASE
    private void loadPatients(String keyword) {

        patientRecords.clear();

        String sql = """
            SELECT * FROM patients
            WHERE CAST(patient_id AS TEXT) LIKE ?
               OR name LIKE ?
               OR phone LIKE ?
            ORDER BY patient_id DESC
            """;

        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            ps.setString(1, search);
            ps.setString(2, search);
            ps.setString(3, search);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    PatientRecord patient = new PatientRecord(
                            rs.getInt("patient_id"),
                            safeValue(rs.getString("name")),
                            safeValue(rs.getString("phone")),
                            safeValue(rs.getString("email")),
                            safeValue(rs.getString("gender")),
                            safeValue(rs.getString("date_of_birth"))
                    );

                    patientRecords.add(patient);
                }
            }

        } catch (SQLException e) {
            message("Database Error", e.getMessage());
        }
    }

    // AVOID DISPLAYING NULL VALUES
    private String safeValue(String value) {
        return value == null ? "" : value;
    }

    // DELETE PATIENT
    private void deletePatient() {

        String id = deleteId.getText().trim();

        if (id.isEmpty()) {
            message(
                    "Missing ID",
                    "Enter the patient ID first."
            );
            return;
        }

        int patientId;

        try {
            patientId = Integer.parseInt(id);
        } catch (NumberFormatException e) {
            message(
                    "Invalid ID",
                    "Patient ID must be a number."
            );
            return;
        }

        Alert confirmation =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Confirm Deletion");
        confirmation.setHeaderText("Delete patient?");
        confirmation.setContentText(
                "This action cannot be undone. Continue?"
        );

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {
            return;
        }

        try (Connection con = Database.connect()) {

            // CHECK WHETHER THE PATIENT HAS APPOINTMENTS
            try (PreparedStatement check = con.prepareStatement(
                    "SELECT COUNT(*) FROM appointments WHERE patient_id = ?")) {

                check.setInt(1, patientId);

                try (ResultSet rs = check.executeQuery()) {

                    if (rs.next() && rs.getInt(1) > 0) {

                        message(
                                "Deletion Not Allowed",
                                "This patient has appointments. "
                                + "Handle those appointments first."
                        );

                        return;
                    }
                }
            }

            // DELETE PATIENT
            try (PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM patients WHERE patient_id = ?")) {

                ps.setInt(1, patientId);

                int deleted = ps.executeUpdate();

                if (deleted > 0) {

                    message(
                            "Success",
                            "Patient deleted successfully."
                    );

                    deleteId.clear();
                    resetForm();

                    loadPatients(searchField.getText().trim());

                } else {
                    message(
                            "Not Found",
                            "No patient has that ID."
                    );
                }
            }

        } catch (SQLException e) {
            message("Deletion Failed", e.getMessage());
        }
    }

    // DISPLAY ALERT MESSAGES
    private void message(String title, String content) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);

        alert.showAndWait();
    }

    // PATIENT RECORD CLASS
    private static class PatientRecord {

        private final int id;
        private final String name;
        private final String phone;
        private final String email;
        private final String gender;
        private final String dob;

        public PatientRecord(
                int id,
                String name,
                String phone,
                String email,
                String gender,
                String dob) {

            this.id = id;
            this.name = name;
            this.phone = phone;
            this.email = email;
            this.gender = gender;
            this.dob = dob;
        }
    }
}
