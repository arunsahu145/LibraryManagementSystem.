package view;

import controller.BooksController;
import controller.MembersController;
import controller.TransactionsController;
import model.Book;
import model.Member;
import model.Transaction;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

public class TransactionsView extends VBox {

    private final TransactionsController txCtrl = new TransactionsController();
    private final BooksController bkCtrl        = new BooksController();
    private final MembersController mbCtrl       = new MembersController();
    @SuppressWarnings("unused")
    private final MainLayout mainLayout;

    private TabPane tabPane;
    private TableView<Transaction> activeTable, historyTable;
    private Label statusLabel;

    // Issue form
    private ComboBox<Book>   cbBook;
    private ComboBox<Member> cbMember;

    // Return form
    private TableView<Transaction> returnTable;

    public TransactionsView(MainLayout mainLayout) {
        this.mainLayout = mainLayout;
        getStyleClass().add("view-root");
        setPadding(new Insets(32, 36, 32, 36));
        setSpacing(20);
        build();
        refresh();
    }

    private void build() {
        Label title = new Label("Transactions");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Issue books to members and process returns with automatic fine calculation.");
        subtitle.getStyleClass().add("page-subtitle");
        VBox header = new VBox(4, title, subtitle);

        statusLabel = new Label("");
        statusLabel.getStyleClass().add("status-label");
        statusLabel.setWrapText(true);

        tabPane = new TabPane(
            buildIssueTab(),
            buildReturnTab(),
            buildActiveTab(),
            buildHistoryTab()
        );
        tabPane.getStyleClass().add("tab-pane");
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        getChildren().addAll(header, statusLabel, tabPane);
        UiEffects.playEntrance(header, 0);
        UiEffects.playEntrance(statusLabel, 100);
        UiEffects.playEntrance(tabPane, 180);
    }

    // ── Issue Tab ──────────────────────────────────────────────────
    private Tab buildIssueTab() {
        Tab tab = new Tab("📤  Issue Book");

        Label lbBook   = formLabel("Select Book");
        Label lbMember = formLabel("Select Member");

        cbBook   = new ComboBox<>();
        cbBook.setPromptText("Choose a book…");
        cbBook.setMaxWidth(Double.MAX_VALUE);
        cbBook.getStyleClass().add("combo-box");
        cbBook.setPromptText("Choose a book");

        cbMember = new ComboBox<>();
        cbMember.setPromptText("Choose a member…");
        cbMember.setMaxWidth(Double.MAX_VALUE);
        cbMember.getStyleClass().add("combo-box");
        cbMember.setPromptText("Choose a member");

        Button btnIssue = new Button("📤  Issue Book");
        btnIssue.getStyleClass().addAll("btn","btn-accent","btn-large");
        btnIssue.setText("Issue Book");
        btnIssue.setOnAction(e -> handleIssue());

        Label infoLbl = new Label("ℹ  Default loan period: 14 days  |  Fine: ₹5/day after due date");
        infoLbl.getStyleClass().add("info-label");
        infoLbl.setText("Default loan period: 14 days | Fine: Rs 5 per day after the due date");

        GridPane grid = new GridPane();
        grid.setHgap(16); grid.setVgap(14);
        grid.setPadding(new Insets(28));
        grid.add(lbBook,   0,0); grid.add(cbBook,   1,0);
        grid.add(lbMember, 0,1); grid.add(cbMember, 1,1);
        grid.add(infoLbl,  0,2,2,1);
        grid.add(btnIssue, 1,3);

        ColumnConstraints cc1 = new ColumnConstraints(130);
        ColumnConstraints cc2 = new ColumnConstraints(); cc2.setHgrow(Priority.ALWAYS); cc2.setMaxWidth(400);
        grid.getColumnConstraints().addAll(cc1, cc2);

        VBox content = new VBox(grid);
        content.setPadding(new Insets(10));
        tab.setContent(content);
        return tab;
    }

    // ── Return Tab ─────────────────────────────────────────────────
    private Tab buildReturnTab() {
        Tab tab = new Tab("📥  Return Book");

        Label hint = new Label("Select an issued transaction below and click Return:");
        hint.getStyleClass().add("page-subtitle");

        returnTable = buildTransactionTable(false);

        Button btnReturn = new Button("📥  Process Return");
        btnReturn.getStyleClass().addAll("btn","btn-warning","btn-large");
        btnReturn.setText("Process Return");
        btnReturn.setOnAction(e -> handleReturn());

        VBox content = new VBox(12, hint, returnTable, btnReturn);
        content.setPadding(new Insets(18));
        VBox.setVgrow(returnTable, Priority.ALWAYS);
        tab.setContent(content);
        return tab;
    }

    // ── Active Loans Tab ───────────────────────────────────────────
    private Tab buildActiveTab() {
        Tab tab = new Tab("🔵  Active Loans");
        Button btnRefresh = new Button("↻  Refresh");
        btnRefresh.getStyleClass().addAll("btn","btn-secondary");
        btnRefresh.setText("Refresh");
        btnRefresh.setOnAction(e -> refreshActiveTable());

        activeTable = buildTransactionTable(true);

        VBox content = new VBox(10, btnRefresh, activeTable);
        content.setPadding(new Insets(18));
        VBox.setVgrow(activeTable, Priority.ALWAYS);
        tab.setContent(content);
        return tab;
    }

    // ── History Tab ────────────────────────────────────────────────
    private Tab buildHistoryTab() {
        Tab tab = new Tab("📋  All History");
        Button btnRefresh = new Button("↻  Refresh");
        btnRefresh.getStyleClass().addAll("btn","btn-secondary");
        btnRefresh.setText("Refresh");
        btnRefresh.setOnAction(e -> refreshHistoryTable());

        historyTable = buildTransactionTable(true);

        VBox content = new VBox(10, btnRefresh, historyTable);
        content.setPadding(new Insets(18));
        VBox.setVgrow(historyTable, Priority.ALWAYS);
        tab.setContent(content);
        return tab;
    }

    @SuppressWarnings("unchecked")
    private TableView<Transaction> buildTransactionTable(boolean includeReturn) {
        TableView<Transaction> tv = new TableView<>();
        tv.getStyleClass().add("data-table");
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tv.setPlaceholder(new Label("No transactions found."));

        TableColumn<Transaction,Integer> colId   = txCol("ID",         "id",         60);
        TableColumn<Transaction,String>  colBook = txCol("Book",       "bookTitle",  220);
        TableColumn<Transaction,String>  colMem  = txCol("Member",     "memberName", 160);
        TableColumn<Transaction,String>  colIss  = txCol("Issued",     "issueDate",  110);
        TableColumn<Transaction,String>  colDue  = txCol("Due",        "dueDate",    110);

        // Status badge
        TableColumn<Transaction,String> colStat = new TableColumn<>("Status");
        colStat.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStat.setPrefWidth(90);
        colStat.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String val, boolean empty) {
                super.updateItem(val, empty);
                if (empty || val == null) { setText(null); setStyle(""); return; }
                setText(val);
                setStyle(switch (val) {
                    case "Issued"   -> "-fx-text-fill: #6C63FF; -fx-font-weight:bold;";
                    case "Returned" -> "-fx-text-fill: #4CAF50; -fx-font-weight:bold;";
                    default         -> "";
                });
            }
        });

        TableColumn<Transaction,Double> colFine = new TableColumn<>("Fine (₹)");
        colFine.setCellValueFactory(new PropertyValueFactory<>("fineAmount"));
        colFine.setPrefWidth(80);
        colFine.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Double val, boolean empty) {
                super.updateItem(val, empty);
                if (empty || val == null) { setText(null); setStyle(""); return; }
                setText(String.format("%.2f", val));
                setStyle(val > 0 ? "-fx-text-fill: #FF5252;" : "");
            }
        });

        tv.getColumns().addAll(colId, colBook, colMem, colIss, colDue, colStat, colFine);

        if (includeReturn) {
            TableColumn<Transaction,String> colRet = txCol("Returned", "returnDate", 110);
            tv.getColumns().add(colRet);
        }

        return tv;
    }

    private <T> TableColumn<Transaction, T> txCol(String header, String prop, double width) {
        TableColumn<Transaction, T> c = new TableColumn<>(header);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setPrefWidth(width);
        return c;
    }

    public void refresh() {
        // Refresh combo boxes
        cbBook.setItems(bkCtrl.getAllBooks().filtered(b -> b.getAvailableCopies() > 0));
        cbMember.setItems(mbCtrl.getAllMembers().filtered(m -> "Active".equals(m.getStatus())));

        refreshReturnTable();
        refreshActiveTable();
        refreshHistoryTable();
    }

    private void refreshReturnTable() {
        returnTable.setItems(txCtrl.getActiveTransactions());
    }

    private void refreshActiveTable() {
        activeTable.setItems(txCtrl.getActiveTransactions());
    }

    private void refreshHistoryTable() {
        historyTable.setItems(txCtrl.getAllTransactions());
    }

    private void handleIssue() {
        Book book     = cbBook.getValue();
        Member member = cbMember.getValue();
        if (book == null)   { showStatus("⚠  Please select a book.", false); return; }
        if (member == null) { showStatus("⚠  Please select a member.", false); return; }

        String result = txCtrl.issueBook(book, member);
        boolean ok = result.startsWith("SUCCESS");
        showStatus(result, ok);
        if (ok) { cbBook.setValue(null); cbMember.setValue(null); refresh(); }
    }

    private void handleReturn() {
        Transaction tx = returnTable.getSelectionModel().getSelectedItem();
        if (tx == null) { showStatus("⚠  Select a transaction to return.", false); return; }

        String result = txCtrl.returnBook(tx);
        boolean ok = result.startsWith("SUCCESS");
        showStatus(result, ok);
        if (ok) { refresh(); }
    }

    private Label formLabel(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("form-label");
        return l;
    }

    private void showStatus(String msg, boolean success) {
        statusLabel.setText(msg);
        statusLabel.getStyleClass().removeAll("status-success","status-error");
        statusLabel.getStyleClass().add(success ? "status-success" : "status-error");
    }
}
