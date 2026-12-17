
package com.clinic.app;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class MainUpdated extends Application {

    @Override
    public void start(Stage stage) {

        // Initialize our database
        Database.initializeDatabase();

        // Main dashboard container
        BorderPane mainLayout = new BorderPane();

        // Create sidebar
        VBox sidebar = new VBox(20);
        sidebar.setPadding(new Insets(25));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #163B65;");

        // Clinic name
        Label clinicName = new Label("CLINIC CARE");
        clinicName.setTextFill(Color.WHITE);
        clinicName.setFont(Font.font("Arial", 22));

        Label subtitle = new Label("Appointment System");
        subtitle.setTextFill(Color.LIGHTBLUE);

        // Navigation buttons
        Button dashboardBtn = createButton("Dashboard");
        Button patientsBtn = createButton("Patients");
        patientsBtn.setOnAction(event -> {
    PatientsPage patientsPage = new PatientsPage();
    patientsPage.show();
});
        Button doctorsBtn = createButton("Doctors");
        Button appointmentsBtn = createButton("Appointments");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = createButton("Logout");

        sidebar.getChildren().addAll(
                clinicName,
                subtitle,
                new Separator(),
                dashboardBtn,
                patientsBtn,
                doctorsBtn,
                appointmentsBtn,
                spacer,
                logoutBtn
        );

        // Main content area
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: #F4F7FB;");

        // Dashboard heading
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

        // Statistics cards
        HBox cards = new HBox(20);

        VBox patientCard = createCard("Total Patients", "0");
        VBox doctorCard = createCard("Total Doctors", "0");
        VBox appointmentCard = createCard("Appointments", "0");

        cards.getChildren().addAll(
                patientCard,
                doctorCard,
                appointmentCard
        );

        // Recent appointments section
        Label recentHeading = new Label("Recent Appointments");
        recentHeading.setFont(Font.font("Arial", 20));

        Label emptyMessage = new Label(
                "No appointments available yet."
        );

        VBox recentBox = new VBox(15);
        recentBox.setPadding(new Insets(20));
        recentBox.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10;"
        );

        recentBox.getChildren().addAll(
                recentHeading,
                emptyMessage
        );

        content.getChildren().addAll(
                heading,
                welcome,
                cards,
                recentBox
        );

        // Combine sidebar and content
        mainLayout.setLeft(sidebar);
        mainLayout.setCenter(content);

        // Create scene
        Scene scene = new Scene(mainLayout, 1050, 650);

        stage.setTitle("Clinic Care - Appointment System");
        stage.setMinWidth(850);
        stage.setMinHeight(550);
        stage.setScene(scene);
        stage.show();
    }

    // Create navigation buttons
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

    // Create dashboard statistic cards
    private VBox createCard(String title, String number) {

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: #64748B;");

        Label numberLabel = new Label(number);
        numberLabel.setFont(Font.font("Arial", 28));
        numberLabel.setStyle(
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #163B65;"
        );

        VBox card = new VBox(15);
        card.setPadding(new Insets(20));
        card.setPrefWidth(220);
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10;"
        );

        card.getChildren().addAll(titleLabel, numberLabel);

        return card;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
