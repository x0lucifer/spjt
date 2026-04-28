package com.restaurant.ui;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class CustomerDashboard {

    public void show() {
        Stage stage = new Stage();

        VBox dishesBox = new VBox(10);
        Button loadBtn = new Button("🍽 Load Menu");

        loadBtn.setStyle("-fx-font-size: 14px; -fx-background-color: #ff7f50; -fx-text-fill: white;");

        loadBtn.setOnAction(e -> {
            try {
                HttpClient client = HttpClient.newHttpClient();

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(new URI("http://localhost:8080/dishes"))
                        .GET()
                        .build();

                HttpResponse<String> response =
                        client.send(request, HttpResponse.BodyHandlers.ofString());

                JSONArray array = new JSONArray(response.body());

                dishesBox.getChildren().clear();

                for (int i = 0; i < array.length(); i++) {
                    JSONObject dish = array.getJSONObject(i);

                    VBox card = new VBox(5);

                    Label name = new Label("🍛 " + dish.getString("name"));
                    name.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

                    Label desc = new Label(dish.getString("description"));

                    Label price = new Label("💰 $" + dish.getDouble("price"));

                    Button orderBtn = new Button("Order");

                    card.getChildren().addAll(name, desc, price, orderBtn);

                    card.setStyle("""
                        -fx-padding: 10;
                        -fx-background-color: #f4f4f4;
                        -fx-border-radius: 10;
                        -fx-background-radius: 10;
                    """);

                    dishesBox.getChildren().add(card);
                }

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        VBox root = new VBox(15,
                new Label("🍔 Customer Dashboard"),
                loadBtn,
                dishesBox
        );

        root.setStyle("-fx-padding: 15;");

        stage.setScene(new Scene(root, 450, 500));
        stage.setTitle("Food App");
        stage.show();
    }
}