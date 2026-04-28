package com.restaurant.ui;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class RestaurantDashboard {

    public void show() {
        Stage stage = new Stage();

        TextField name = new TextField();
        name.setPromptText("Dish name");

        TextField desc = new TextField();
        desc.setPromptText("Description");

        TextField price = new TextField();
        price.setPromptText("Price");

        Button addBtn = new Button("Add Dish");
        TextArea output = new TextArea();

        addBtn.setOnAction(e -> {
            try {
                String json = String.format("""
        {
          "name": "%s",
          "description": "%s",
          "price": %s,
          "restaurantName": "MyRestaurant"
        }
        """, name.getText(), desc.getText(), price.getText());

                HttpClient client = HttpClient.newHttpClient();

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(new URI("http://localhost:8080/dishes"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(json))
                        .build();

                HttpResponse<String> response =
                        client.send(request, HttpResponse.BodyHandlers.ofString());

                output.setText(response.body());

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });


        addBtn.setOnAction(e -> {
            try {
                String json = String.format("""
                {
                  "name": "%s",
                  "description": "%s",
                  "price": %s,
                  "restaurantName": "MyRestaurant"
                }
                """, name.getText(), desc.getText(), price.getText());

                HttpClient client = HttpClient.newHttpClient();

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(new URI("http://localhost:8080/dishes"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(json))
                        .build();

                HttpResponse<String> response =
                        client.send(request, HttpResponse.BodyHandlers.ofString());

                output.setText(response.body());

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        VBox root = new VBox(10,
                new Label("Restaurant Dashboard"),
                name,
                desc,
                price,
                addBtn,
                output
        );

        stage.setScene(new Scene(root, 400, 300));
        stage.setTitle("Restaurant Panel");
        stage.show();
    }
}