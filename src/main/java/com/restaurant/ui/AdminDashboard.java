package com.restaurant.ui;

import com.restaurant.entity.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;
import java.util.List;

public class AdminDashboard {

    private TableView<User> table = new TableView<>();
    private TextField searchField = new TextField();

    public void show() {

        Stage stage = new Stage();

        searchField.setPromptText("Search users...");

        Button searchBtn = new Button("Search");
        Button refreshBtn = new Button("Refresh");
        Button deleteBtn = new Button("Delete");
        Button makeAdminBtn = new Button("Make ADMIN");
        Button makeCustomerBtn = new Button("Make CUSTOMER");
        Button makeOwnerBtn = new Button("Make OWNER");

        // 🔘 BUTTON ACTIONS
        searchBtn.setOnAction(e -> searchUsers());
        refreshBtn.setOnAction(e -> loadUsers());
        deleteBtn.setOnAction(e -> deleteUser());
        makeAdminBtn.setOnAction(e -> makeAdmin());
        makeAdminBtn.setOnAction(e -> updateRole("ADMIN"));
        makeCustomerBtn.setOnAction(e -> updateRole("CUSTOMER"));
        makeOwnerBtn.setOnAction(e -> updateRole("RESTAURANT"));

        // 📋 TABLE COLUMNS
        TableColumn<User, String> usernameCol = new TableColumn<>("Username");
        usernameCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getUsername()));

        TableColumn<User, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getEmail()));

        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getRole()));

        roleCol.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String role, boolean empty) {
                super.updateItem(role, empty);

                if (empty || role == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(role);

                    switch (role.toUpperCase()) {
                        case "ADMIN":
                            setStyle("-fx-background-color: #ff4d4d; -fx-text-fill: white;");
                            break;
                        case "CUSTOMER":
                            setStyle("-fx-background-color: #4da6ff; -fx-text-fill: white;");
                            break;
                        case "RESTAURANT":
                            setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
                            break;
                        default:
                            setStyle("");
                    }
                }
            }
        });

        table.getColumns().addAll(usernameCol, emailCol, roleCol);

        // 🔝 TOP BAR (search + refresh)
        HBox topBar = new HBox(10, searchField, searchBtn, refreshBtn);

// 🔘 ACTION BUTTONS
        HBox actionBar = new HBox(10,
                deleteBtn,
                makeAdminBtn,
                makeCustomerBtn,
                makeOwnerBtn
        );

// 🎨 Styling
        topBar.setStyle("-fx-padding: 10;");
        actionBar.setStyle("-fx-padding: 10;");

// 📦 MAIN LAYOUT
        VBox layout = new VBox(15,
                new Label("👨‍💼 Admin Dashboard"),
                topBar,
                table,
                actionBar
        );

        layout.setStyle("""
    -fx-padding: 20;
    -fx-background-color: #f5f5f5;
""");

// 🧾 TABLE STYLE
        table.setStyle("""
    -fx-background-radius: 10;
    -fx-border-radius: 10;
""");

// 🚀 SCENE
        stage.setScene(new Scene(layout, 800, 500));
        stage.setTitle("Admin Dashboard");
        stage.show();

        loadUsers();
    }

    // 📥 LOAD USERS
    private void loadUsers() {
        try {
            HttpClient client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI("http://localhost:8080/auth/users"))
                    .GET()
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            List<User> users = Arrays.asList(
                    new com.fasterxml.jackson.databind.ObjectMapper()
                            .readValue(response.body(), User[].class)
            );

            table.setItems(FXCollections.observableArrayList(users));

        } catch (Exception ex) {
            showAlert("Error loading users");
            ex.printStackTrace();
        }
    }

    // 🔍 SEARCH USERS
    private void searchUsers() {
        try {
            String q = searchField.getText();

            HttpClient client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI("http://localhost:8080/auth/search?q=" + q))
                    .GET()
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            List<User> users = Arrays.asList(
                    new com.fasterxml.jackson.databind.ObjectMapper()
                            .readValue(response.body(), User[].class)
            );

            table.setItems(FXCollections.observableArrayList(users));

        } catch (Exception ex) {
            showAlert("Search failed");
            ex.printStackTrace();
        }
    }

    // ❌ DELETE USER
    private void deleteUser() {
        try {
            User selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showAlert("Please select a user");
                return;
            }

            // CONFIRMATION
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setHeaderText("Delete User");
            confirm.setContentText("Are you sure?");

            var result = confirm.showAndWait();

            if (result.isEmpty() || result.get() != ButtonType.OK) {
                return;
            }

            HttpClient client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI("http://localhost:8080/auth/" + selected.getId()))
                    .DELETE()
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                showAlert("User deleted");
            } else {
                showAlert("Delete failed");
            }

            loadUsers();

        } catch (Exception ex) {
            showAlert("Error deleting user");
            ex.printStackTrace();
        }
    }

    // ⭐ MAKE ADMIN
    private void makeAdmin() {
        try {
            User selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showAlert("Please select a user");
                return;
            }

            HttpClient client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI("http://localhost:8080/auth/make-admin/" + selected.getId()))
                    .PUT(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                showAlert("User is now ADMIN");
            } else {
                showAlert("Operation failed");
            }

            loadUsers();

        } catch (Exception ex) {
            showAlert("Error updating user");
            ex.printStackTrace();
        }
    }

    // 🔔 ALERT HELPER
    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(msg);
        alert.showAndWait();
    }
    private void updateRole(String role) {
        try {
            User selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showAlert("Select a user");
                return;
            }

            // 🚫 Disable if already same role
            if (selected.getRole().equalsIgnoreCase(role)) {
                showAlert("User already has this role");
                return;
            }

            HttpClient client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI("http://localhost:8080/auth/update-role/" + selected.getId() + "?role=" + role))
                    .PUT(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("STATUS: " + response.statusCode());
            System.out.println("BODY: " + response.body());

            if (response.statusCode() == 200) {
                showAlert("Role updated to " + role);
            } else {
                showAlert("Update failed: " + response.statusCode());
            }

            loadUsers();

        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert("Error updating role");
        }
    }
}