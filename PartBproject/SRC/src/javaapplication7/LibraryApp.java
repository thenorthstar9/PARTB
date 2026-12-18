import java.util.Objects;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;
public abstract class LibraryItem implements Comparable<LibraryItem> {
    private String id;
    private String title;
    private String author;
    private String category;
    private boolean available;

    public LibraryItem() {
        this("N/A", "Untitled", "Unknown", "General", true);
    }

    public LibraryItem(String id, String title, String author, String category, boolean available) {
        setId(id);
        setTitle(title);
        setAuthor(author);
        setCategory(category);
        this.available = available;
    }

    public String getId() { return id; }
    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be empty.");
        }
        this.id = id.trim();
    }

    public String getTitle() { return title; }
    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        this.title = title.trim();
    }

    public String getAuthor() { return author; }
    public void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be empty.");
        }
        this.author = author.trim();
    }

    public String getCategory() { return category; }
    public void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }
        this.category = category.trim();
    }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    // Polymorphic methods overridden by subclasses
    public abstract String getItemType();
    public abstract String toCsvLine();
    public abstract String getDetails();

    @Override
    public int compareTo(LibraryItem other) {
        return this.title.compareToIgnoreCase(other.title);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LibraryItem)) return false;
        LibraryItem that = (LibraryItem) o;
        return id.equalsIgnoreCase(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id.toLowerCase());
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s - %s (%s) | %s | %s",
                getItemType(), id, title, author, category,
                getDetails(), available ? "Available" : "Borrowed");
    }
}
public class PrintedBook extends LibraryItem {
    private int pages;

    public PrintedBook() {
        super();
        this.pages = 100;
    }

    public PrintedBook(String id, String title, String author, String category, boolean available, int pages) {
        super(id, title, author, category, available);
        setPages(pages);
    }

    public int getPages() { return pages; }
    public void setPages(int pages) {
        if (pages <= 0) {
            throw new IllegalArgumentException("Pages must be a positive integer.");
        }
        this.pages = pages;
    }

    @Override
    public String getItemType() {
        return "Printed";
    }

    @Override
    public String getDetails() {
        return pages + " pages";
    }

    @Override
    public String toCsvLine() {
        return String.join(",", "Printed", getId(), getTitle(), getAuthor(),
                getCategory(), String.valueOf(isAvailable()), String.valueOf(pages));
    }
}



public class LibraryApp extends Application {
    private static final String DATA_FILE = "library_data.csv";
    private final ArrayList<LibraryItem> items = new ArrayList<>();

    // UI controls using course naming prefixes (lbl, tf, ta, cbo, chk, rb, bt)
    private TextField tfId, tfTitle, tfAuthor, tfDetail;
    private ComboBox<String> cboCategory;
    private RadioButton rbPrinted, rbEBook;
    private CheckBox chkAvailable;
    private TextArea taRecords;
    private Label lblDetail, lblStatus;

    @Override
    public void start(Stage primaryStage) {
        // Root layout
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(12));

        // Top Header
        Label lblHeader = new Label("Library Book Management System");
        lblHeader.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        HBox topBar = new HBox(lblHeader);
        topBar.setAlignment(Pos.CENTER);
        topBar.setPadding(new Insets(0, 0, 10, 0));
        root.setTop(topBar);

        // Center: Input Form (GridPane) + Output Area (VBox)
        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(8);
        formGrid.setPadding(new Insets(10));

        Label lblId = new Label("Book ID:");
        tfId = new TextField();
        Label lblTitle = new Label("Title:");
        tfTitle = new TextField();
        Label lblAuthor = new Label("Author:");
        tfAuthor = new TextField();
        Label lblCategory = new Label("Category:");
        cboCategory = new ComboBox<>();
        cboCategory.getItems().addAll("Programming", "Science", "Mathematics", "History", "Fiction");
        cboCategory.setValue("Programming");

        Label lblType = new Label("Format:");
        ToggleGroup tgType = new ToggleGroup();
        rbPrinted = new RadioButton("Printed Book");
        rbEBook = new RadioButton("E-Book");
        rbPrinted.setToggleGroup(tgType);
        rbEBook.setToggleGroup(tgType);
        rbPrinted.setSelected(true);
        HBox typeBox = new HBox(10, rbPrinted, rbEBook);

        lblDetail = new Label("Pages:");
        tfDetail = new TextField();
        chkAvailable = new CheckBox("Available");
        chkAvailable.setSelected(true);

        formGrid.addRow(0, lblId, tfId);
        formGrid.addRow(1, lblTitle, tfTitle);
        formGrid.addRow(2, lblAuthor, tfAuthor);
        formGrid.addRow(3, lblCategory, cboCategory);
        formGrid.addRow(4, lblType, typeBox);
        formGrid.addRow(5, lblDetail, tfDetail);
        formGrid.add(chkAvailable, 1, 6);

        // Action Buttons (HBox)
        Button btAdd = new Button("Add Item");
        Button btSort = new Button("Sort by Title");
        Button btDelete = new Button("Delete by ID");
        Button btSave = new Button("Save");
        HBox actionBar = new HBox(10, btAdd, btSort, btDelete, btSave);
        actionBar.setAlignment(Pos.CENTER);
        actionBar.setPadding(new Insets(8, 0, 8, 0));

        taRecords = new TextArea();
        taRecords.setEditable(false);
        taRecords.setPrefHeight(220);

        VBox centerBox = new VBox(8, formGrid, actionBar, new Label("Library Records:"), taRecords);
        root.setCenter(centerBox);

        // Bottom Status Bar
        lblStatus = new Label("Ready.");
        HBox bottomBar = new HBox(lblStatus);
        bottomBar.setPadding(new Insets(8, 0, 0, 0));
        root.setBottom(bottomBar);

        // Event Handlers (Lambda Expressions)
        rbPrinted.setOnAction(e -> lblDetail.setText("Pages:"));
        rbEBook.setOnAction(e -> lblDetail.setText("File Size (MB):"));
        cboCategory.setOnAction(e -> lblStatus.setText("Selected category: " + cboCategory.getValue()));

        btAdd.setOnAction(e -> addItem());
        btSort.setOnAction(e -> {
            Collections.sort(items);
            refreshDisplay();
            lblStatus.setText("Sorted records alphabetically by title.");
        });
        btDelete.setOnAction(e -> deleteById());
        btSave.setOnAction(e -> saveToFile());

        // KeyEvent handler: Press ENTER in the detail field to submit
        tfDetail.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                addItem();
            }
        });

        // Load existing data on startup
        loadFromFile();
        refreshDisplay();

        Scene scene = new Scene(root, 600, 560);
        primaryStage.setTitle("CS113 Capstone - Library Book System");
        primaryStage.setScene(scene);
        primaryStage.setOnCloseRequest(e -> saveToFile());
        primaryStage.show();
    }

    private void addItem() {
        try {
            String id = tfId.getText();
            String title = tfTitle.getText();
            String author = tfAuthor.getText();
            String category = cboCategory.getValue();
            boolean available = chkAvailable.isSelected();

            LibraryItem newItem;
            if (rbPrinted.isSelected()) {
                int pages = Integer.parseInt(tfDetail.getText().trim());
                newItem = new PrintedBook(id, title, author, category, available, pages);
            } else {
                double sizeMB = Double.parseDouble(tfDetail.getText().trim());
                newItem = new EBook(id, title, author, category, available, sizeMB);
            }

            if (items.contains(newItem)) {
                throw new IllegalArgumentException("An item with ID '" + id.trim() + "' already exists.");
            }

            items.add(newItem);
            saveToFile();
            refreshDisplay();
            clearInputs();
            lblStatus.setText("Added: " + newItem.getTitle());
        } catch (NumberFormatException ex) {
            showError("Invalid Number", "Please enter a valid number for " + lblDetail.getText());
        } catch (IllegalArgumentException ex) {
            showError("Validation Error", ex.getMessage());
        } finally {
            tfId.requestFocus();
        }
    }

    private void deleteById() {
        String id = tfId.getText().trim();
        if (id.isEmpty()) {
            showError("Missing ID", "Enter the Book ID to delete.");
            return;
        }
        boolean removed = items.removeIf(item -> item.getId().equalsIgnoreCase(id));
        if (removed) {
            saveToFile();
            refreshDisplay();
            lblStatus.setText("Deleted item with ID: " + id);
            tfId.clear();
        } else {
            showError("Not Found", "No item found with ID: " + id);
        }
    }

    private void saveToFile() {
        File file = new File(DATA_FILE);
        try (PrintWriter out = new PrintWriter(file)) {
            for (LibraryItem item : items) {
                out.println(item.toCsvLine());
            }
            lblStatus.setText("Saved " + items.size() + " record(s) to " + DATA_FILE);
        } catch (IOException ex) {
            showError("File Save Error", "Could not save data: " + ex.getMessage());
        }
    }

    private void loadFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return;
        }
        try (Scanner in = new Scanner(file)) {
            while (in.hasNextLine()) {
                String line = in.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length < 7) continue;

                String type = parts[0];
                String id = parts[1];
                String title = parts[2];
                String author = parts[3];
                String category = parts[4];
                boolean available = Boolean.parseBoolean(parts[5]);

                if (type.equals("Printed")) {
                    items.add(new PrintedBook(id, title, author, category, available, Integer.parseInt(parts[6])));
                } else if (type.equals("EBook")) {
                    items.add(new EBook(id, title, author, category, available, Double.parseDouble(parts[6])));
                }
            }
        } catch (IOException | NumberFormatException ex) {
            showError("File Load Error", "Could not load data: " + ex.getMessage());
        }
    }

    private void refreshDisplay() {
        StringBuilder sb = new StringBuilder();
        for (LibraryItem item : items) {
            sb.append(item.toString()).append("\n");
        }
        taRecords.setText(sb.toString());
    }

    private void clearInputs() {
        tfId.clear();
        tfTitle.clear();
        tfAuthor.clear();
        tfDetail.clear();
        chkAvailable.setSelected(true);
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        lblStatus.setText("Error: " + message);
    }

    public static void main(String[] args) {
        launch(args);
    }
}