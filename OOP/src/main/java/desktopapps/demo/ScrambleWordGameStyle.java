package desktopapps.demo;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.animation.KeyFrame;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.Node;
import javafx.scene.input.KeyCode;

/**
 * Style/View class for the Word Scramble game.
 * Handles UI creation, styling, and animations.
 */
public class ScrambleWordGameStyle {

    // Controller reference
    private ScrambleWordGameController controller;

    // UI scenes
    private Scene menuScene;
    private Scene gameScene;
    private Scene resultScene;

    // Game UI components
    private Label scrambledLabel;
    private TextField answerField;
    private Label scoreLabel;
    private Label timerLabel;
    private Label messageLabel;
    private Label levelLabel;
    private ProgressBar levelProgress;

    /**
     * Constructor for the style class
     */
    public ScrambleWordGameStyle(ScrambleWordGameController controller) {
        this.controller = controller;
        createMenuScene();
        createGameScene();
        createResultScene();
    }

    /**
     * Creates the main menu scene
     */
    private void createMenuScene() {
        // Create menu pane with gradient background
        VBox menuRoot = new VBox(20);
        menuRoot.setAlignment(Pos.CENTER);
        menuRoot.setPadding(new Insets(30));
        menuRoot.setStyle("-fx-background-color: linear-gradient(to bottom, cornflowerblue, darkblue);");

        // Game title with fancy effect
        Text titleText = new Text("WORD SCRAMBLE");
        titleText.setFont(Font.font("Impact", FontWeight.BOLD, 48));
        titleText.setFill(Color.WHITE);

        // Add drop shadow effect to title
        DropShadow dropShadow = new DropShadow();
        dropShadow.setColor(Color.LIGHTBLUE);
        dropShadow.setRadius(15);
        titleText.setEffect(dropShadow);

        // Animate the title
        ScaleTransition st = new ScaleTransition(Duration.millis(2000), titleText);
        st.setFromX(0.8);
        st.setFromY(0.8);
        st.setToX(1.0);
        st.setToY(1.0);
        st.setCycleCount(Timeline.INDEFINITE);
        st.setAutoReverse(true);
        st.play();

        // Create difficulty selection with styled radio buttons
        VBox difficultyBox = new VBox(10);
        difficultyBox.setAlignment(Pos.CENTER_LEFT);
        difficultyBox.setPadding(new Insets(20));
        difficultyBox.setStyle("-fx-background-color: rgba(255, 255, 255, 0.1); -fx-background-radius: 10;");

        Label chooseDifficultyLabel = new Label("SELECT DIFFICULTY:");
        chooseDifficultyLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        chooseDifficultyLabel.setTextFill(Color.WHITE);

        ToggleGroup difficultyToggle = new ToggleGroup();

        RadioButton easyButton = createStyledRadioButton("Easy - Short Words", difficultyToggle);
        RadioButton mediumButton = createStyledRadioButton("Medium - Average Words", difficultyToggle);
        RadioButton hardButton = createStyledRadioButton("Hard - Challenging Words", difficultyToggle);

        // Default selection
        easyButton.setSelected(true);

        difficultyBox.getChildren().addAll(chooseDifficultyLabel, easyButton, mediumButton, hardButton);

        // Create start game button with hover effect
        Button startButton = new Button("START GAME");
        startButton.setPrefWidth(200);
        startButton.setPrefHeight(50);
        startButton.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        startButton.setStyle("-fx-background-color: #132257; -fx-text-fill: white; -fx-background-radius: 25;");

        // Hover effect for start button
        startButton.setOnMouseEntered(e -> {
            startButton.setStyle("-fx-background-color: #005A9C; -fx-text-fill: white; -fx-background-radius: 25; -fx-cursor: hand;");
            startButton.setEffect(new Glow(0.4));
        });

        startButton.setOnMouseExited(e -> {
            startButton.setStyle("-fx-background-color: #132257; -fx-text-fill: white; -fx-background-radius: 25;");
            startButton.setEffect(null);
        });

        // Handle start game button action
        startButton.setOnAction(e -> {
            // Set difficulty based on selection
            String selectedDifficulty;
            if (mediumButton.isSelected()) {
                selectedDifficulty = "Medium";
            } else if (hardButton.isSelected()) {
                selectedDifficulty = "Hard";
            } else {
                selectedDifficulty = "Easy";
            }

            controller.setupNewGame(selectedDifficulty);
        });

        // Create instructions button
        Button instructionsButton = new Button("HOW TO PLAY");
        instructionsButton.setPrefWidth(200);
        instructionsButton.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        instructionsButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-background-radius: 25;");

        // Hover effect for instructions button
        instructionsButton.setOnMouseEntered(e -> {
            instructionsButton.setStyle("-fx-background-color: #0b7dda; -fx-text-fill: white; -fx-background-radius: 25; -fx-cursor: hand;");
            instructionsButton.setEffect(new Glow(0.4));
        });

        instructionsButton.setOnMouseExited(e -> {
            instructionsButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-background-radius: 25;");
            instructionsButton.setEffect(null);
        });

        // Show instructions in an alert
        instructionsButton.setOnAction(e -> {
            Alert instructionsAlert = new Alert(Alert.AlertType.INFORMATION);
            instructionsAlert.setTitle("How to Play");
            instructionsAlert.setHeaderText("Word Scramble Challenge");
            instructionsAlert.setContentText(
                    "1. You'll be presented with scrambled words\n" +
                            "2. Unscramble the letters to find the correct word\n" +
                            "3. Type your answer and press Enter or click Check\n" +
                            "4. Score points based on word difficulty and length\n" +
                            "5. Complete words to advance to higher levels\n" +
                            "6. Beat the timer to maximize your score!"
            );
            instructionsAlert.showAndWait();
        });

        // Add all elements to menu root
        menuRoot.getChildren().addAll(
                titleText,
                new Separator(),
                difficultyBox,
                startButton,
                instructionsButton
        );

        // Create scene
        menuScene = new Scene(menuRoot, 600, 500);
    }

    /**
     * Creates a styled radio button
     */
    private RadioButton createStyledRadioButton(String text, ToggleGroup group) {
        RadioButton radioButton = new RadioButton(text);
        radioButton.setToggleGroup(group);
        radioButton.setTextFill(Color.WHITE);
        radioButton.setFont(Font.font("Arial", 16));
        return radioButton;
    }

    /**
     * Creates the main game scene
     */
    private void createGameScene() {
        // Create game pane with gradient background
        BorderPane gameRoot = new BorderPane();
        gameRoot.setStyle("-fx-background-color: linear-gradient(to bottom, #1034A6, #5072A7);");

        // Create top panel with game info
        HBox topPanel = new HBox(30);
        topPanel.setAlignment(Pos.CENTER);
        topPanel.setPadding(new Insets(15, 0, 10, 0));

        // Create score display
        VBox scoreBox = new VBox(5);
        scoreBox.setAlignment(Pos.CENTER);
        Label scoreTitleLabel = new Label("SCORE");
        scoreTitleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        scoreTitleLabel.setTextFill(Color.WHITE);

        scoreLabel = new Label("0");
        scoreLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        scoreLabel.setTextFill(Color.WHITE);
        scoreBox.getChildren().addAll(scoreTitleLabel, scoreLabel);

        // Create level display
        VBox levelBox = new VBox(5);
        levelBox.setAlignment(Pos.CENTER);
        Label levelTitleLabel = new Label("LEVEL");
        levelTitleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        levelTitleLabel.setTextFill(Color.WHITE);

        levelLabel = new Label("1");
        levelLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        levelLabel.setTextFill(Color.WHITE);
        levelBox.getChildren().addAll(levelTitleLabel, levelLabel);

        // Create timer display
        VBox timerBox = new VBox(5);
        timerBox.setAlignment(Pos.CENTER);
        Label timerTitleLabel = new Label("TIME");
        timerTitleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        timerTitleLabel.setTextFill(Color.WHITE);

        timerLabel = new Label("60");
        timerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        timerLabel.setTextFill(Color.WHITE);
        timerBox.getChildren().addAll(timerTitleLabel, timerLabel);

        topPanel.getChildren().addAll(scoreBox, levelBox, timerBox);

        // Create progress bar for level advancement
        VBox progressBox = new VBox(5);
        progressBox.setPadding(new Insets(0, 20, 10, 20));

        Label progressTitle = new Label("Progress to Next Level");
        progressTitle.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        progressTitle.setTextFill(Color.WHITE);

        levelProgress = new ProgressBar(0);
        levelProgress.setPrefWidth(Double.MAX_VALUE);
        levelProgress.setStyle("-fx-accent: #4CAF50;");

        progressBox.getChildren().addAll(progressTitle, levelProgress);

        // Create central game area with card-like appearance
        VBox gameArea = new VBox(20);
        gameArea.setAlignment(Pos.CENTER);
        gameArea.setPadding(new Insets(20));
        gameArea.setStyle("-fx-background-color: rgba(255, 255, 255, 0.8); -fx-background-radius: 15;");
        gameArea.setMaxWidth(500);
        gameArea.setMaxHeight(300);

        // Create scrambled word display with letter blocks
        HBox letterBlocksBox = new HBox(10);
        letterBlocksBox.setAlignment(Pos.CENTER);

        scrambledLabel = new Label("");
        scrambledLabel.setFont(Font.font("Courier New", FontWeight.BOLD, 36));
        scrambledLabel.setTextFill(Color.DARKBLUE);

        letterBlocksBox.getChildren().add(scrambledLabel);

        // Input field for answer
        answerField = new TextField();
        answerField.setPromptText("Type your answer here");
        answerField.setFont(Font.font("Arial", 18));
        answerField.setMaxWidth(300);
        answerField.setAlignment(Pos.CENTER);
        answerField.setStyle("-fx-background-radius: 10;");
        answerField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                controller.checkAnswer();
            }
        });

        // Feedback message
        messageLabel = new Label("");
        messageLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        // Game actions
        HBox actionBox = new HBox(15);
        actionBox.setAlignment(Pos.CENTER);

        Button checkButton = new Button("CHECK");
        checkButton.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        checkButton.setStyle("-fx-background-color: #3FFF00; -fx-text-fill: white; -fx-background-radius: 5;");
        checkButton.setOnAction(e -> controller.checkAnswer());

        Button hintButton = new Button("HINT");
        hintButton.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        hintButton.setStyle("-fx-background-color: #FFD700; -fx-text-fill: white; -fx-background-radius: 5;");
        hintButton.setOnAction(e -> controller.showHint());

        Button skipButton = new Button("SKIP");
        skipButton.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        skipButton.setStyle("-fx-background-color: #E62020; -fx-text-fill: white; -fx-background-radius: 5;");
        skipButton.setOnAction(e -> controller.getNewWord());

        actionBox.getChildren().addAll(checkButton, hintButton, skipButton);

        // Add all elements to game area
        gameArea.getChildren().addAll(letterBlocksBox, answerField, messageLabel, actionBox);

        // Create bottom panel with menu button
        HBox bottomPanel = new HBox();
        bottomPanel.setAlignment(Pos.CENTER);
        bottomPanel.setPadding(new Insets(50));

        Button menuButton = new Button("Back to Menu");
        menuButton.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        menuButton.setStyle("-fx-background-color: #005A9C; -fx-text-fill: white; -fx-background-radius: 15;");
        menuButton.setOnAction(e -> {
            controller.stopTimer();
            Stage primaryStage = (Stage) menuButton.getScene().getWindow();
            primaryStage.setScene(menuScene);
        });

        bottomPanel.getChildren().add(menuButton);

        // Add panels to root layout
        gameRoot.setTop(topPanel);
        gameRoot.setCenter(gameArea);
        gameRoot.setBottom(bottomPanel);
        gameRoot.setMargin(gameArea, new Insets(0, 20, 0, 20));

        // Pass UI component references to controller
        controller.setScrambledLabel(scrambledLabel);
        controller.setAnswerField(answerField);
        controller.setScoreLabel(scoreLabel);
        controller.setTimerLabel(timerLabel);
        controller.setMessageLabel(messageLabel);
        controller.setLevelLabel(levelLabel);
        controller.setLevelProgress(levelProgress);

        // Create scene
        gameScene = new Scene(gameRoot, 600, 500);
    }

    /**
     * Creates the game over/results scene
     */
    private void createResultScene() {
        // Create result pane with celebration background
        VBox resultRoot = new VBox(20);
        resultRoot.setAlignment(Pos.CENTER);
        resultRoot.setPadding(new Insets(30));
        resultRoot.setStyle("-fx-background-color: linear-gradient(to bottom, #082567, #000000);");

        // Game over title with animation
        Text gameOverText = new Text("GAME OVER");
        gameOverText.setFont(Font.font("Impact", FontWeight.BOLD, 48));
        gameOverText.setFill(Color.GOLD);

        // Add glow effect to game over text
        Glow glow = new Glow();
        glow.setLevel(0.8);
        gameOverText.setEffect(glow);

        // Final score display
        VBox finalScoreBox = new VBox(10);
        finalScoreBox.setAlignment(Pos.CENTER);
        finalScoreBox.setPadding(new Insets(20));
        finalScoreBox.setStyle("-fx-background-color: rgba(255, 255, 255, 0.1); -fx-background-radius: 15;");

        Label finalScoreTitle = new Label("FINAL SCORE");
        finalScoreTitle.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        finalScoreTitle.setTextFill(Color.WHITE);

        Label finalScoreLabel = new Label("0");
        finalScoreLabel.setId("finalScore");
        finalScoreLabel.setFont(Font.font("Arial", FontWeight.BOLD, 64));
        finalScoreLabel.setTextFill(Color.ORANGE);

        Label finalLevelLabel = new Label("Level Achieved: 1");
        finalLevelLabel.setId("finalLevel");
        finalLevelLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        finalLevelLabel.setTextFill(Color.LIGHTGRAY);

        Label wordsGuessedLabel = new Label("Words Guessed: 0");
        wordsGuessedLabel.setId("wordsGuessed");
        wordsGuessedLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        wordsGuessedLabel.setTextFill(Color.LIGHTGRAY);

        finalScoreBox.getChildren().addAll(finalScoreTitle, finalScoreLabel, finalLevelLabel, wordsGuessedLabel);

        // Action buttons
        HBox actionBox = new HBox(20);
        actionBox.setAlignment(Pos.CENTER);

        Button playAgainButton = new Button("PLAY AGAIN");
        playAgainButton.setPrefWidth(150);
        playAgainButton.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        playAgainButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 25;");

        // Play again button action and hover effect
        playAgainButton.setOnAction(e -> {
            controller.setupNewGame(controller.getDifficulty());
        });

        playAgainButton.setOnMouseEntered(e -> {
            playAgainButton.setStyle("-fx-background-color: #45a049; -fx-text-fill: white; -fx-background-radius: 25; -fx-cursor: hand;");
            playAgainButton.setEffect(new Glow(0.4));
        });

        playAgainButton.setOnMouseExited(e -> {
            playAgainButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 25;");
            playAgainButton.setEffect(null);
        });

        Button menuButton = new Button("MAIN MENU");
        menuButton.setPrefWidth(150);
        menuButton.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        menuButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-background-radius: 25;");

        // Menu button action and hover effect
        menuButton.setOnAction(e -> {
            Stage primaryStage = (Stage) menuButton.getScene().getWindow();
            primaryStage.setScene(menuScene);
        });

        menuButton.setOnMouseEntered(e -> {
            menuButton.setStyle("-fx-background-color: #0b7dda; -fx-text-fill: white; -fx-background-radius: 25; -fx-cursor: hand;");
            menuButton.setEffect(new Glow(0.4));
        });

        menuButton.setOnMouseExited(e -> {
            menuButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-background-radius: 25;");
            menuButton.setEffect(null);
        });

        actionBox.getChildren().addAll(playAgainButton, menuButton);

        // Add all elements to result root
        resultRoot.getChildren().addAll(gameOverText, finalScoreBox, actionBox);

        // Create scene
        resultScene = new Scene(resultRoot, 600, 500);
    }

    /**
     * Shows the result scene with final game statistics
     */
    public void showResultScene(int score, int level, int wordsGuessed) {
        Stage primaryStage = (Stage) scrambledLabel.getScene().getWindow();

        // Update final score and level in result scene
        Label finalScoreLabel = (Label) resultScene.lookup("#finalScore");
        finalScoreLabel.setText(String.valueOf(score));

        Label finalLevelLabel = (Label) resultScene.lookup("#finalLevel");
        finalLevelLabel.setText("Level Achieved: " + level);

        Label wordsGuessedLabel = (Label) resultScene.lookup("#wordsGuessed");
        wordsGuessedLabel.setText("Words Guessed: " + wordsGuessed);

        primaryStage.setScene(resultScene);
    }

    /**
     * Creates a fade-in animation for the scrambled word
     */
    public void animateScrambledWord(Label scrambledLabel) {
        FadeTransition ft = new FadeTransition(Duration.millis(300), scrambledLabel);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        ft.play();
    }

    /**
     * Creates a success animation when the player guesses correctly
     */
    public void playSuccessAnimation(Label scoreLabel) {
        // Flash the score label
        Timeline flashTimeline = new Timeline(
                new KeyFrame(Duration.ZERO, e -> scoreLabel.setTextFill(Color.GREEN)),
                new KeyFrame(Duration.millis(200), e -> scoreLabel.setTextFill(Color.WHITE)),
                new KeyFrame(Duration.millis(400), e -> scoreLabel.setTextFill(Color.GREEN)),
                new KeyFrame(Duration.millis(600), e -> scoreLabel.setTextFill(Color.WHITE))
        );
        flashTimeline.play();
    }

    /**
     * Creates a shake animation for UI nodes (used for incorrect answers)
     */
    public void shakeNode(Node node) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(50), node);
        tt.setFromX(0);
        tt.setByX(10);
        tt.setCycleCount(6);
        tt.setAutoReverse(true);
        tt.play();
    }

    /**
     * Get menu scene
     */
    public Scene getMenuScene() {
        return menuScene;
    }

    /**
     * Get game scene
     */
    public Scene getGameScene() {
        return gameScene;
    }

    /**
     * Get result scene
     */
    public Scene getResultScene() {
        return resultScene;
    }
}