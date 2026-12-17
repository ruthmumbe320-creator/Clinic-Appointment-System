
package com.clinic.app;

import java.sql.*;
import java.time.LocalDate;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class AppointmentsPage {

    private ComboBox<Patient> patientBox;
    private ComboBox<Doctor> doctorBox;
    private ComboBox<String> statusBox;

    private DatePicker date;
    private TextField time;
    private TextField reason;
    private TextField searchField;
    private TextField deleteId;

    private Button book;
    private Button update;
    private Button cancelEdit;

    private TableView<AppointmentRecord> table;

    private ObservableList<AppointmentRecord> appointmentRecords =
            FXCollections.observableArrayList();

    private int selectedAppointmentId = -1;

    // PATIENT CLASS
    private static class Patient {

        private final int id;
        private final String name;

        public Patient(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return id + " - " + name;
        }
    }

    // DOCTOR CLASS
    private static class Doctor {

        private final int id;
        private final String name;
        private final String specialization;

        public Doctor(int id, String name, String specialization) {
            this.id = id;
            this.name = name;
            this.specialization = specialization;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return name + " - " + specialization;
        }
    }

    // MAIN WINDOW
    public Stage show() {

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(25));
        layout.setStyle("-fx-background-color: #F4F7FB;");

        Label heading = new Label("Appointment Management");
        heading.setStyle(
                "-fx-font-size: 26px; -fx-font-weight: bold;"
        );

        // PATIENT DROPDOWN
        patientBox = new ComboBox<>();
        patientBox.setPromptText("Select patient");
        patientBox.setMaxWidth(Double.MAX_VALUE);

        // DOCTOR DROPDOWN
        doctorBox = new ComboBox<>();
        doctorBox.setPromptText("Select doctor");
        doctorBox.setMaxWidth(Double.MAX_VALUE);

        // DATE
        date = new DatePicker();
        date.setPromptText("Appointment date");
        date.setMaxWidth(Double.MAX_VALUE);

        // TIME
        time = new TextField();
        time.setPromptText("Time, e.g. 10:30 AM");

        // REASON
        reason = new TextField();
        reason.setPromptText("Reason for appointment");

        // STATUS
        statusBox = new ComboBox<>();
        statusBox.getItems().addAll(
                "Scheduled",
                "Completed",
                "Cancelled"
        );
        statusBox.setValue("Scheduled");
        statusBox.setMaxWidth(Double.MAX_VALUE);

        // FORM BUTTONS
        book = new Button("Book Appointment");
        update = new Button("Update Appointment");
        cancelEdit = new Button("Cancel Edit");

        update.setDisable(true);
        cancelEdit.setDisable(true);

        HBox formButtons = new HBox(10, book, update, cancelEdit);

        VBox form = new VBox(10,
                new Label("Book / Edit Appointment"),
                new Label("Patient"),
                patientBox,
                new Label("Doctor"),
                doctorBox,
                new Label("Appointment Date"),
                date,
                new Label("Appointment Time"),
                time,
                new Label("Reason for Appointment"),
                reason,
                new Label("Appointment Status"),
                statusBox,
                formButtons
        );

        form.setPadding(new Insets(18));
        form.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 10;"
        );

        // SEARCH
        searchField = new TextField();
        searchField.setPromptText(
                "Search by ID, patient, doctor, date or status"
        );

        Button search = new Button("Search");
        Button showAll = new Button("Show All");
        Button edit = new Button("Edit Selected");

        HBox searchArea = new HBox(
                10, searchField, search, showAll, edit
        );

        // APPOINTMENT TABLE
        table = new TableView<>();
        table.setItems(appointmentRecords);
        table.setPlaceholder(new Label("No appointments found."));
        table.setPrefHeight(350);
        table.setMinHeight(250);

        TableColumn<AppointmentRecord, Integer> idColumn =
                new TableColumn<>("ID");

        idColumn.setCellValueFactory(data ->
                new SimpleIntegerProperty(
                        data.getValue().getId()
                ).asObject()
        );

        TableColumn<AppointmentRecord, String> patientColumn =
                new TableColumn<>("Patient");

        patientColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getPatient()
                )
        );

        TableColumn<AppointmentRecord, String> doctorColumn =
                new TableColumn<>("Doctor");

        doctorColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getDoctor()
                )
        );

        TableColumn<AppointmentRecord, String> dateColumn =
                new TableColumn<>("Date");

        dateColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getDate()
                )
        );

        TableColumn<AppointmentRecord, String> timeColumn =
                new TableColumn<>("Time");

        timeColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getTime()
                )
        );

        TableColumn<AppointmentRecord, String> reasonColumn =
                new TableColumn<>("Reason");

        reasonColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getReason()
                )
        );

        TableColumn<AppointmentRecord, String> statusColumn =
                new TableColumn<>("Status");

        statusColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getStatus()
                )
        );

        table.getColumns().addAll(
                idColumn,
                patientColumn,
                doctorColumn,
                dateColumn,
                timeColumn,
                reasonColumn,
                statusColumn
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        // DOUBLE CLICK TO EDIT
        table.setRowFactory(tv -> {

            TableRow<AppointmentRecord> row =
                    new TableRow<>();

            row.setOnMouseClicked(event -> {

                if (event.getClickCount() == 2
                        && !row.isEmpty()) {

                    editSelectedAppointment();
                }
            });

            return row;
        });

        // DELETE SECTION
        deleteId = new TextField();
        deleteId.setPromptText("Enter appointment ID to delete");

        Button delete = new Button("Delete Appointment");

        delete.setStyle(
                "-fx-background-color: #B91C1C;"
                + "-fx-text-fill: white;"
        );

        HBox deleteArea = new HBox(10, deleteId, delete);

        // LOAD DATABASE INFORMATION
        loadPatients();
        loadDoctors();

        // BUTTON ACTIONS
        book.setOnAction(event -> bookAppointment());

        update.setOnAction(event -> updateAppointment());

        cancelEdit.setOnAction(event -> resetForm());

        edit.setOnAction(event -> editSelectedAppointment());

        search.setOnAction(event ->
                loadAppointments(searchField.getText().trim())
        );

        searchField.setOnAction(event ->
                loadAppointments(searchField.getText().trim())
        );

        showAll.setOnAction(event -> {
            searchField.clear();
            loadAppointments("");
        });

        delete.setOnAction(event -> deleteAppointment());

        // PAGE CONTENT
        layout.getChildren().addAll(
                heading,
                form,
                new Label("Search Appointments"),
                searchArea,
                new Label("Appointment Records"),
                table,
                new Label("Delete Appointment"),
                deleteArea
        );

        // LOAD APPOINTMENTS
        loadAppointments("");

        // SCROLLABLE PAGE
        ScrollPane scrollPane = new ScrollPane(layout);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);
        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );
        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );
        scrollPane.setStyle("-fx-background: #F4F7FB;");

        Stage stage = new Stage();
        stage.setTitle("Clinic Care - Appointments");
        stage.setScene(new Scene(scrollPane, 1100, 800));
        stage.setMinWidth(850);
        stage.setMinHeight(600);
        stage.show();

        return stage;
    }

    // LOAD PATIENTS
    private void loadPatients() {

        patientBox.getItems().clear();

        String sql =
                "SELECT patient_id, name FROM patients ORDER BY name";

        try (Connection con = Database.connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                patientBox.getItems().add(
                        new Patient(
                                rs.getInt("patient_id"),
                                rs.getString("name")
                        )
                );
            }

        } catch (SQLException e) {
            message("Database Error", e.getMessage());
        }
    }

    // LOAD DOCTORS
    private void loadDoctors() {

        doctorBox.getItems().clear();

        String sql = """
            SELECT doctor_id, name, specialization
            FROM doctors
            ORDER BY name
            """;

        try (Connection con = Database.connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                doctorBox.getItems().add(
                        new Doctor(
                                rs.getInt("doctor_id"),
                                rs.getString("name"),
                                rs.getString("specialization")
                        )
                );
            }

        } catch (SQLException e) {
            message("Database Error", e.getMessage());
        }
    }

    // VALIDATE FORM
    private boolean validateForm() {

        if (patientBox.getValue() == null
                || doctorBox.getValue() == null
                || date.getValue() == null
                || time.getText().isBlank()
                || statusBox.getValue() == null) {

            message(
                    "Missing Information",
                    "Select a patient, doctor, date, time and status."
            );

            return false;
        }

        return true;
    }

    // BOOK APPOINTMENT
    private void bookAppointment() {

        if (!validateForm()) {
            return;
        }

        int patientId = patientBox.getValue().getId();
        int doctorId = doctorBox.getValue().getId();

        String appointmentDate = date.getValue().toString();
        String appointmentTime = time.getText().trim();
        String appointmentStatus = statusBox.getValue();

        try (Connection con = Database.connect()) {

            if ("Scheduled".equals(appointmentStatus)
                    && hasConflict(
                            con,
                            patientId,
                            doctorId,
                            appointmentDate,
                            appointmentTime,
                            -1)) {

                showConflictWarning(
                        appointmentDate,
                        appointmentTime
                );

                return;
            }

            // IMPORTANT: SAVE THE SELECTED STATUS
            String sql = """
                INSERT INTO appointments
                (patient_id, doctor_id, appointment_date,
                 appointment_time, reason, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, patientId);
                ps.setInt(2, doctorId);
                ps.setString(3, appointmentDate);
                ps.setString(4, appointmentTime);
                ps.setString(5, reason.getText().trim());
                ps.setString(6, appointmentStatus);

                ps.executeUpdate();
            }

            message(
                    "Success",
                    "Appointment booked successfully as "
                    + appointmentStatus + "!"
            );

            resetForm();
            loadAppointments(searchField.getText().trim());

        } catch (SQLException e) {
            message("Booking Failed", e.getMessage());
        }
    }

    // CHECK APPOINTMENT CONFLICTS
    private boolean hasConflict(
            Connection con,
            int patientId,
            int doctorId,
            String appointmentDate,
            String appointmentTime,
            int excludedAppointmentId) throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM appointments
            WHERE appointment_date = ?
              AND TRIM(appointment_time) = TRIM(?)
              AND (doctor_id = ? OR patient_id = ?)
              AND COALESCE(status, 'Scheduled') = 'Scheduled'
              AND appointment_id <> ?
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, appointmentDate);
            ps.setString(2, appointmentTime);
            ps.setInt(3, doctorId);
            ps.setInt(4, patientId);
            ps.setInt(5, excludedAppointmentId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    // CONFLICT WARNING
    private void showConflictWarning(
            String appointmentDate,
            String appointmentTime) {

        Alert warning = new Alert(Alert.AlertType.WARNING);

        warning.setTitle("Appointment Conflict");
        warning.setHeaderText("Time slot unavailable");

        warning.setContentText(
                "This patient or doctor already has a scheduled "
                + "appointment on " + appointmentDate
                + " at " + appointmentTime
                + ". Please choose another time."
        );

        warning.showAndWait();
    }

    // EDIT SELECTED APPOINTMENT
    private void editSelectedAppointment() {

        AppointmentRecord selected =
                table.getSelectionModel().getSelectedItem();

        if (selected == null) {

            message(
                    "No Selection",
                    "Select an appointment from the table first."
            );

            return;
        }

        selectedAppointmentId = selected.getId();

        // SELECT PATIENT
        for (Patient patient : patientBox.getItems()) {

            if (patient.getId() == selected.getPatientId()) {
                patientBox.setValue(patient);
                break;
            }
        }

        // SELECT DOCTOR
        for (Doctor doctor : doctorBox.getItems()) {

            if (doctor.getId() == selected.getDoctorId()) {
                doctorBox.setValue(doctor);
                break;
            }
        }

        date.setValue(LocalDate.parse(selected.getDate()));
        time.setText(selected.getTime());
        reason.setText(selected.getReason());
        statusBox.setValue(selected.getStatus());

        book.setDisable(true);
        update.setDisable(false);
        cancelEdit.setDisable(false);

        message(
                "Edit Mode",
                "You are now editing appointment ID "
                + selectedAppointmentId + "."
        );
    }

    // UPDATE APPOINTMENT
    private void updateAppointment() {

        if (selectedAppointmentId == -1) {

            message(
                    "No Appointment Selected",
                    "Select an appointment and click Edit Selected."
            );

            return;
        }

        if (!validateForm()) {
            return;
        }

        int patientId = patientBox.getValue().getId();
        int doctorId = doctorBox.getValue().getId();

        String appointmentDate = date.getValue().toString();
        String appointmentTime = time.getText().trim();
        String appointmentStatus = statusBox.getValue();

        try (Connection con = Database.connect()) {

            if ("Scheduled".equals(appointmentStatus)
                    && hasConflict(
                            con,
                            patientId,
                            doctorId,
                            appointmentDate,
                            appointmentTime,
                            selectedAppointmentId)) {

                showConflictWarning(
                        appointmentDate,
                        appointmentTime
                );

                return;
            }

            String sql = """
                UPDATE appointments
                SET patient_id = ?,
                    doctor_id = ?,
                    appointment_date = ?,
                    appointment_time = ?,
                    reason = ?,
                    status = ?
                WHERE appointment_id = ?
                """;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, patientId);
                ps.setInt(2, doctorId);
                ps.setString(3, appointmentDate);
                ps.setString(4, appointmentTime);
                ps.setString(5, reason.getText().trim());
                ps.setString(6, appointmentStatus);
                ps.setInt(7, selectedAppointmentId);

                int updated = ps.executeUpdate();

                if (updated > 0) {

                    message(
                            "Success",
                            "Appointment updated successfully!\n"
                            + "New status: " + appointmentStatus
                    );

                    resetForm();
                    loadAppointments(searchField.getText().trim());

                } else {

                    message(
                            "Not Found",
                            "The selected appointment could not be found."
                    );
                }
            }

        } catch (SQLException e) {
            message("Update Failed", e.getMessage());
        }
    }

    // RESET FORM
    private void resetForm() {

        patientBox.setValue(null);
        doctorBox.setValue(null);
        date.setValue(null);
        time.clear();
        reason.clear();
        statusBox.setValue("Scheduled");

        selectedAppointmentId = -1;

        book.setDisable(false);
        update.setDisable(true);
        cancelEdit.setDisable(true);

        table.getSelectionModel().clearSelection();
    }

    // LOAD AND SEARCH APPOINTMENTS
    private void loadAppointments(String keyword) {

        appointmentRecords.clear();

        String sql = """
            SELECT a.appointment_id,
                   a.patient_id,
                   p.name AS patient,
                   a.doctor_id,
                   d.name AS doctor,
                   d.specialization,
                   a.appointment_date,
                   a.appointment_time,
                   a.reason,
                   COALESCE(a.status, 'Scheduled') AS status
            FROM appointments a
            JOIN patients p
                ON a.patient_id = p.patient_id
            JOIN doctors d
                ON a.doctor_id = d.doctor_id
            WHERE CAST(a.appointment_id AS TEXT) LIKE ?
               OR p.name LIKE ?
               OR d.name LIKE ?
               OR d.specialization LIKE ?
               OR a.appointment_date LIKE ?
               OR a.appointment_time LIKE ?
               OR COALESCE(a.status, 'Scheduled') LIKE ?
            ORDER BY a.appointment_id DESC
            """;

        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            for (int i = 1; i <= 7; i++) {
                ps.setString(i, search);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    appointmentRecords.add(
                            new AppointmentRecord(
                                    rs.getInt("appointment_id"),
                                    rs.getInt("patient_id"),
                                    rs.getString("patient"),
                                    rs.getInt("doctor_id"),
                                    rs.getString("doctor")
                                            + " - "
                                            + rs.getString("specialization"),
                                    rs.getString("appointment_date"),
                                    rs.getString("appointment_time"),
                                    rs.getString("reason"),
                                    rs.getString("status")
                            )
                    );
                }
            }

        } catch (SQLException e) {
            message("Database Error", e.getMessage());
        }
    }

    // DELETE APPOINTMENT
    private void deleteAppointment() {

        String id = deleteId.getText().trim();

        if (id.isEmpty()) {

            message("Missing ID", "Enter the appointment ID first.");
            return;
        }

        int appointmentId;

        try {
            appointmentId = Integer.parseInt(id);

        } catch (NumberFormatException e) {

            message("Invalid ID", "Appointment ID must be a number.");
            return;
        }

        Alert confirmation =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Confirm Deletion");
        confirmation.setHeaderText("Delete appointment?");
        confirmation.setContentText(
                "This action cannot be undone. Continue?"
        );

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {
            return;
        }

        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM appointments WHERE appointment_id = ?")) {

            ps.setInt(1, appointmentId);

            int deleted = ps.executeUpdate();

            if (deleted > 0) {

                message(
                        "Success",
                        "Appointment deleted successfully."
                );

                if (selectedAppointmentId == appointmentId) {
                    resetForm();
                }

            } else {

                message("Not Found", "No appointment has that ID.");
            }

            deleteId.clear();
            loadAppointments(searchField.getText().trim());

        } catch (SQLException e) {
            message("Deletion Failed", e.getMessage());
        }
    }

    // DISPLAY ALERTS
    private void message(String title, String content) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);

        alert.showAndWait();
    }

    // APPOINTMENT RECORD CLASS
    public static class AppointmentRecord {

        private final int id;
        private final int patientId;
        private final String patient;
        private final int doctorId;
        private final String doctor;
        private final String date;
        private final String time;
        private final String reason;
        private final String status;

        public AppointmentRecord(
                int id,
                int patientId,
                String patient,
                int doctorId,
                String doctor,
                String date,
                String time,
                String reason,
                String status) {

            this.id = id;
            this.patientId = patientId;
            this.patient = patient;
            this.doctorId = doctorId;
            this.doctor = doctor;
            this.date = date;
            this.time = time;
            this.reason = reason == null ? "" : reason;
            this.status = status == null ? "Scheduled" : status;
        }

        public int getId() {
            return id;
        }

        public int getPatientId() {
            return patientId;
        }

        public String getPatient() {
            return patient;
        }

        public int getDoctorId() {
            return doctorId;
        }

        public String getDoctor() {
            return doctor;
        }

        public String getDate() {
            return date;
        }

        public String getTime() {
            return time;
        }

        public String getReason() {
            return reason;
        }

        public String getStatus() {
            return status;
        }
    }
}
