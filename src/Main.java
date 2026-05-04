import db.DatabaseManager;
import view.MainLayout;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.File;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        // Initialize DB 
        DatabaseManager.getInstance();

        MainLayout root = new MainLayout();
        Scene scene = new Scene(root, 1280, 760);

        // Load CSS from filesystem first 
        // Fallback to classpath (works when running via run.bat)
        File cssFile = new File("resources/atelier.css");
        if (cssFile.exists()) {
            try {
                scene.getStylesheets().add(cssFile.toURI().toURL().toExternalForm());
            } catch (Exception e) {
                System.err.println("Warning: could not load CSS from filesystem: " + e.getMessage());
            }
        } else {
            var url = getClass().getResource("/atelier.css");
            if (url != null) scene.getStylesheets().add(url.toExternalForm());
            else System.err.println("Warning: styles.css not found.");
        }

        stage.setTitle("Library Management System");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
