package view;

import controller.BooksController;
import model.Book;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.Scene;

public class BooksView extends VBox {

    private final BooksController ctrl = new BooksController();
    private TableView<Book> table;
    private ObservableList<Book> data;
    private TextField searchField;

    public BooksView() {
        getStyleClass().add("view-root");
        setPadding(new Insets(32, 36, 32, 36));
        setSpacing(20);
        build();
        refresh();
    }

    private void build() {
        // Header
        Label title = new Label("Books");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Manage your book catalog — add, edit, search, and track copies.");
        subtitle.getStyleClass().add("page-subtitle");
        VBox header = new VBox(4, title, subtitle);

        // Toolbar
        searchField = new TextField();
        searchField.setPromptText("🔍  Search by title, author, ISBN, category…");
        searchField.getStyleClass().add("search-field");
        searchField.setPromptText("Search by title, author, ISBN, or category");
        searchField.setPrefWidth(340);
        searchField.textProperty().addListener((obs, o, n) -> applySearch(n));

        Button btnAdd    = toolBtn("＋  Add Book",    "btn-accent");
        Button btnEdit   = toolBtn("✏  Edit",         "btn-secondary");
        Button btnDelete = toolBtn("🗑  Delete",       "btn-danger");
        Button btnRefresh= toolBtn("↻  Refresh",      "btn-secondary");

        btnAdd.setText("Add Book");
        btnEdit.setText("Edit");
        btnDelete.setText("Delete");
        btnRefresh.setText("Refresh");

        btnAdd   .setOnAction(e -> showAddDialog());
        btnEdit  .setOnAction(e -> showEditDialog());
        btnDelete.setOnAction(e -> deleteSelected());
        btnRefresh.setOnAction(e -> refresh());

        HBox toolbar = new HBox(10, searchField, new Region(), btnRefresh, btnAdd, btnEdit, btnDelete);
        HBox.setHgrow(((Region) toolbar.getChildren().get(1)), Priority.ALWAYS);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("toolbar");
        toolbar.setPadding(new Insets(14, 16, 14, 16));

        // Table
        table = buildTable();

        VBox tableCard = new VBox(0, toolbar, table);
        tableCard.getStyleClass().add("card");
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        VBox.setVgrow(table, Priority.ALWAYS);

        getChildren().addAll(header, tableCard);
        UiEffects.playEntrance(header, 0);
        UiEffects.playEntrance(tableCard, 120);
    }

    @SuppressWarnings("unchecked")
    private TableView<Book> buildTable() {
        TableView<Book> tv = new TableView<>();
        tv.getStyleClass().add("data-table");
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tv.setPlaceholder(new Label("No books found."));
        tv.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        TableColumn<Book, Integer> colId   = col("ID",        "id",             60);
        TableColumn<Book, String>  colTitle= col("Title",     "title",          220);
        TableColumn<Book, String>  colAuth = col("Author",    "author",         180);
        TableColumn<Book, String>  colIsbn = col("ISBN",      "isbn",           140);
        TableColumn<Book, String>  colCat  = col("Category",  "category",       120);
        TableColumn<Book, Integer> colTotal= col("Total",     "totalCopies",     70);

        // Available copies with color coding
        TableColumn<Book, Integer> colAvail = new TableColumn<>("Available");
        colAvail.setCellValueFactory(new PropertyValueFactory<>("availableCopies"));
        colAvail.setPrefWidth(90);
        colAvail.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Integer val, boolean empty) {
                super.updateItem(val, empty);
                if (empty || val == null) { setText(null); setStyle(""); return; }
                setText(String.valueOf(val));
                setStyle(val == 0 ? "-fx-text-fill: #FF5252;" :
                         val <= 1 ? "-fx-text-fill: #FF9800;" : "-fx-text-fill: #4CAF50;");
            }
        });

        TableColumn<Book, String> colDate = col("Added",    "addedDate",      110);

        tv.getColumns().addAll(colId, colTitle, colAuth, colIsbn, colCat, colTotal, colAvail, colDate);
        return tv;
    }

    private <T> TableColumn<Book, T> col(String header, String prop, double width) {
        TableColumn<Book, T> c = new TableColumn<>(header);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setPrefWidth(width);
        return c;
    }

    public void refresh() {
        data = ctrl.getAllBooks();
        table.setItems(data);
        if (searchField != null && !searchField.getText().isEmpty())
            applySearch(searchField.getText());
    }

    private void applySearch(String query) {
        if (query == null || query.isBlank()) {
            table.setItems(data);
        } else {
            table.setItems(ctrl.searchBooks(query));
        }
    }

    private void showAddDialog() {
        Book book = new Book();
        boolean ok = showBookDialog("Add Book", book, false);
        if (ok) { ctrl.addBook(book); refresh(); }
    }

    private void showEditDialog() {
        ObservableList<Book> selectedItems = table.getSelectionModel().getSelectedItems();
        if (selectedItems.isEmpty()) { alert("Select a book to edit."); return; }
        if (selectedItems.size() > 1) { alert("Select only one book when editing."); return; }
        Book selected = selectedItems.get(0);
        boolean ok = showBookDialog("Edit Book", selected, true);
        if (ok) { ctrl.updateBook(selected); refresh(); }
    }

    private void deleteSelected() {
        ObservableList<Book> selectedItems = FXCollections.observableArrayList(table.getSelectionModel().getSelectedItems());
        if (selectedItems.isEmpty()) { alert("Select one or more books to delete."); return; }

        String message = selectedItems.size() == 1
            ? "Delete \"" + selectedItems.get(0).getTitle() + "\"?"
            : "Delete " + selectedItems.size() + " selected books?";

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        styleDialog(confirm);
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                int deletedCount = ctrl.deleteBooks(selectedItems);
                refresh();
                if (deletedCount != selectedItems.size()) {
                    alert("Deleted " + deletedCount + " of " + selectedItems.size() + " selected books.");
                }
            }
        });
    }

    private boolean showBookDialog(String dialogTitle, Book book, boolean isEdit) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(dialogTitle);

        TextField tfTitle    = styledField(book.getTitle(),    "Title *");
        TextField tfAuthor   = styledField(book.getAuthor(),   "Author *");
        TextField tfIsbn     = styledField(book.getIsbn(),     "ISBN");
        ComboBox<String> cbCat = new ComboBox<>();
        cbCat.getItems().addAll("Fiction","Non-Fiction","Science","Technology","History","Biography","Children","Reference","Other");
        cbCat.setValue(book.getCategory() != null ? book.getCategory() : "Fiction");
        cbCat.getStyleClass().add("combo-box");
        cbCat.setMaxWidth(Double.MAX_VALUE);

        Spinner<Integer> spCopies = new Spinner<>(1, 999, Math.max(1, book.getTotalCopies()));
        spCopies.setEditable(true);
        spCopies.getStyleClass().add("spinner");

        Label lbCat = formLabel("Category");
        Label lbCopies = formLabel("Total Copies");
        Label errLabel = new Label("");
        errLabel.getStyleClass().add("error-label");

        Button btnOk     = new Button("Save");
        Button btnCancel = new Button("Cancel");
        btnOk.getStyleClass().addAll("btn","btn-accent");
        btnCancel.getStyleClass().addAll("btn","btn-secondary");

        final boolean[] result = {false};

        btnOk.setOnAction(e -> {
            if (tfTitle.getText().isBlank() || tfAuthor.getText().isBlank()) {
                errLabel.setText("Title and Author are required.");
                return;
            }
            book.setTitle(tfTitle.getText().trim());
            book.setAuthor(tfAuthor.getText().trim());
            book.setIsbn(tfIsbn.getText().trim());
            book.setCategory(cbCat.getValue());
            book.setTotalCopies(spCopies.getValue());
            if (!isEdit) book.setAvailableCopies(spCopies.getValue());
            result[0] = true;
            dialog.close();
        });
        btnCancel.setOnAction(e -> dialog.close());

        GridPane grid = new GridPane();
        grid.setHgap(14); grid.setVgap(12);
        grid.setPadding(new Insets(28));
        grid.setStyle("-fx-background-color: #1A1A2E;");

        grid.add(formLabel("Title"),   0,0); grid.add(tfTitle,   1,0);
        grid.add(formLabel("Author"),  0,1); grid.add(tfAuthor,  1,1);
        grid.add(formLabel("ISBN"),    0,2); grid.add(tfIsbn,    1,2);
        grid.add(lbCat,               0,3); grid.add(cbCat,     1,3);
        grid.add(lbCopies,            0,4); grid.add(spCopies,  1,4);
        grid.add(errLabel,            0,5,2,1);

        HBox btnRow = new HBox(10, btnCancel, btnOk);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        grid.add(btnRow, 0,6,2,1);

        ColumnConstraints cc1 = new ColumnConstraints(100);
        ColumnConstraints cc2 = new ColumnConstraints(); cc2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(cc1, cc2);

        Scene scene = new Scene(grid, 420, 380);
        loadStyles(scene);
        dialog.setScene(scene);
        dialog.showAndWait();
        return result[0];
    }

    private TextField styledField(String value, String prompt) {
        TextField tf = new TextField(value != null ? value : "");
        tf.setPromptText(prompt);
        tf.getStyleClass().add("text-field");
        tf.setMaxWidth(Double.MAX_VALUE);
        return tf;
    }

    private Label formLabel(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("form-label");
        return l;
    }

    private Button toolBtn(String text, String style) {
        Button b = new Button(text);
        b.getStyleClass().addAll("btn", style);
        return b;
    }

    private void alert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setHeaderText(null);
        styleDialog(a);
        a.showAndWait();
    }

    private void styleDialog(Alert a) {
        a.getDialogPane().setStyle("-fx-background-color: #1A1A2E; -fx-text-fill: #E8E8F0;");
    }

    private void loadStyles(Scene scene) {
        // Load from filesystem so it works in VS Code (classpath resources may not be copied)
        java.io.File cssFile = new java.io.File("resources/atelier.css");
        if (cssFile.exists()) {
            try { scene.getStylesheets().add(cssFile.toURI().toURL().toExternalForm()); return; }
            catch (Exception ignored) {}
        }
        // Fallback: classpath (works when running via run.bat)
        var url = getClass().getResource("/atelier.css");
        if (url != null) scene.getStylesheets().add(url.toExternalForm());
    }
}
