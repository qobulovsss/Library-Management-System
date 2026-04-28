package org.example;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.*;

public class Main extends Application {

    private TableView<Book> tableView = new TableView<>();
    private ObservableList<Book> bookList = FXCollections.observableArrayList();

    private TextField titleField = new TextField();
    private TextField authorField = new TextField();
    private TextField publisherField = new TextField();
    private TextField languageField = new TextField();
    private TextField categoryField = new TextField();

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Library Management System");

        // Create table columns
        TableColumn<Book, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);

        TableColumn<Book, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(250);

        TableColumn<Book, String> authorCol = new TableColumn<>("Author");
        authorCol.setCellValueFactory(new PropertyValueFactory<>("author"));
        authorCol.setPrefWidth(150);

        TableColumn<Book, String> publisherCol = new TableColumn<>("Publisher");
        publisherCol.setCellValueFactory(new PropertyValueFactory<>("publisher"));
        publisherCol.setPrefWidth(150);

        TableColumn<Book, String> languageCol = new TableColumn<>("Language");
        languageCol.setCellValueFactory(new PropertyValueFactory<>("language"));
        languageCol.setPrefWidth(80);

        TableColumn<Book, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        categoryCol.setPrefWidth(100);

        tableView.getColumns().addAll(idCol, titleCol, authorCol, publisherCol, languageCol, categoryCol);
        tableView.setItems(bookList);

        Label titleLabel = new Label("Title:");
        Label authorLabel = new Label("Author:");
        Label publisherLabel = new Label("Publisher:");
        Label languageLabel = new Label("Language:");
        Label categoryLabel = new Label("Category:");

        titleField.setPromptText("Enter book title");
        authorField.setPromptText("Enter author name");
        publisherField.setPromptText("Enter publisher");
        languageField.setPromptText("Enter language");
        categoryField.setPromptText("Enter category");

        Button addButton = new Button("Add Book");
        addButton.setOnAction(e -> addBook());

        Button updateButton = new Button("Update Book");
        updateButton.setOnAction(e -> updateBook());

        Button deleteButton = new Button("Delete Book");
        deleteButton.setOnAction(e -> deleteBook());

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> loadBooks());

        HBox formRow1 = new HBox(10, titleLabel, titleField, authorLabel, authorField);
        HBox formRow2 = new HBox(10, publisherLabel, publisherField, languageLabel, languageField);
        HBox formRow3 = new HBox(10, categoryLabel, categoryField);
        HBox buttonRow = new HBox(10, addButton, updateButton, deleteButton, refreshButton);

        VBox formBox = new VBox(10, formRow1, formRow2, formRow3, buttonRow);
        formBox.setPadding(new Insets(10));

        VBox mainLayout = new VBox(10, tableView, formBox);
        mainLayout.setPadding(new Insets(10));

        Scene scene = new Scene(mainLayout, 1100, 600);
        primaryStage.setScene(scene);
        primaryStage.show();

        loadBooks();
    }

    private void loadBooks() {
        bookList.clear();
        String sql = "SELECT * FROM books ORDER BY id";

        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Book book = new Book(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("publisher"),
                        rs.getString("language"),
                        rs.getString("category")
                );
                bookList.add(book);
            }
        } catch (SQLException e) {
            showAlert("Database Error", "Failed to load books: " + e.getMessage());
        }
    }

    private void addBook() {
        String sql = "INSERT INTO books (title, author, publisher, language, category) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, titleField.getText());
            pstmt.setString(2, authorField.getText());
            pstmt.setString(3, publisherField.getText());
            pstmt.setString(4, languageField.getText());
            pstmt.setString(5, categoryField.getText());
            pstmt.executeUpdate();

            clearFields();
            loadBooks();
            showAlert("Success", "Book added successfully!");

        } catch (SQLException e) {
            showAlert("Error", "Failed to add book: " + e.getMessage());
        }
    }

    private void updateBook() {
        Book selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Warning", "Please select a book to update");
            return;
        }

        String sql = "UPDATE books SET title=?, author=?, publisher=?, language=?, category=? WHERE id=?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, titleField.getText());
            pstmt.setString(2, authorField.getText());
            pstmt.setString(3, publisherField.getText());
            pstmt.setString(4, languageField.getText());
            pstmt.setString(5, categoryField.getText());
            pstmt.setInt(6, selected.getId());
            pstmt.executeUpdate();

            clearFields();
            loadBooks();
            showAlert("Success", "Book updated successfully!");

        } catch (SQLException e) {
            showAlert("Error", "Failed to update book: " + e.getMessage());
        }
    }

    private void deleteBook() {
        Book selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Warning", "Please select a book to delete");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setContentText("Are you sure you want to delete \"" + selected.getTitle() + "\"?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            String sql = "DELETE FROM books WHERE id=?";

            try (Connection conn = DatabaseUtil.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setInt(1, selected.getId());
                pstmt.executeUpdate();
                loadBooks();
                showAlert("Success", "Book deleted successfully!");

            } catch (SQLException e) {
                showAlert("Error", "Failed to delete book: " + e.getMessage());
            }
        }
    }

    private void clearFields() {
        titleField.clear();
        authorField.clear();
        publisherField.clear();
        languageField.clear();
        categoryField.clear();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}