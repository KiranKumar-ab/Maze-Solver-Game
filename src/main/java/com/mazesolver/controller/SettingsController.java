package com.mazesolver.controller;

import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import com.mazesolver.view.ColorScheme;
import com.mazesolver.util.Constants;

/**
 * Controller for game settings/configuration screen
 */
public class SettingsController {
    
    private final Stage stage;
    private final VBox view;
    private final boolean isNewGame;
    
    private Spinner<Integer> mazeSizeSpinner;
    private Spinner<Integer> destinationsSpinner;
    private TextField usernameField;
    
    public SettingsController(Stage stage, boolean isNewGame) {
        this.stage = stage;
        this.isNewGame = isNewGame;
        this.view = createView();
    }
    
    private VBox createView() {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(50));
        root.setStyle("-fx-background-color: " + toHex(ColorScheme.BACKGROUND));
        
        Label title = new Label(isNewGame ? "New Game Settings" : "Settings");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + 
                      toHex(ColorScheme.TEXT_PRIMARY));
        
        // Settings grid
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(15);
        grid.setAlignment(Pos.CENTER);
        
        // Username
        Label usernameLabel = new Label("Username:");
        usernameLabel.setStyle("-fx-text-fill: " + toHex(ColorScheme.TEXT_PRIMARY) + 
                              "; -fx-font-size: 16px;");
        usernameField = new TextField("Player");
        usernameField.setPrefWidth(200);
        
        // Maze size
        Label sizeLabel = new Label("Maze Size:");
        sizeLabel.setStyle("-fx-text-fill: " + toHex(ColorScheme.TEXT_PRIMARY) + 
                          "; -fx-font-size: 16px;");
        mazeSizeSpinner = new Spinner<>(
            Constants.MIN_MAZE_SIZE, 
            Constants.MAX_MAZE_SIZE, 
            Constants.DEFAULT_MAZE_SIZE
        );
        mazeSizeSpinner.setEditable(true);
        
        // Number of destinations
        Label destsLabel = new Label("Destinations:");
        destsLabel.setStyle("-fx-text-fill: " + toHex(ColorScheme.TEXT_PRIMARY) + 
                           "; -fx-font-size: 16px;");
        destinationsSpinner = new Spinner<>(1, 10, 3);
        destinationsSpinner.setEditable(true);
        
        grid.add(usernameLabel, 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(sizeLabel, 0, 1);
        grid.add(mazeSizeSpinner, 1, 1);
        grid.add(destsLabel, 0, 2);
        grid.add(destinationsSpinner, 1, 2);
        
        // Buttons
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        
        if (isNewGame) {
            Button startBtn = createButton("Start Game");
            Button backBtn = createButton("Back");
            
            startBtn.setOnAction(e -> startGame());
            backBtn.setOnAction(e -> returnToMenu());
            
            buttonBox.getChildren().addAll(startBtn, backBtn);
        } else {
            Button saveBtn = createButton("Save");
            Button backBtn = createButton("Back");
            
            saveBtn.setOnAction(e -> saveSettings());
            backBtn.setOnAction(e -> returnToMenu());
            
            buttonBox.getChildren().addAll(saveBtn, backBtn);
        }
        
        root.getChildren().addAll(title, grid, buttonBox);
        return root;
    }
    
    private Button createButton(String text) {
        Button btn = new Button(text);
        btn.setPrefWidth(200);
        btn.setPrefHeight(40);
        btn.setStyle("-fx-font-size: 14px; -fx-background-color: " + 
                    toHex(ColorScheme.BUTTON_PRIMARY) + "; -fx-text-fill: white;");
        return btn;
    }
    
    private void startGame() {
        int mazeSize = mazeSizeSpinner.getValue();
        int numDestinations = destinationsSpinner.getValue();
        String username = usernameField.getText();
        
        if (username.trim().isEmpty()) {
            showError("Please enter a username");
            return;
        }
        
        GameController gameCtrl = new GameController(stage, mazeSize, numDestinations);
        Scene scene = new Scene(gameCtrl.getView(), 
                              Constants.WINDOW_WIDTH, 
                              Constants.WINDOW_HEIGHT);
        
        // CRITICAL: Add scene-level key handler
        scene.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, event -> {
            System.out.println("Scene captured key: " + event.getCode());
        });
        
        stage.setScene(scene);
        
        // Start game loop AFTER scene is set
        javafx.application.Platform.runLater(() -> {
            gameCtrl.start();
        });
    }
    
    private void saveSettings() {
        // Save settings logic here
        returnToMenu();
    }
    
    private void returnToMenu() {
        MainMenuController menuCtrl = new MainMenuController(stage);
        Scene scene = new Scene(menuCtrl.getView(), 
                              Constants.WINDOW_WIDTH, 
                              Constants.WINDOW_HEIGHT);
        stage.setScene(scene);
    }
    
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private String toHex(javafx.scene.paint.Color color) {
        return String.format("#%02X%02X%02X",
            (int)(color.getRed() * 255),
            (int)(color.getGreen() * 255),
            (int)(color.getBlue() * 255));
    }
    
    public VBox getView() {
        return view;
    }
}
