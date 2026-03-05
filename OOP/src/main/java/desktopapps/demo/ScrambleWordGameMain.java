package desktopapps.demo;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main entry point for the Word Scramble game application.
 * Initializes the game controller and launches the application.
 */
public class ScrambleWordGameMain extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Initialize the controller with the primary stage
        ScrambleWordGameController controller = new ScrambleWordGameController();
        ScrambleWordGameStyle gameStyle = new ScrambleWordGameStyle(controller);

        // Set up the game
        controller.initialize(primaryStage, gameStyle);

        // Configure and display the primary stage
        primaryStage.setTitle("Word Scramble");
        primaryStage.setResizable(false);
        primaryStage.setScene(gameStyle.getMenuScene());
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}