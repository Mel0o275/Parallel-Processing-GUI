package com.example.pp;

import Algorithms.GenericMergeSort;
import Algorithms.Student;
import Algorithms.StudentGradeComparator;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ObjectSortingController {

    @FXML
    private TextField studentsInput;

    @FXML
    private TableView<Student> studentsTable;

    @FXML
    private TableColumn<Student, String> nameColumn;

    @FXML
    private TableColumn<Student, Double> gradeColumn;

    @FXML
    private Label statusLabel;

    @FXML
    public void initialize() {
        nameColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getName()));

        gradeColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(data.getValue().getGrade()));
    }

    @FXML
    private void sortStudents() {

        String input = studentsInput.getText().trim();

        if (input.isEmpty()) {
            statusLabel.setText("Please enter student names and grades.");
            return;
        }

        try {
            String[] records = input.split(",");
            List<Student> studentList = new ArrayList<>();

            for (String record : records) {

                String[] parts = record.trim().split(":");

                if (parts.length != 2 || parts[0].trim().isEmpty()) {
                    throw new IllegalArgumentException();
                }

                String name = parts[0].trim();
                double grade = Double.parseDouble(parts[1].trim());

                if (!Double.isFinite(grade) || grade < 0 || grade > 100) {
                    statusLabel.setText("Grades must be between 0 and 100.");
                    return;
                }

                studentList.add(new Student(name, grade));
            }

            Student[] students = studentList.toArray(new Student[0]);

            GenericMergeSort.sort(
                    students,
                    new StudentGradeComparator()
            );

            studentsTable.setItems(
                    FXCollections.observableArrayList(students)
            );

            statusLabel.setText(
                    "Students sorted successfully! (" + students.length + " students)"
            );

        } catch (IllegalArgumentException e) {
            statusLabel.setText(
                    "Invalid input. Use: Malak:90, Sara:85, Nour:95"
            );
        }
    }

    @FXML
    private void goBack() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("hello-view.fxml")
            );

            Parent root = loader.load();

            Stage stage = (Stage) studentsTable.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (IOException e) {
            statusLabel.setText("Could not return to dashboard.");
            e.printStackTrace();
        }
    }
}