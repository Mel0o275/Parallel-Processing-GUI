package com.example.pp;

import Algorithms.VisualizingMergeSort;
import Utils.ArrayGenerator;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class VisualizerController {

    @FXML
    private TextField sizeField;

    @FXML
    private TextField customArrayField;

    @FXML
    private ComboBox<String> inputTypeCombo;

    @FXML
    private HBox customInputBox;

    @FXML
    private Pane arrayPane;

    @FXML
    private Slider speedSlider;

    @FXML
    private Label comparisonCountLabel;

    private int[] originalArray;

    private List<VisualizingMergeSort.SortStep> steps;

    private Timeline timeline;

    private int stepIndex = 0;

    @FXML
    private void initialize() {

        inputTypeCombo.getItems().setAll(
                "Random",
                "Custom",
                "Sorted",
                "Reverse Sorted",
                "Nearly Sorted"
        );

        inputTypeCombo.setValue("Random");

        customInputBox.setVisible(false);
        customInputBox.setManaged(false);

        comparisonCountLabel.setText("Comparisons: 0");

        speedSlider.valueProperty().addListener(
                (observable, oldValue, newValue) -> {

                    if (timeline != null) {
                        timeline.setRate(
                                newValue.doubleValue() / 5.0
                        );
                    }
                }
        );
    }

    @FXML
    private void handleInputTypeChange() {

        boolean isCustom =
                "Custom".equals(inputTypeCombo.getValue());

        customInputBox.setVisible(isCustom);
        customInputBox.setManaged(isCustom);
    }

    @FXML
    private void generateArray() {

        try {

            String selectedType = inputTypeCombo.getValue();

            int[] newArray;

            if ("Custom".equals(selectedType)) {

                newArray = generateCustomArray();

            } else {

                int size = Integer.parseInt(sizeField.getText());

                if (size < 2 || size > 200) {
                    showError("Please enter a size between 2 and 200.");
                    return;
                }

                switch (selectedType) {

                    case "Sorted":
                        newArray = generateSortedArray(size);
                        break;

                    case "Reverse Sorted":
                        newArray = generateReverseArray(size);
                        break;

                    case "Nearly Sorted":
                        newArray = generateNearlySortedArray(size);
                        break;

                    default:
                        newArray = ArrayGenerator.generateRandomArray(size);
                        break;
                }
            }

            if (newArray == null) {
                return;
            }

            if (timeline != null) {
                timeline.stop();
            }

            originalArray = newArray;

            steps = null;
            stepIndex = 0;

            comparisonCountLabel.setText("Comparisons: 0");

            drawArray(originalArray, -1, -1, -1, "NORMAL");

        } catch (NumberFormatException e) {

            showError("Please enter a valid array size.");
        }
    }

    private int[] generateCustomArray() {

        String input = customArrayField.getText().trim();

        if (input.isEmpty()) {
            showError("Please enter some numbers.");
            return null;
        }

        String[] values = input.split(",", -1);

        if (values.length < 2 || values.length > 200) {
            showError("Please enter between 2 and 200 numbers.");
            return null;
        }

        int[] array = new int[values.length];

        try {

            for (int i = 0; i < values.length; i++) {

                if (values[i].trim().isEmpty()) {
                    showError("Please check the numbers format.");
                    return null;
                }

                array[i] = Integer.parseInt(values[i].trim());
            }

        } catch (NumberFormatException e) {

            showError(
                    "Invalid input. Enter integers separated by commas."
            );

            return null;
        }

        return array;
    }

    private int[] generateSortedArray(int size) {

        int[] array = new int[size];

        for (int i = 0; i < size; i++) {
            array[i] = i + 1;
        }

        return array;
    }

    private int[] generateReverseArray(int size) {

        int[] array = new int[size];

        for (int i = 0; i < size; i++) {
            array[i] = size - i;
        }

        return array;
    }

    private int[] generateNearlySortedArray(int size) {

        int[] array = generateSortedArray(size);

        ThreadLocalRandom random =
                ThreadLocalRandom.current();

        int swaps = Math.max(1, size / 10);

        for (int i = 0; i < swaps; i++) {

            int first = random.nextInt(size);
            int second = random.nextInt(size);

            int temp = array[first];
            array[first] = array[second];
            array[second] = temp;
        }

        return array;
    }

    @FXML
    private void startSorting() {

        if (originalArray == null) {
            showError("Please generate an array first.");
            return;
        }

        if (timeline != null &&
                timeline.getStatus() == Animation.Status.PAUSED) {

            timeline.play();
            return;
        }

        if (steps == null || stepIndex >= steps.size()) {

            int[] arrayCopy = originalArray.clone();

            VisualizingMergeSort visualizer =
                    new VisualizingMergeSort();

            visualizer.sort(arrayCopy);

            steps = visualizer.getSteps();

            stepIndex = 0;

            comparisonCountLabel.setText("Comparisons: 0");

            System.out.println(
                    "Total animation steps: " + steps.size()
            );

            System.out.println(
                    "Total comparisons: " +
                    visualizer.getComparisonCount()
            );
        }

        if (steps.isEmpty()) {
            return;
        }

        if (timeline != null) {
            timeline.stop();
        }

        timeline = new Timeline(
                new KeyFrame(
                        Duration.millis(250),
                        event -> playNextStep()
                )
        );

        timeline.setCycleCount(steps.size());

        timeline.setRate(speedSlider.getValue() / 5.0);

        timeline.setOnFinished(event -> {
            stepIndex = steps.size();
        });

        timeline.playFromStart();
    }

    private void playNextStep() {

        if (stepIndex >= steps.size()) {
            return;
        }

        VisualizingMergeSort.SortStep step =
                steps.get(stepIndex);

        comparisonCountLabel.setText(
                "Comparisons: " + step.getComparisonCount()
        );

        drawArray(
                step.getArray(),
                step.getLeft(),
                step.getMid(),
                step.getRight(),
                step.getType()
        );

        stepIndex++;
    }

    @FXML
    private void pauseSorting() {

        if (timeline != null) {
            timeline.pause();
        }
    }

    @FXML
    private void resetSorting() {

        if (timeline != null) {
            timeline.stop();
        }

        stepIndex = 0;

        comparisonCountLabel.setText("Comparisons: 0");

        if (originalArray != null) {
            drawArray(originalArray, -1, -1, -1, "NORMAL");
        }
    }

    // Draw bars and display their values above them
    private void drawArray(
            int[] array,
            int left,
            int mid,
            int right,
            String type
    ) {

        arrayPane.getChildren().clear();

        int min = array[0];
        int max = array[0];

        for (int value : array) {
            min = Math.min(min, value);
            max = Math.max(max, value);
        }

        double paneWidth = arrayPane.getWidth();
        double paneHeight = arrayPane.getHeight();

        double barWidth = paneWidth / array.length;

        double availableHeight = paneHeight - 65;

        for (int i = 0; i < array.length; i++) {

            double normalizedHeight;

            if (max == min) {

                normalizedHeight = availableHeight * 0.5;

            } else {

                normalizedHeight =
                        20 + ((array[i] - (double) min)
                        / (max - (double) min))
                        * (availableHeight - 20);
            }

            double barX = i * barWidth;

            double barY = paneHeight - normalizedHeight;

            Rectangle bar = new Rectangle(
                    barX,
                    barY,
                    Math.max(1, barWidth - 2),
                    normalizedHeight
            );

            Color barColor = Color.web("#4776E6");

            if (i >= left && i <= right) {

                if (type.equals("SPLIT")) {
                    barColor = Color.web("#F4A261");

                } else if (type.equals("MERGE")) {
                    barColor = Color.web("#E76F51");

                } else if (type.equals("SORTED")) {
                    barColor = Color.web("#2A9D8F");
                }
            }

            bar.setFill(barColor);

            Label valueLabel = new Label(
                    String.valueOf(array[i])
            );

            valueLabel.setStyle(
                    "-fx-font-size: 12px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: #202A44;"
            );

            valueLabel.setMinWidth(barWidth);
            valueLabel.setMaxWidth(barWidth);

            valueLabel.setAlignment(
                    javafx.geometry.Pos.CENTER
            );

            valueLabel.setLayoutX(barX);

            valueLabel.setLayoutY(
                    Math.max(0, barY - 22)
            );

            arrayPane.getChildren().addAll(bar, valueLabel);
        }
    }

    @FXML
    private void goBack(ActionEvent event) {

        try {

            if (timeline != null) {
                timeline.stop();
            }

            Parent root = FXMLLoader.load(
                    HelloApplication.class.getResource("hello-view.fxml")
            );

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.setScene(new Scene(root, 1100, 700));

            stage.setTitle("Merge Sort Studio");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Invalid Input");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}