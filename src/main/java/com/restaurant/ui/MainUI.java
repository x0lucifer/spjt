package com.restaurant.ui;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.restaurant.entity.User;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class MainUI extends Application {

    @Override
    public void start(Stage stage) {

        // Inputs
        TextField username = new TextField();
        username.setPromptText("Username");

        PasswordField password = new PasswordField();
        password.setPromptText("Password");

        // Buttons
        Button loginBtn = new Button("Login");
        Button registerAdminBtn = new Button("Register Admin");
        Button registerRestaurantBtn = new Button("Register Restaurant");

        // 🔐 LOGIN
        loginBtn.setOnAction(e -> {
            try {
                String json = String.format(
                        "{ \"username\": \"%s\", \"password\": \"%s\" }",
                        username.getText(), password.getText()
                );

                HttpClient client = HttpClient.newHttpClient();

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(new URI("http://localhost:8080/auth/login"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(json))
                        .build();

                HttpResponse<String> response =
                        client.send(request, HttpResponse.BodyHandlers.ofString());

                String responseBody = response.body();

                ObjectMapper mapper = new ObjectMapper();
                User user = mapper.readValue(responseBody, User.class);

                if (user.getRole().equalsIgnoreCase("ADMIN")) {
                    new AdminDashboard().show();
                } else if (user.getRole().equalsIgnoreCase("RESTAURANT")) {
                    new RestaurantDashboard().show();
                } else {
                    showAlert("Use web for Customer / Driver");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert("Login failed");
            }
        });

        // 📝 REGISTER ADMIN
        registerAdminBtn.setOnAction(e -> {
            registerUser(username.getText(), password.getText(), "ADMIN");
        });

        // 📝 REGISTER RESTAURANT
        registerRestaurantBtn.setOnAction(e -> {
            registerUser(username.getText(), password.getText(), "RESTAURANT");
        });

        // Layout
        VBox form = new VBox(15);

        Label title = new Label("VGTU Restaurant");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        username.setPrefWidth(250);
        password.setPrefWidth(250);

        loginBtn.setPrefWidth(250);
        registerAdminBtn.setPrefWidth(250);
        registerRestaurantBtn.setPrefWidth(250);


        // Button styles
        loginBtn.setStyle("-fx-background-color: #ff7f50; -fx-text-fill: white;");
        registerAdminBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        registerRestaurantBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white;");

        form.getChildren().addAll(
                title,
                username,
                password,
                loginBtn,
                registerAdminBtn,
                registerRestaurantBtn
        );

        VBox root = new VBox(form);
        root.setStyle("""
            -fx-alignment: center;
            -fx-background-color: #f8f8f8;
            -fx-padding: 40;
        """);

        stage.setScene(new Scene(root, 500, 400));
        stage.setTitle("Restaurant System");
        stage.show();
    }

    // 🔧 REGISTER FUNCTION
    private void registerUser(String username, String password, String role) {
        try {
            String json = String.format(
                    "{ \"username\": \"%s\", \"password\": \"%s\", \"email\": \"test@test.com\", \"firstName\": \"Test\", \"lastName\": \"User\", \"address\": \"Somewhere\", \"role\": \"%s\" }",
                    username, password, role
            );

            HttpClient client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI("http://localhost:8080/auth/register"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            client.send(request, HttpResponse.BodyHandlers.ofString());

            showAlert(role + " registered!");

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // 🔔 ALERT
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Info");
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch();
    }
}