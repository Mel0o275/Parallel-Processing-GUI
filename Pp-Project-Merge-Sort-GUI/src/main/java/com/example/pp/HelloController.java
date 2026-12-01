package com.example.pp;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.event.ActionEvent;
import javafx.stage.Stage;
import javafx.scene.control.Alert;

import java.io.IOException;

public class HelloController {

    @FXML
    private void openVisualizer(ActionEvent event) {

        openPage(event, "visualizer-view.fxml",
                "Merge Sort Studio - Visualizer");
    }

    @FXML
    private void openBenchmark(ActionEvent event) {

        openPage(event, "benchmark-view.fxml",
                "Merge Sort Studio - Benchmark");
    }

    @FXML
    private void openObjectSorting(ActionEvent event) {

        openPage(event, "object-sorting-view.fxml",
                "Merge Sort Studio - Custom Objects");
    }

    private void openPage(ActionEvent event, String fileName, String title) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    HelloApplication.class.getResource(fileName)
            );

            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            Scene scene = new Scene(root, 1100, 700);

            stage.setScene(scene);
            stage.setTitle(title);

        } catch (IOException | NullPointerException e) {
            e.printStackTrace();
            showError("Could not open the requested page.");
        }
    }

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(message);
        alert.showAndWait();
    }
}