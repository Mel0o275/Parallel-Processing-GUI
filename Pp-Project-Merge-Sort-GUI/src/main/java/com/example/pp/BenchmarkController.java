package com.example.pp;

import Algorithms.ParallelMergeSort;
import Algorithms.SequentialMergeSort;
import Utils.ArrayGenerator;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Arrays;
import java.util.Random;

public class BenchmarkController {

    private static final int RUNS = 10;
    private static final int WARMUP_RUNS = 3;
    private static final int THRESHOLD = 128;

    @FXML
    private ComboBox<String> sizeCombo;

    @FXML
    private ComboBox<String> inputTypeCombo;

    @FXML
    private TableView<ResultRow> resultsTable;

    @FXML
    private TableColumn<ResultRow, String> algorithmColumn;

    @FXML
    private TableColumn<ResultRow, String> timeColumn;

    @FXML
    private TableColumn<ResultRow, String> speedupColumn;

    @FXML
    private Label statusLabel;

    @FXML
    private BarChart<String, Number> performanceChart;

    @FXML
    private void initialize() {

        sizeCombo.getItems().setAll(
                "10,000",
                "100,000",
                "1,000,000"
        );

        sizeCombo.setValue("10,000");

        inputTypeCombo.getItems().setAll(
                "Random",
                "Sorted",
                "Reverse Sorted",
                "Nearly Sorted"
        );

        inputTypeCombo.setValue("Random");

        algorithmColumn.setCellValueFactory(
                data -> data.getValue().algorithmProperty()
        );

        timeColumn.setCellValueFactory(
                data -> data.getValue().timeProperty()
        );

        speedupColumn.setCellValueFactory(
                data -> data.getValue().speedupProperty()
        );
    }

    @FXML
    private void runBenchmark() {

        if (sizeCombo.getValue() == null ||
                inputTypeCombo.getValue() == null) {

            showError("Please select array size and input type.");
            return;
        }

        int size = Integer.parseInt(
                sizeCombo.getValue().replace(",", "")
        );

        String inputType = inputTypeCombo.getValue();

        resultsTable.getItems().clear();
        performanceChart.getData().clear();

        statusLabel.setText("Benchmark is running... Please wait.");

        Task<ObservableList<ResultRow>> benchmarkTask =
                new Task<>() {

            @Override
            protected ObservableList<ResultRow> call() {

                int[] originalArray = generateArray(size, inputType);

                SequentialMergeSort sequential =
                        new SequentialMergeSort();

                ParallelMergeSort parallel =
                        new ParallelMergeSort(THRESHOLD);

                try {

                    return performBenchmark(
                            originalArray,
                            sequential,
                            parallel
                    );

                } finally {
                    parallel.shutdown();
                }
            }
        };

        benchmarkTask.setOnSucceeded(event -> {

            ObservableList<ResultRow> results =
                    benchmarkTask.getValue();

            resultsTable.setItems(results);

            updateChart(results);

            statusLabel.setText(
                    "Benchmark completed successfully."
            );
        });

        benchmarkTask.setOnFailed(event -> {

            Throwable error = benchmarkTask.getException();

            statusLabel.setText("Benchmark failed.");

            error.printStackTrace();

            showError(
                    "An error occurred while running the benchmark."
            );
        });

        Thread benchmarkThread = new Thread(benchmarkTask);
        benchmarkThread.setDaemon(true);
        benchmarkThread.start();
    }

    private ObservableList<ResultRow> performBenchmark(
            int[] originalArray,
            SequentialMergeSort sequential,
            ParallelMergeSort parallel
    ) {

        // Warm-up
        for (int i = 0; i < WARMUP_RUNS; i++) {

            int[] arr1 = originalArray.clone();
            int[] arr2 = originalArray.clone();
            int[] arr3 = originalArray.clone();

            sequential.sort(arr1);
            parallel.sort(arr2);
            Arrays.sort(arr3);
        }

        long sequentialTotal = 0;
        long parallelTotal = 0;
        long builtInTotal = 0;

        // Benchmark
        for (int i = 0; i < RUNS; i++) {

            int order = i % 3;

            if (order == 0) {

                sequentialTotal += measureSequential(
                        originalArray, sequential
                );

                parallelTotal += measureParallel(
                        originalArray, parallel
                );

                builtInTotal += measureBuiltIn(originalArray);

            } else if (order == 1) {

                parallelTotal += measureParallel(
                        originalArray, parallel
                );

                builtInTotal += measureBuiltIn(originalArray);

                sequentialTotal += measureSequential(
                        originalArray, sequential
                );

            } else {

                builtInTotal += measureBuiltIn(originalArray);

                sequentialTotal += measureSequential(
                        originalArray, sequential
                );

                parallelTotal += measureParallel(
                        originalArray, parallel
                );
            }
        }

        double sequentialAverage =
                sequentialTotal / (RUNS * 1_000_000.0);

        double parallelAverage =
                parallelTotal / (RUNS * 1_000_000.0);

        double builtInAverage =
                builtInTotal / (RUNS * 1_000_000.0);

        double parallelSpeedup =
                sequentialAverage / parallelAverage;

        double builtInSpeedup =
                sequentialAverage / builtInAverage;

        ObservableList<ResultRow> results =
                FXCollections.observableArrayList();

        results.add(new ResultRow(
                "Sequential Merge Sort",
                String.format("%.3f ms", sequentialAverage),
                "1.00x",
                sequentialAverage
        ));

        results.add(new ResultRow(
                "Parallel Merge Sort",
                String.format("%.3f ms", parallelAverage),
                String.format("%.2fx", parallelSpeedup),
                parallelAverage
        ));

        results.add(new ResultRow(
                "Arrays.sort()",
                String.format("%.3f ms", builtInAverage),
                String.format("%.2fx", builtInSpeedup),
                builtInAverage
        ));

        return results;
    }

    private void updateChart(ObservableList<ResultRow> results) {

        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        for (ResultRow result : results) {

            series.getData().add(
                    new XYChart.Data<>(
                            result.getAlgorithm(),
                            result.getExecutionTime()
                    )
            );
        }

        performanceChart.getData().setAll(series);
    }

    private long measureSequential(
            int[] originalArray,
            SequentialMergeSort algorithm
    ) {

        int[] array = originalArray.clone();

        long start = System.nanoTime();

        algorithm.sort(array);

        long end = System.nanoTime();

        validateResult(array, originalArray);

        return end - start;
    }

    private long measureParallel(
            int[] originalArray,
            ParallelMergeSort algorithm
    ) {

        int[] array = originalArray.clone();

        long start = System.nanoTime();

        algorithm.sort(array);

        long end = System.nanoTime();

        validateResult(array, originalArray);

        return end - start;
    }

    private long measureBuiltIn(int[] originalArray) {

        int[] array = originalArray.clone();

        long start = System.nanoTime();

        Arrays.sort(array);

        long end = System.nanoTime();

        validateResult(array, originalArray);

        return end - start;
    }

    private void validateResult(
            int[] result,
            int[] originalArray
    ) {

        int[] expected = originalArray.clone();

        Arrays.sort(expected);

        if (!Arrays.equals(result, expected)) {
            throw new IllegalStateException(
                    "Sorting result is incorrect!"
            );
        }
    }

    private int[] generateArray(int size, String type) {

        int[] array = new int[size];

        switch (type) {

            case "Sorted":

                for (int i = 0; i < size; i++) {
                    array[i] = i + 1;
                }

                break;

            case "Reverse Sorted":

                array = ArrayGenerator.generateReverseSortedArray(size);

                break;

            case "Nearly Sorted":

                for (int i = 0; i < size; i++) {
                    array[i] = i + 1;
                }

                Random random = new Random();

                int swaps = Math.max(1, size / 10);

                for (int i = 0; i < swaps; i++) {

                    int first = random.nextInt(size);
                    int second = random.nextInt(size);

                    int temp = array[first];
                    array[first] = array[second];
                    array[second] = temp;
                }

                break;

            default:

                array = ArrayGenerator.generateRandomArray(size);

                break;
        }

        return array;
    }

    @FXML
    private void goBack(ActionEvent event) {

        try {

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

        alert.setTitle("Benchmark Error");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    public static class ResultRow {

        private final javafx.beans.property.SimpleStringProperty algorithm;
        private final javafx.beans.property.SimpleStringProperty time;
        private final javafx.beans.property.SimpleStringProperty speedup;

        private final double executionTime;

        public ResultRow(
                String algorithm,
                String time,
                String speedup,
                double executionTime
        ) {

            this.algorithm =
                    new javafx.beans.property.SimpleStringProperty(algorithm);

            this.time =
                    new javafx.beans.property.SimpleStringProperty(time);

            this.speedup =
                    new javafx.beans.property.SimpleStringProperty(speedup);

            this.executionTime = executionTime;
        }

        public javafx.beans.property.StringProperty algorithmProperty() {
            return algorithm;
        }

        public javafx.beans.property.StringProperty timeProperty() {
            return time;
        }

        public javafx.beans.property.StringProperty speedupProperty() {
            return speedup;
        }

        public String getAlgorithm() {
            return algorithm.get();
        }

        public double getExecutionTime() {
            return executionTime;
        }
    }
}