package view;

import controller.MembersController;
import model.Member;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MembersView extends VBox {

    private final MembersController ctrl = new MembersController();
    private TableView<Member> table;
    private ObservableList<Member> data;
    private TextField searchField;

    public MembersView() {
        getStyleClass().add("view-root");
        setPadding(new Insets(32, 36, 32, 36));
        setSpacing(20);
        build();
        refresh();
    }

    private void build() {
        Label title    = new Label("Members");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Register and manage library members, track membership status.");
        subtitle.getStyleClass().add("page-subtitle");
        VBox header = new VBox(4, title, subtitle);

        searchField = new TextField();
        searchField.setPromptText("🔍  Search by name, email, phone…");
        searchField.getStyleClass().add("search-field");
        searchField.setPromptText("Search by name, email, or phone");
        searchField.setPrefWidth(320);
        searchField.textProperty().addListener((obs, o, n) -> applySearch(n));

        Button btnAdd    = toolBtn("＋  Add Member",  "btn-success");
        Button btnEdit   = toolBtn("✏  Edit",         "btn-secondary");
        Button btnDelete = toolBtn("🗑  Delete",       "btn-danger");
        Button btnRefresh= toolBtn("↻  Refresh",      "btn-secondary");

        btnAdd.setText("Add Member");
        btnEdit.setText("Edit");
        btnDelete.setText("Delete");
        btnRefresh.setText("Refresh");

        btnAdd   .setOnAction(e -> showAddDialog());
        btnEdit  .setOnAction(e -> showEditDialog());
        btnDelete.setOnAction(e -> deleteSelected());
        btnRefresh.setOnAction(e -> refresh());

        HBox toolbar = new HBox(10, searchField, new Region(), btnRefresh, btnAdd, btnEdit, btnDelete);
        ((Region)toolbar.getChildren().get(1)).setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(toolbar.getChildren().get(1), Priority.ALWAYS);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("toolbar");
        toolbar.setPadding(new Insets(14, 16, 14, 16));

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
    private TableView<Member> buildTable() {
        TableView<Member> tv = new TableView<>();
        tv.getStyleClass().add("data-table");
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tv.setPlaceholder(new Label("No members found."));
        tv.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        TableColumn<Member,Integer> colId    = col("ID",          "id",             60);
        TableColumn<Member,String>  colName  = col("Name",        "name",           180);
        TableColumn<Member,String>  colEmail = col("Email",       "email",          200);
        TableColumn<Member,String>  colPhone = col("Phone",       "phone",          130);
        TableColumn<Member,String>  colType  = col("Type",        "membershipType", 110);

        // Status with badge color
        TableColumn<Member,String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(90);
        colStatus.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String val, boolean empty) {
                super.updateItem(val, empty);
                if (empty || val == null) { setText(null); setStyle(""); return; }
                setText(val);
                setStyle("Active".equals(val)
                    ? "-fx-text-fill: #4CAF50; -fx-font-weight: bold;"
                    : "-fx-text-fill: #FF5252; -fx-font-weight: bold;");
            }
        });

        TableColumn<Member,String> colDate = col("Join Date", "joinDate", 110);
        tv.getColumns().addAll(colId, colName, colEmail, colPhone, colType, colStatus, colDate);
        return tv;
    }

    private <T> TableColumn<Member, T> col(String header, String prop, double width) {
        TableColumn<Member, T> c = new TableColumn<>(header);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setPrefWidth(width);
        return c;
    }

    public void refresh() {
        data = ctrl.getAllMembers();
        table.setItems(data);
        if (searchField != null && !searchField.getText().isEmpty())
            applySearch(searchField.getText());
    }

    private void applySearch(String query) {
        table.setItems(query == null || query.isBlank() ? data : ctrl.searchMembers(query));
    }

    private void showAddDialog() {
        Member m = new Member();
        m.setStatus("Active");
        m.setMembershipType("Standard");
        boolean ok = showMemberDialog("Add Member", m);
        if (ok) { ctrl.addMember(m); refresh(); }
    }

    private void showEditDialog() {
        ObservableList<Member> selectedItems = table.getSelectionModel().getSelectedItems();
        if (selectedItems.isEmpty()) { alert("Select a member to edit."); return; }
        if (selectedItems.size() > 1) { alert("Select only one member when editing."); return; }
        Member selected = selectedItems.get(0);
        boolean ok = showMemberDialog("Edit Member", selected);
        if (ok) { ctrl.updateMember(selected); refresh(); }
    }

    private void deleteSelected() {
        ObservableList<Member> selectedItems = FXCollections.observableArrayList(table.getSelectionModel().getSelectedItems());
        if (selectedItems.isEmpty()) { alert("Select one or more members to delete."); return; }

        String message = selectedItems.size() == 1
            ? "Delete member \"" + selectedItems.get(0).getName() + "\"?"
            : "Delete " + selectedItems.size() + " selected members?";

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                int deletedCount = ctrl.deleteMembers(selectedItems);
                refresh();
                if (deletedCount != selectedItems.size()) {
                    alert("Deleted " + deletedCount + " of " + selectedItems.size() + " selected members.");
                }
            }
        });
    }

    private boolean showMemberDialog(String dialogTitle, Member member) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(dialogTitle);

        TextField tfName  = styledField(member.getName(),  "Full Name *");
        TextField tfEmail = styledField(member.getEmail(), "Email *");
        TextField tfPhone = styledField(member.getPhone(), "Phone");

        ComboBox<String> cbType = new ComboBox<>();
        cbType.getItems().addAll("Standard","Premium","Student","Senior");
        cbType.setValue(member.getMembershipType() != null ? member.getMembershipType() : "Standard");
        cbType.getStyleClass().add("combo-box");
        cbType.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> cbStatus = new ComboBox<>();
        cbStatus.getItems().addAll("Active","Suspended");
        cbStatus.setValue(member.getStatus() != null ? member.getStatus() : "Active");
        cbStatus.getStyleClass().add("combo-box");
        cbStatus.setMaxWidth(Double.MAX_VALUE);

        Label errLabel = new Label("");
        errLabel.getStyleClass().add("error-label");

        Button btnOk     = new Button("Save");
        Button btnCancel = new Button("Cancel");
        btnOk.getStyleClass().addAll("btn","btn-success");
        btnCancel.getStyleClass().addAll("btn","btn-secondary");

        final boolean[] result = {false};
        btnOk.setOnAction(e -> {
            if (tfName.getText().isBlank() || tfEmail.getText().isBlank()) {
                errLabel.setText("Name and Email are required.");
                return;
            }
            member.setName(tfName.getText().trim());
            member.setEmail(tfEmail.getText().trim());
            member.setPhone(tfPhone.getText().trim());
            member.setMembershipType(cbType.getValue());
            member.setStatus(cbStatus.getValue());
            result[0] = true;
            dialog.close();
        });
        btnCancel.setOnAction(e -> dialog.close());

        GridPane grid = new GridPane();
        grid.setHgap(14); grid.setVgap(12);
        grid.setPadding(new Insets(28));
        grid.setStyle("-fx-background-color: #1A1A2E;");

        grid.add(formLabel("Name"),           0,0); grid.add(tfName,   1,0);
        grid.add(formLabel("Email"),          0,1); grid.add(tfEmail,  1,1);
        grid.add(formLabel("Phone"),          0,2); grid.add(tfPhone,  1,2);
        grid.add(formLabel("Membership"),     0,3); grid.add(cbType,   1,3);
        grid.add(formLabel("Status"),         0,4); grid.add(cbStatus, 1,4);
        grid.add(errLabel,                    0,5,2,1);

        HBox btnRow = new HBox(10, btnCancel, btnOk);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        grid.add(btnRow, 0,6,2,1);

        ColumnConstraints cc1 = new ColumnConstraints(110);
        ColumnConstraints cc2 = new ColumnConstraints(); cc2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(cc1, cc2);

        Scene scene = new Scene(grid, 420, 360);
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
        a.showAndWait();
    }

    private void loadStyles(Scene scene) {
        java.io.File cssFile = new java.io.File("resources/atelier.css");
        if (cssFile.exists()) {
            try { scene.getStylesheets().add(cssFile.toURI().toURL().toExternalForm()); return; }
            catch (Exception ignored) {}
        }
        var url = getClass().getResource("/atelier.css");
        if (url != null) scene.getStylesheets().add(url.toExternalForm());
    }
}
