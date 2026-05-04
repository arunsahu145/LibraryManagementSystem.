package view;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.util.Duration;

public class MainLayout extends BorderPane {

    private final StackPane contentArea = new StackPane();
    private final VBox sidebar = new VBox();

    private Label activeNavLabel = null;

    private Label navDashboard, navBooks, navMembers, navTransactions;

    private DashboardView dashboardView;
    private BooksView booksView;
    private MembersView membersView;
    private TransactionsView transactionsView;

    public MainLayout() {
        getStyleClass().add("main-layout");
        buildSidebar();
        buildContent();
        setLeft(sidebar);
        setCenter(contentArea);

        // Show dashboard on startup
        showDashboard();
    }

    private void buildSidebar() {
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(244);
        sidebar.setSpacing(8);
        sidebar.setPadding(new Insets(0, 0, 24, 0));

        // Logo area
        VBox logoBox = new VBox(4);
        logoBox.getStyleClass().add("sidebar-logo");
        logoBox.setPadding(new Insets(28, 20, 24, 20));
        Label logoIcon = new Label("📚");
        logoIcon.setStyle("-fx-font-size: 32px;");
        logoIcon.setText("LS");
        logoIcon.getStyleClass().add("logo-mark");
        Label logoText = new Label("LibrarySys");
        logoText.getStyleClass().add("logo-text");
        Label logoSub = new Label("Reading room control center");
        logoSub.getStyleClass().add("logo-sub");
        logoBox.getChildren().addAll(logoIcon, logoText, logoSub);

        // Divider
        Region div = new Region();
        div.getStyleClass().add("sidebar-divider");
        div.setPrefHeight(1);
        VBox.setMargin(div, new Insets(0, 16, 8, 16));

        Label navHeading = new Label("NAVIGATION");
        navHeading.getStyleClass().add("nav-heading");
        VBox.setMargin(navHeading, new Insets(4, 20, 4, 20));

        navDashboard    = buildNavItem("🏠", "Dashboard");
        navBooks        = buildNavItem("📖", "Books");
        navMembers      = buildNavItem("👥", "Members");
        navTransactions = buildNavItem("🔄", "Transactions");

        navDashboard.setText("OVERVIEW\nDashboard");
        navBooks.setText("CATALOG\nBooks");
        navMembers.setText("PEOPLE\nMembers");
        navTransactions.setText("DESK\nTransactions");

        navDashboard.setOnMouseClicked(e -> showDashboard());
        navBooks.setOnMouseClicked(e -> showBooks());
        navMembers.setOnMouseClicked(e -> showMembers());
        navTransactions.setOnMouseClicked(e -> showTransactions());

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label version = new Label("Crafted for daily circulation");
        version.getStyleClass().add("sidebar-version");
        VBox.setMargin(version, new Insets(0, 20, 0, 20));

        sidebar.getChildren().addAll(
            logoBox, div, navHeading,
            navDashboard, navBooks, navMembers, navTransactions,
            spacer, version
        );
    }

    private Label buildNavItem(String icon, String text) {
        Label lbl = new Label(icon + "\n" + text);
        lbl.getStyleClass().add("nav-item");
        lbl.setMaxWidth(Double.MAX_VALUE);
        lbl.setPadding(new Insets(14, 18, 14, 18));
        lbl.setOnMouseEntered(e -> {
            if (lbl != activeNavLabel) lbl.getStyleClass().add("nav-item-hover");
        });
        lbl.setOnMouseExited(e -> {
            if (lbl != activeNavLabel) lbl.getStyleClass().remove("nav-item-hover");
        });
        UiEffects.addHoverLift(lbl, -4);
        return lbl;
    }

    private void buildContent() {
        contentArea.getStyleClass().add("content-area");
        contentArea.setAlignment(Pos.TOP_LEFT);
        contentArea.setPadding(new Insets(18));
    }

    private void setActiveNav(Label nav) {
        if (activeNavLabel != null) {
            activeNavLabel.getStyleClass().removeAll("nav-item-active", "nav-item-hover");
        }
        activeNavLabel = nav;
        nav.getStyleClass().add("nav-item-active");
    }

    private void switchView(Node view) {
        view.setOpacity(0);
        view.setTranslateY(18);

        if (!contentArea.getChildren().isEmpty()) {
            Node old = contentArea.getChildren().get(0);
            FadeTransition out = new FadeTransition(Duration.millis(180), old);
            out.setFromValue(1);
            out.setToValue(0);
            TranslateTransition oldSlide = new TranslateTransition(Duration.millis(180), old);
            oldSlide.setFromY(0);
            oldSlide.setToY(-10);
            oldSlide.setInterpolator(Interpolator.EASE_IN);
            out.setOnFinished(e -> {
                contentArea.getChildren().setAll(view);
                playViewIn(view);
            });
            new ParallelTransition(out, oldSlide).play();
        } else {
            contentArea.getChildren().setAll(view);
            playViewIn(view);
        }
    }

    private void playViewIn(Node view) {
        FadeTransition in = new FadeTransition(Duration.millis(320), view);
        in.setFromValue(0);
        in.setToValue(1);
        TranslateTransition slide = new TranslateTransition(Duration.millis(420), view);
        slide.setFromY(18);
        slide.setToY(0);
        slide.setInterpolator(Interpolator.EASE_BOTH);
        new ParallelTransition(in, slide).play();
    }

    public void showDashboard() {
        setActiveNav(navDashboard);
        if (dashboardView == null) dashboardView = new DashboardView(this);
        else dashboardView.refresh();
        switchView(dashboardView);
    }

    public void showBooks() {
        setActiveNav(navBooks);
        if (booksView == null) booksView = new BooksView();
        else booksView.refresh();
        switchView(booksView);
    }

    public void showMembers() {
        setActiveNav(navMembers);
        if (membersView == null) membersView = new MembersView();
        else membersView.refresh();
        switchView(membersView);
    }

    public void showTransactions() {
        setActiveNav(navTransactions);
        if (transactionsView == null) transactionsView = new TransactionsView(this);
        else transactionsView.refresh();
        switchView(transactionsView);
    }
}
