package desktopapps.demo;

import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ScrambleWordGameController {

    // File paths for word lists
    private static final String EASY_WORDS_FILE = "easy_words.txt";
    private static final String MEDIUM_WORDS_FILE = "medium_words.txt";
    private static final String HARD_WORDS_FILE = "hard_words.txt";

    // Lists to store words from files
    private List<String> easyWords = new ArrayList<>();
    private List<String> mediumWords = new ArrayList<>();
    private List<String> hardWords = new ArrayList<>();

    // Indices to track current position in each word list
    private int easyWordIndex = 0;
    private int mediumWordIndex = 0;
    private int hardWordIndex = 0;

    // Game state variables
    private String currentWord;
    private String scrambledWord;
    private int score = 0;
    private int timeRemaining = 60;
    private String difficulty = "Easy";
    private Timeline timer;
    private int currentLevel = 1;
    private int wordsGuessed = 0;
    private int wordsNeededForNextLevel = 5;

    // UI components references
    private Label scrambledLabel;
    private TextField answerField;
    private Label scoreLabel;
    private Label timerLabel;
    private Label messageLabel;
    private Label levelLabel;
    private ProgressBar levelProgress;

    // Stage reference
    private Stage primaryStage;
    private ScrambleWordGameStyle gameStyle;

    /**
     * Initialize the controller with the primary stage and style/view components
     */
    public void initialize(Stage primaryStage, ScrambleWordGameStyle gameStyle) {
        this.primaryStage = primaryStage;
        this.gameStyle = gameStyle;
        loadWordsFromFiles();
    }

    /**
     * Loads word lists from files
     */
    private void loadWordsFromFiles() {
        // Load words from files
        loadWordList(EASY_WORDS_FILE, easyWords);
        loadWordList(MEDIUM_WORDS_FILE, mediumWords);
        loadWordList(HARD_WORDS_FILE, hardWords);

        // Check if any list is empty and add default words if needed
        if (easyWords.isEmpty()) {
            addDefaultEasyWords();
        }

        if (mediumWords.isEmpty()) {
            addDefaultMediumWords();
        }

        if (hardWords.isEmpty()) {
            addDefaultHardWords();
        }
    }

    /**
     * Loads words from a specific file into the provided word list
     */
    private void loadWordList(String filePath, List<String> wordList) {
        File file = new File(filePath);

        // Check if file exists and is readable
        if (!file.exists() || !file.canRead()) {
            System.err.println("Warning: Could not read word file: " + filePath);
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim().toLowerCase();
                if (!line.isEmpty()) {
                    wordList.add(line);
                }
            }
            System.out.println("Loaded " + wordList.size() + " words from " + filePath);
        } catch (IOException e) {
            System.err.println("Error reading word file: " + filePath);
            e.printStackTrace();
        }
    }

    /**
     * Add default easy words as fallback
     */
    private void addDefaultEasyWords() {
        System.out.println("Loading default easy words...");
        String[] easy = {
                "lava", "toys", "rain", "moon", "frog", "mint", "bear", "ring",
                "buzz", "glow", "maze", "hats", "boat", "wink", "cake", "mask",
                "coin", "leaf", "clap", "drum", "duck", "nest", "snow", "sun", "word", "work"
        };
        Collections.addAll(easyWords, easy);
    }

    /**
     * Add default medium words as fallback
     */
    private void addDefaultMediumWords() {
        System.out.println("Loading default medium words...");
        String[] medium = {
                "adventure", "puzzle", "discover", "journey", "planet",
                "computer", "harmony", "wisdom", "software", "language",
                "message", "learning", "playing", "testing", "student", "success",
                "challenge", "morning", "evening", "dancing", "jungle"
        };
        Collections.addAll(mediumWords, medium);
    }

    /**
     * Add default hard words as fallback
     */
    private void addDefaultHardWords() {
        System.out.println("Loading default hard words...");
        String[] hard = {
                "astronaut", "application", "interface", "chocolate",
                "algorithm", "challenge", "difficult", "experience",
                "moonlight", "understanding", "fantastic", "framework",
                "fireworks", "university", "education", "technology",
                "smartphone", "graduation", "management", "treasure"
        };
        Collections.addAll(hardWords, hard);
    }

    /**
     * Starts a new game with current difficulty settings
     */
    public void startGame() {
        // Update timer label
        timerLabel.setText(String.valueOf(timeRemaining));
        // Reset level progress
        levelProgress.setProgress(0);
        levelLabel.setText(String.valueOf(currentLevel));

        // Start the timer
        if (timer != null) {
            timer.stop();
        }

        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            timeRemaining--;
            timerLabel.setText(String.valueOf(timeRemaining));

            // Visual warning when time is low
            if (timeRemaining <= 10) {
                timerLabel.setTextFill(Color.RED);
            } else {
                timerLabel.setTextFill(Color.WHITE);
            }

            if (timeRemaining <= 0) {
                endGame();
            }
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();

        // Get the first word
        getNewWord();
    }

    /**
     * Gets the next word in alphabetical order based on current difficulty
     */
    public void getNewWord() {
        List<String> currentWordList;
        int currentIndex;

        // Select word list and index based on difficulty
        switch (difficulty) {
            case "Medium":
                currentWordList = mediumWords;
                currentIndex = mediumWordIndex;
                break;
            case "Hard":
                currentWordList = hardWords;
                currentIndex = hardWordIndex;
                break;
            default:
                currentWordList = easyWords;
                currentIndex = easyWordIndex;
        }

        // Select the next word in alphabetical order
        if (!currentWordList.isEmpty()) {
            // Reset index if we've reached the end of the list
            if (currentIndex >= currentWordList.size()) {
                currentIndex = 0;
                messageLabel.setText("Starting word list from beginning again!");
            }

            currentWord = currentWordList.get(currentIndex);
            scrambledWord = scrambleWord(currentWord);

            // Update the index for next time
            currentIndex++;

            // Store updated index back to appropriate counter
            switch (difficulty) {
                case "Medium":
                    mediumWordIndex = currentIndex;
                    break;
                case "Hard":
                    hardWordIndex = currentIndex;
                    break;
                default:
                    easyWordIndex = currentIndex;
            }

            // Update UI with scrambled word
            scrambledLabel.setText(scrambledWord);

            // Clear input field and message
            answerField.clear();
            messageLabel.setText("");
            answerField.requestFocus();

            // Animate the word appearance
            gameStyle.animateScrambledWord(scrambledLabel);
        } else {
            messageLabel.setText("No words available for this difficulty!");
        }
    }

    /**
     * Scrambles a word by randomly shuffling its letters
     */
    private String scrambleWord(String word) {
        ArrayList<Character> characters = new ArrayList<>();
        for (char c : word.toCharArray()) {
            characters.add(c);
        }

        // Keep scrambling until we get a different arrangement
        String scrambled;
        do {
            Collections.shuffle(characters);
            StringBuilder builder = new StringBuilder();
            for (char c : characters) {
                builder.append(c);
            }
            scrambled = builder.toString();
        } while (scrambled.equals(word));

        return scrambled;
    }

    /**
     * Checks if the user's answer matches the current word
     */
    public void checkAnswer() {
        String answer = answerField.getText().trim().toLowerCase();

        if (answer.isEmpty()) {
            messageLabel.setText("Please enter an answer!");
            messageLabel.setTextFill(Color.RED);
            return;
        }

        if (answer.equals(currentWord)) {
            // Correct answer
            int points = calculatePoints();
            score += points;
            wordsGuessed++;

            // Update UI
            scoreLabel.setText(String.valueOf(score));
            messageLabel.setText("Correct! +" + points + " points");
            messageLabel.setTextFill(Color.GREEN);

            // Play success animation
            gameStyle.playSuccessAnimation(scoreLabel);

            // Update level progress
            double progress = (double) wordsGuessed / wordsNeededForNextLevel;
            levelProgress.setProgress(progress);

            // Check for level up
            if (wordsGuessed >= wordsNeededForNextLevel) {
                levelUp();
            }

            // Get a new word after a short delay
            PauseTransition pause = new PauseTransition(Duration.millis(500));
            pause.setOnFinished(e -> getNewWord());
            pause.play();
        } else {
            // Wrong answer
            messageLabel.setText("Incorrect. Try again!");
            messageLabel.setTextFill(Color.RED);

            // Shake the answer field
            gameStyle.shakeNode(answerField);
        }
    }

    /**
     * Calculates points based on word difficulty and length
     */
    private int calculatePoints() {
        // Points based on difficulty and word length
        int basePoints = 10;
        int lengthBonus = currentWord.length() * 2;
        int difficultyMultiplier = 1;

        switch (difficulty) {
            case "Medium":
                difficultyMultiplier = 2;
                break;
            case "Hard":
                difficultyMultiplier = 3;
                break;
        }

        return (basePoints + lengthBonus) * difficultyMultiplier;
    }

    /**
     * Handles level advancement
     */
    private void levelUp() {
        currentLevel++;
        wordsGuessed = 0;
        wordsNeededForNextLevel += 5; // Increase the number of words needed for the next level
        levelLabel.setText(String.valueOf(currentLevel));
        levelProgress.setProgress(0); // Reset progress for the new level
        messageLabel.setText("Level Up! Welcome to Level " + currentLevel);
        messageLabel.setTextFill(Color.BLUE);
    }

    /**
     * Shows a hint for the current word
     */
    public void showHint() {
        // Provide a hint by revealing the first letter of the current word
        if (currentWord != null && !currentWord.isEmpty()) {
            String hint = "Hint: The word starts with '" + currentWord.charAt(0) + "'";
            messageLabel.setText(hint);
            messageLabel.setTextFill(Color.ORANGE);
        }
    }

    /**
     * Ends the current game and shows results
     */
    public void endGame() {
        // Stop the timer
        if (timer != null) {
            timer.stop();
        }

        // Show the result scene with final score
        gameStyle.showResultScene(score, currentLevel, wordsGuessed);
    }

    /**
     * Sets up a new game with specified difficulty
     */
    public void setupNewGame(String difficulty) {
        this.difficulty = difficulty;

        // Reset word indices for new game
        easyWordIndex = 0;
        mediumWordIndex = 0;
        hardWordIndex = 0;

        // Set time based on difficulty
        switch (difficulty) {
            case "Medium":
                timeRemaining = 75;
                break;
            case "Hard":
                timeRemaining = 90;
                break;
            default: // Easy
                timeRemaining = 60;
        }

        // Reset game state
        score = 0;
        currentLevel = 1;
        wordsGuessed = 0;
        wordsNeededForNextLevel = 5;

        // Switch to game scene and start
        primaryStage.setScene(gameStyle.getGameScene());
        startGame();
    }

    // Getters and setters for UI components
    public void setScrambledLabel(Label scrambledLabel) {
        this.scrambledLabel = scrambledLabel;
    }

    public void setAnswerField(TextField answerField) {
        this.answerField = answerField;
    }

    public void setScoreLabel(Label scoreLabel) {
        this.scoreLabel = scoreLabel;
    }

    public Label getScoreLabel() {
        return scoreLabel;
    }

    public void setTimerLabel(Label timerLabel) {
        this.timerLabel = timerLabel;
    }

    public void setMessageLabel(Label messageLabel) {
        this.messageLabel = messageLabel;
    }

    public void setLevelLabel(Label levelLabel) {
        this.levelLabel = levelLabel;
    }

    public void setLevelProgress(ProgressBar levelProgress) {
        this.levelProgress = levelProgress;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void stopTimer() {
        if (timer != null) {
            timer.stop();
        }
    }
}