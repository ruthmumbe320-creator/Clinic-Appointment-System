
package com.clinic.app;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;

import javafx.application.Application;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class Main extends Application {

    private Label patientNumber;
    private Label doctorNumber;
    private Label appointmentNumber;
    private Label todayNumber;
    private Label upcomingNumber;
    private Label completedNumber;

    private PieChart statusChart;
    private BarChart<String, Number> monthlyChart;
    private TableView<RecentAppointment> recentTable;

    @Override
    public void start(Stage stage) {

        Database.initializeDatabase();

        BorderPane mainLayout = new BorderPane();

        // SIDEBAR
        VBox sidebar = new VBox(20);
        sidebar.setPadding(new Insets(25));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #163B65;");

        Label clinicName = new Label("CLINIC CARE");
        clinicName.setTextFill(Color.WHITE);
        clinicName.setFont(Font.font("Arial", 22));

        Label subtitle = new Label("Appointment System");
        subtitle.setTextFill(Color.LIGHTBLUE);

        Button dashboardBtn = createButton("Dashboard");
        Button patientsBtn = createButton("Patients");
        Button doctorsBtn = createButton("Doctors");
        Button appointmentsBtn = createButton("Appointments");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = createButton("Logout");

        sidebar.getChildren().addAll(
                clinicName, subtitle, new Separator(),
                dashboardBtn, patientsBtn, doctorsBtn,
                appointmentsBtn, spacer, logoutBtn
        );

        // DASHBOARD CONTENT
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: #F4F7FB;");

        Label heading = new Label("Dashboard");
        heading.setFont(Font.font("Arial", 28));
        heading.setStyle("-fx-font-weight: bold;");

        Label welcome = new Label(
                "Welcome to Clinic Appointment Management System"
        );
        welcome.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #64748B;"
        );

        Button refreshButton = new Button("Refresh Dashboard");
        refreshButton.setOnAction(e -> refreshDashboard());

        HBox headingArea = new HBox(20, heading, refreshButton);
        headingArea.setAlignment(Pos.CENTER_LEFT);

        // STATISTIC CARDS
        FlowPane cards = new FlowPane();
        cards.setHgap(15);
        cards.setVgap(15);

        VBox patientCard = createCard("Total Patients");
        VBox doctorCard = createCard("Total Doctors");
        VBox appointmentCard = createCard("All Appointments");
        VBox todayCard = createCard("Today's Appointments");
        VBox upcomingCard = createCard("Upcoming Appointments");
        VBox completedCard = createCard("Completed Appointments");

        patientNumber = (Label) patientCard.getChildren().get(1);
        doctorNumber = (Label) doctorCard.getChildren().get(1);
        appointmentNumber = (Label) appointmentCard.getChildren().get(1);
        todayNumber = (Label) todayCard.getChildren().get(1);
        upcomingNumber = (Label) upcomingCard.getChildren().get(1);
        completedNumber = (Label) completedCard.getChildren().get(1);

        cards.getChildren().addAll(
                patientCard, doctorCard, appointmentCard,
                todayCard, upcomingCard, completedCard
        );

        // CLICKABLE CARDS
        patientCard.setOnMouseClicked(e ->
                showRecords("All Registered Patients", """
                    SELECT patient_id AS 'Patient ID',
                           name AS 'Full Name',
                           gender AS 'Gender',
                           phone AS 'Phone Number',
                           email AS 'Email',
                           date_of_birth AS 'Date of Birth'
                    FROM patients
                    ORDER BY name
                    """)
        );

        doctorCard.setOnMouseClicked(e ->
                showRecords("All Registered Doctors", """
                    SELECT doctor_id AS 'Doctor ID',
                           name AS 'Full Name',
                           specialization AS 'Specialization',
                           phone AS 'Phone Number'
                    FROM doctors
                    ORDER BY name
                    """)
        );

        appointmentCard.setOnMouseClicked(e ->
                showRecords("All Appointments", appointmentQuery(""))
        );

        todayCard.setOnMouseClicked(e ->
                showRecords(
                        "Today's Appointments",
                        appointmentQuery(
                                "WHERE a.appointment_date = date('now','localtime')"
                        )
                )
        );

        upcomingCard.setOnMouseClicked(e ->
                showRecords(
                        "Upcoming Appointments",
                        appointmentQuery("""
                            WHERE a.appointment_date >= date('now','localtime')
                            AND COALESCE(a.status,'Scheduled') = 'Scheduled'
                            """)
                )
        );

        completedCard.setOnMouseClicked(e ->
                showRecords(
                        "Completed Appointments",
                        appointmentQuery(
                                "WHERE COALESCE(a.status,'Scheduled') = 'Completed'"
                        )
                )
        );

        // CHARTS
        statusChart = new PieChart();
        statusChart.setTitle("Appointment Status");
        statusChart.setPrefSize(420, 330);

        CategoryAxis monthAxis = new CategoryAxis();
        monthAxis.setLabel("Month");

        NumberAxis numberAxis = new NumberAxis();
        numberAxis.setLabel("Number of Appointments");

        monthlyChart = new BarChart<>(monthAxis, numberAxis);
        monthlyChart.setTitle("Appointments Per Month");
        monthlyChart.setLegendVisible(false);
        monthlyChart.setPrefSize(650, 330);

        HBox chartsArea = new HBox(20, statusChart, monthlyChart);
        chartsArea.setAlignment(Pos.CENTER);

        // RECENT APPOINTMENTS TABLE
        Label recentHeading = new Label("Recent Appointments");
        recentHeading.setFont(Font.font("Arial", 20));

        recentTable = new TableView<>();
        recentTable.setPlaceholder(new Label("No appointments available."));
        recentTable.setPrefHeight(280);

        TableColumn<RecentAppointment, String> patientColumn =
                new TableColumn<>("Patient");
        patientColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getPatient())
        );

        TableColumn<RecentAppointment, String> doctorColumn =
                new TableColumn<>("Doctor");
        doctorColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getDoctor())
        );

        TableColumn<RecentAppointment, String> dateColumn =
                new TableColumn<>("Date");
        dateColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getDate())
        );

        TableColumn<RecentAppointment, String> timeColumn =
                new TableColumn<>("Time");
        timeColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getTime())
        );

        TableColumn<RecentAppointment, String> statusColumn =
                new TableColumn<>("Status");
        statusColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getStatus())
        );

        recentTable.getColumns().addAll(
                patientColumn, doctorColumn, dateColumn,
                timeColumn, statusColumn
        );

        recentTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        // INFORMATION SECTION
        Label sectionHeading = new Label("Clinic Management");
        sectionHeading.setFont(Font.font("Arial", 20));

        Label information = new Label(
                "Use the navigation menu to manage patients, doctors " +
                "and appointments.\n" +
                "Click any statistic card to view its records."
        );
        information.setWrapText(true);

        VBox informationBox = new VBox(15);
        informationBox.setPadding(new Insets(20));
        informationBox.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10;"
        );
        informationBox.getChildren().addAll(sectionHeading, information);

        content.getChildren().addAll(
                headingArea, welcome, cards, chartsArea,
                recentHeading, recentTable, informationBox
        );

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #F4F7FB;");

        mainLayout.setLeft(sidebar);
        mainLayout.setCenter(scrollPane);

        // NAVIGATION
        dashboardBtn.setOnAction(e -> refreshDashboard());

        patientsBtn.setOnAction(e -> {
            Stage page = new PatientsPage().show();
            page.setOnHidden(event -> refreshDashboard());
        });

        doctorsBtn.setOnAction(e -> {
            Stage page = new DoctorsPage().show();
            page.setOnHidden(event -> refreshDashboard());
        });

        appointmentsBtn.setOnAction(e -> {
            Stage page = new AppointmentsPage().show();
            page.setOnHidden(event -> refreshDashboard());
        });

        logoutBtn.setOnAction(e -> {
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Logout");
            confirmation.setHeaderText("Exit Clinic Care?");
            confirmation.setContentText(
                    "Are you sure you want to close the application?"
            );

            if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                    == ButtonType.OK) {
                stage.close();
            }
        });

        refreshDashboard();

        Scene scene = new Scene(mainLayout, 1250, 850);
        stage.setTitle("Clinic Care - Appointment System");
        stage.setMinWidth(950);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();
    }

    // CREATE SIDEBAR BUTTONS
    private Button createButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-padding: 12;"
        );
        return button;
    }

    // CREATE DASHBOARD CARDS
    private VBox createCard(String title) {
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: #64748B;");

        Label numberLabel = new Label("0");
        numberLabel.setFont(Font.font("Arial", 28));
        numberLabel.setStyle(
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #163B65;"
        );

        VBox card = new VBox(15);
        card.setPadding(new Insets(20));
        card.setPrefWidth(220);
        card.setPrefHeight(110);
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10;"
        );

        card.setCursor(Cursor.HAND);

        card.setOnMouseEntered(e ->
                card.setStyle(
                        "-fx-background-color: #E8F1FB;" +
                        "-fx-background-radius: 10;"
                )
        );

        card.setOnMouseExited(e ->
                card.setStyle(
                        "-fx-background-color: white;" +
                        "-fx-background-radius: 10;"
                )
        );

        card.getChildren().addAll(titleLabel, numberLabel);
        return card;
    }

    // COUNT DATABASE RECORDS
    private int getCount(String sql) {
        try (Connection con = Database.connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            System.err.println("Dashboard database error: " + e.getMessage());
        }
        return 0;
    }

    // UPDATE STATISTICS
    private void updateStatistics() {
        patientNumber.setText(String.valueOf(
                getCount("SELECT COUNT(*) FROM patients")
        ));

        doctorNumber.setText(String.valueOf(
                getCount("SELECT COUNT(*) FROM doctors")
        ));

        appointmentNumber.setText(String.valueOf(
                getCount("SELECT COUNT(*) FROM appointments")
        ));

        todayNumber.setText(String.valueOf(getCount("""
                SELECT COUNT(*) FROM appointments
                WHERE appointment_date = date('now','localtime')
                """)));

        upcomingNumber.setText(String.valueOf(getCount("""
                SELECT COUNT(*) FROM appointments
                WHERE appointment_date >= date('now','localtime')
                AND COALESCE(status,'Scheduled') = 'Scheduled'
                """)));

        completedNumber.setText(String.valueOf(getCount("""
                SELECT COUNT(*) FROM appointments
                WHERE COALESCE(status,'Scheduled') = 'Completed'
                """)));
    }

    // REFRESH DASHBOARD
    private void refreshDashboard() {
        updateStatistics();
        loadStatusChart();
        loadMonthlyChart();
        loadRecentAppointments();
    }

    // APPOINTMENT STATUS PIE CHART
    private void loadStatusChart() {
        ObservableList<PieChart.Data> chartData =
                FXCollections.observableArrayList();

        String sql = """
            SELECT COALESCE(status,'Scheduled') AS appointment_status,
                   COUNT(*) AS total
            FROM appointments
            GROUP BY COALESCE(status,'Scheduled')
            """;

        try (Connection con = Database.connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                chartData.add(new PieChart.Data(
                        rs.getString("appointment_status"),
                        rs.getInt("total")
                ));
            }

            statusChart.setData(chartData);

        } catch (Exception e) {
            System.err.println("Could not load records: " + e.getMessage());
        }
    }

    // MONTHLY APPOINTMENT BAR CHART
    private void loadMonthlyChart() {
        ObservableList<String> months =
                FXCollections.observableArrayList();

        for (int i = 1; i <= 12; i++) {
            String monthName = YearMonth.of(
                    LocalDate.now().getYear(), i
            ).getMonth().getDisplayName(
                    TextStyle.SHORT, Locale.ENGLISH
            );
            months.add(monthName);
        }

        CategoryAxis axis = (CategoryAxis) monthlyChart.getXAxis();
        axis.setCategories(months);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Appointments");

        int[] totals = new int[12];

        String sql = """
            SELECT CAST(strftime('%m', appointment_date) AS INTEGER) AS month,
                   COUNT(*) AS total
            FROM appointments
            WHERE strftime('%Y', appointment_date) = ?
            GROUP BY strftime('%m', appointment_date)
            """;

        try (Connection con = Database.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, String.valueOf(LocalDate.now().getYear()));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int month = rs.getInt("month");
                    if (month >= 1 && month <= 12) {
                        totals[month - 1] = rs.getInt("total");
                    }
                }
            }

            for (int i = 0; i < 12; i++) {
                series.getData().add(new XYChart.Data<>(
                        months.get(i), totals[i]
                ));
            }

            monthlyChart.getData().clear();
            monthlyChart.getData().add(series);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // RECENT APPOINTMENTS
    private void loadRecentAppointments() {
        ObservableList<RecentAppointment> data =
                FXCollections.observableArrayList();

        String sql = """
            SELECT p.name AS patient,
                   d.name AS doctor,
                   a.appointment_date,
                   a.appointment_time,
                   COALESCE(a.status,'Scheduled') AS status
            FROM appointments a
            JOIN patients p ON a.patient_id = p.patient_id
            JOIN doctors d ON a.doctor_id = d.doctor_id
            ORDER BY a.appointment_date DESC,
                     a.appointment_time DESC
            LIMIT 10
            """;

        try (Connection con = Database.connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                data.add(new RecentAppointment(
                        rs.getString("patient"),
                        rs.getString("doctor"),
                        rs.getString("appointment_date"),
                        rs.getString("appointment_time"),
                        rs.getString("status")
                ));
            }

            recentTable.setItems(data);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // COMMON APPOINTMENT QUERY
    private String appointmentQuery(String condition) {
        return """
            SELECT a.appointment_id AS 'Appointment ID',
                   p.name AS 'Patient',
                   d.name AS 'Doctor',
                   d.specialization AS 'Specialization',
                   a.appointment_date AS 'Date',
                   a.appointment_time AS 'Time',
                   a.reason AS 'Reason',
                   COALESCE(a.status,'Scheduled') AS 'Status'
            FROM appointments a
            JOIN patients p ON a.patient_id = p.patient_id
            JOIN doctors d ON a.doctor_id = d.doctor_id
            """ + condition + """
            ORDER BY a.appointment_date, a.appointment_time
            """;
    }

    // DISPLAY DATABASE RECORDS
    private void showRecords(String windowTitle, String sql) {
        Stage recordsStage = new Stage();

        Label heading = new Label(windowTitle);
        heading.setFont(Font.font("Arial", 22));
        heading.setStyle("-fx-font-weight: bold;");

        TableView<ObservableList<String>> table = new TableView<>();
        table.setPlaceholder(new Label("No records found in the database."));

        ObservableList<ObservableList<String>> data =
                FXCollections.observableArrayList();

        try (Connection con = Database.connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            ResultSetMetaData metadata = rs.getMetaData();
            int columnCount = metadata.getColumnCount();

            for (int i = 1; i <= columnCount; i++) {
                final int columnIndex = i - 1;

                TableColumn<ObservableList<String>, String> column =
                        new TableColumn<>(metadata.getColumnLabel(i));

                column.setCellValueFactory(cellData ->
                        new ReadOnlyStringWrapper(
                                cellData.getValue().get(columnIndex)
                        )
                );

                column.setPrefWidth(140);
                table.getColumns().add(column);
            }

            while (rs.next()) {
                ObservableList<String> row =
                        FXCollections.observableArrayList();

                for (int i = 1; i <= columnCount; i++) {
                    String value = rs.getString(i);

                    if (value == null || value.isBlank()) {
                        value = "-";
                    }

                    row.add(value);
                }

                data.add(row);
            }

            table.setItems(data);

        } catch (Exception e) {
            System.err.println("Could not load records: " + e.getMessage());

            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Database Error");
            error.setHeaderText("Could not load records");
            error.setContentText(e.getMessage());
            error.showAndWait();
            return;
        }

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );
        table.setPrefHeight(500);

        Button closeButton = new Button("Close");
        closeButton.setStyle(
                "-fx-background-color: #163B65;" +
                "-fx-text-fill: white;" +
                "-fx-padding: 10 25;"
        );
        closeButton.setOnAction(e -> recordsStage.close());

        HBox buttonBox = new HBox(closeButton);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        VBox layout = new VBox(20);
        layout.setPadding(new Insets(25));
        layout.setStyle("-fx-background-color: #F4F7FB;");
        layout.getChildren().addAll(heading, table, buttonBox);

        VBox.setVgrow(table, Priority.ALWAYS);

        Scene scene = new Scene(layout, 1000, 600);

        recordsStage.setTitle(windowTitle);
        recordsStage.setMinWidth(750);
        recordsStage.setMinHeight(450);
        recordsStage.setScene(scene);
        recordsStage.show();
    }

    // RECENT APPOINTMENT DATA CLASS
    public static class RecentAppointment {
        private final String patient;
        private final String doctor;
        private final String date;
        private final String time;
        private final String status;

        public RecentAppointment(
                String patient,
                String doctor,
                String date,
                String time,
                String status) {
            this.patient = patient;
            this.doctor = doctor;
            this.date = date;
            this.time = time;
            this.status = status;
        }

        public String getPatient() {
            return patient;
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

        public String getStatus() {
            return status;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
