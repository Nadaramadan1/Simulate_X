package app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        // Create the main controller
        MainController controller = new MainController();

        // Create the dashboard
        Parent root = controller.createDashboard();

        // Create the scene
        Scene scene = new Scene(root, 1200, 750);

        // Load CSS
        String css = getClass()
                .getResource("/css/style.css")
                .toExternalForm();

        scene.getStylesheets().add(css);

        // Configure the main window
        stage.setTitle("SIMULATE X | Simulation Platform");
        stage.setScene(scene);

        stage.setMinWidth(1000);
        stage.setMinHeight(650);

        stage.centerOnScreen();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}