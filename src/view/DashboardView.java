package view;

import controller.DashboardController;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.util.List;

public class DashboardView extends VBox {

    private final DashboardController ctrl = new DashboardController();
    private final MainLayout mainLayout;

    private Label totalBooksVal, totalMembersVal, activeLoansVal, overdueVal;
    private VBox recentList, overdueList;

    public DashboardView(MainLayout mainLayout) {
        this.mainLayout = mainLayout;
        getStyleClass().add("view-root");
        setPadding(new Insets(32, 36, 32, 36));
        setSpacing(28);
        build();
        refresh();
    }

    private void build() {
        // Header
        Label title = new Label("Dashboard");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Welcome back — here's your library at a glance.");
        subtitle.getStyleClass().add("page-subtitle");
        VBox header = new VBox(4, title, subtitle);

        // Stats row
        totalBooksVal   = new Label("-");
        totalMembersVal = new Label("-");
        activeLoansVal  = new Label("-");
        overdueVal      = new Label("-");

        HBox statsRow = new HBox(16,
            statCard("📚", "Total Books",   totalBooksVal,  "accent"),
            statCard("👥", "Members",       totalMembersVal, "success"),
            statCard("🔄", "Active Loans",  activeLoansVal, "warning"),
            statCard("⚠️", "Overdue",       overdueVal,     "danger")
        );
        statsRow.setAlignment(Pos.CENTER_LEFT);
        for (javafx.scene.Node n : statsRow.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        // Quick actions
        Label actTitle = new Label("Quick Actions");
        actTitle.getStyleClass().add("section-title");

        javafx.scene.control.Button btnBooks  = quickBtn("📖  Manage Books",   "btn-accent");
        javafx.scene.control.Button btnMem    = quickBtn("👥  Manage Members", "btn-success");
        javafx.scene.control.Button btnIssue  = quickBtn("🔄  Issue / Return", "btn-warning");

        btnBooks .setOnAction(e -> mainLayout.showBooks());
        btnMem   .setOnAction(e -> mainLayout.showMembers());
        btnIssue .setOnAction(e -> mainLayout.showTransactions());

        HBox actRow = new HBox(12, btnBooks, btnMem, btnIssue);

        VBox actBox = new VBox(10, actTitle, actRow);
        actBox.getStyleClass().add("card");
        actBox.setPadding(new Insets(20, 24, 20, 24));

        // Two-column bottom section
        VBox recentCard = buildRecentCard();
        VBox overdueCard = buildOverdueCard();

        HBox bottomRow = new HBox(20, recentCard, overdueCard);
        HBox.setHgrow(recentCard,  Priority.ALWAYS);
        HBox.setHgrow(overdueCard, Priority.ALWAYS);

        getChildren().addAll(header, statsRow, actBox, bottomRow);
        UiEffects.playEntrance(header, 0);
        stagger(statsRow.getChildren(), 90);
        UiEffects.playEntrance(actBox, 180);
        UiEffects.playEntrance(bottomRow, 260);
    }

    private VBox statCard(String icon, String label, Label valueLabel, String accent) {
        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 28px;");
        Label lbl = new Label(label);
        lbl.getStyleClass().add("stat-label");
        valueLabel.getStyleClass().addAll("stat-value", "stat-" + accent);

        VBox card = new VBox(6, iconLbl, valueLabel, lbl);
        card.getStyleClass().addAll("card", "stat-card");
        card.setPadding(new Insets(20, 22, 20, 22));
        card.setAlignment(Pos.CENTER_LEFT);
        UiEffects.addHoverLift(card, -8);
        return card;
    }

    private VBox buildRecentCard() {
        Label title = new Label("Recent Transactions");
        title.getStyleClass().add("section-title");

        recentList = new VBox(6);
        recentList.getStyleClass().add("activity-list");

        VBox card = new VBox(14, title, recentList);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(20, 24, 20, 24));
        return card;
    }

    private VBox buildOverdueCard() {
        Label title = new Label("⚠️  Overdue Books");
        title.getStyleClass().addAll("section-title", "text-danger");

        overdueList = new VBox(6);
        overdueList.getStyleClass().add("activity-list");

        VBox card = new VBox(14, title, overdueList);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(20, 24, 20, 24));
        return card;
    }

    public void refresh() {
        totalBooksVal.setText(String.valueOf(ctrl.getTotalBooks()));
        totalMembersVal.setText(String.valueOf(ctrl.getTotalMembers()));
        activeLoansVal.setText(String.valueOf(ctrl.getActiveLoans()));
        overdueVal.setText(String.valueOf(ctrl.getOverdueCount()));

        // Recent transactions
        recentList.getChildren().clear();
        List<String[]> recent = ctrl.getRecentTransactions();
        if (recent.isEmpty()) {
            recentList.getChildren().add(emptyRow("No transactions yet"));
        } else {
            for (String[] row : recent) {
                // [status, bookTitle, memberName, issueDate, dueDate, returnDate, fine]
                String icon = "Issued".equals(row[0]) ? "🔵" : "✅";
                String text = icon + "  " + row[1] + "  →  " + row[2];
                String sub  = "Issued: " + row[3] + "  |  Due: " + row[4];
                if (row[5] != null && !row[5].isEmpty()) sub += "  |  Returned: " + row[5];
                recentList.getChildren().add(activityRow(text, sub,
                    "Issued".equals(row[0]) ? "badge-issued" : "badge-returned"));
            }
        }

        // Overdue
        overdueList.getChildren().clear();
        List<String[]> overdue = ctrl.getOverdueItems();
        if (overdue.isEmpty()) {
            overdueList.getChildren().add(emptyRow("✅  No overdue books!"));
        } else {
            for (String[] row : overdue) {
                overdueList.getChildren().add(
                    activityRow("📕  " + row[0], row[1] + "  |  Due: " + row[2], "badge-overdue"));
            }
        }
    }

    private VBox activityRow(String main, String sub, String badgeClass) {
        Label mainLbl = new Label(main);
        mainLbl.getStyleClass().add("activity-main");
        mainLbl.setWrapText(true);
        Label subLbl = new Label(sub);
        subLbl.getStyleClass().add("activity-sub");
        VBox row = new VBox(2, mainLbl, subLbl);
        row.getStyleClass().addAll("activity-row", badgeClass);
        row.setPadding(new Insets(10, 14, 10, 14));
        return row;
    }

    private Label emptyRow(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("empty-label");
        return l;
    }

    private javafx.scene.control.Button quickBtn(String text, String styleClass) {
        javafx.scene.control.Button btn = new javafx.scene.control.Button(text);
        btn.getStyleClass().addAll("btn", styleClass);
        btn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btn, Priority.ALWAYS);
        return btn;
    }

    private void stagger(List<Node> nodes, double startDelay) {
        double delay = startDelay;
        for (Node node : nodes) {
            UiEffects.playEntrance(node, delay);
            delay += 80;
        }
    }
}
