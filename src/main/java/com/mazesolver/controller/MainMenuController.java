package com.mazesolver.controller;

import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.Scene;
import com.mazesolver.view.ColorScheme;
import com.mazesolver.util.Constants;
import com.mazesolver.util.MazeFileHandler;
import com.mazesolver.model.Maze;

/**
 * Controller for main menu screen
 */
public class MainMenuController {
    
    private final Stage stage;
    private final VBox view;
    
    public MainMenuController(Stage stage) {
        this.stage = stage;
        this.view = createView();
    }
    
    private VBox createView() {
        VBox root = new VBox(30);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(50));
        root.setStyle("-fx-background-color: " + toHex(ColorScheme.BACKGROUND));
        
        // Title
        Label title = new Label("MAZE SOLVER");
        title.setStyle("-fx-font-size: 48px; -fx-font-weight: bold; -fx-text-fill: " + 
                      toHex(ColorScheme.TEXT_PRIMARY));
        
        Label subtitle = new Label("Routing Algorithms Visualization");
        subtitle.setStyle("-fx-font-size: 18px; -fx-text-fill: " + 
                         toHex(ColorScheme.TEXT_SECONDARY));
        
        // Buttons
        Button newGameBtn = createButton("New Game");
        Button loadMazeBtn = createButton("Load Maze");
        Button settingsBtn = createButton("Settings");
//        Button highScoresBtn = createButton("High Scores");
        Button exitBtn = createButton("Exit");
        
        newGameBtn.setOnAction(e -> startNewGame());
        loadMazeBtn.setOnAction(e -> loadMaze());
        settingsBtn.setOnAction(e -> openSettings());
//        highScoresBtn.setOnAction(e -> showHighScores());
        exitBtn.setOnAction(e -> stage.close());
        
        VBox buttonBox = new VBox(15);
        buttonBox.setAlignment(Pos.CENTER);
//        buttonBox.getChildren().addAll(newGameBtn, loadMazeBtn, settingsBtn, 
//                                       highScoresBtn, exitBtn);
	buttonBox.getChildren().addAll(newGameBtn, loadMazeBtn, settingsBtn, exitBtn);

        root.getChildren().addAll(title, subtitle, buttonBox);
        return root;
    }
    
    private Button createButton(String text) {
        Button btn = new Button(text);
        btn.setPrefWidth(300);
        btn.setPrefHeight(50);
        btn.setStyle("-fx-font-size: 16px; -fx-background-color: " + 
                    toHex(ColorScheme.BUTTON_PRIMARY) + "; -fx-text-fill: white;");
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-font-size: 16px; -fx-background-color: " + 
                                                toHex(ColorScheme.BUTTON_HOVER) + "; -fx-text-fill: white;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-font-size: 16px; -fx-background-color: " + 
                                               toHex(ColorScheme.BUTTON_PRIMARY) + "; -fx-text-fill: white;"));
        return btn;
    }
    
    private void startNewGame() {
        SettingsController settingsCtrl = new SettingsController(stage, true);
        Scene scene = new Scene(settingsCtrl.getView(), 
                              Constants.WINDOW_WIDTH, 
                              Constants.WINDOW_HEIGHT);
        stage.setScene(scene);
    }
    
    private void loadMaze() {
	// File chooser for maze selection
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Load Maze");
        
        // Set initial directory to sample mazes
        java.io.File initialDir = new java.io.File(Constants.MAZES_DIR);
        if (initialDir.exists() && initialDir.isDirectory()) {
            fileChooser.setInitialDirectory(initialDir);
        }
        
        // Filter for .txt files only
        javafx.stage.FileChooser.ExtensionFilter txtFilter = 
            new javafx.stage.FileChooser.ExtensionFilter("Maze Files (*.txt)", "*.txt");
        fileChooser.getExtensionFilters().add(txtFilter);
        
        // Show file chooser
        java.io.File selectedFile = fileChooser.showOpenDialog(stage);
        
        if (selectedFile != null) {
            try {
                // Load maze from file
                Maze loadedMaze = MazeFileHandler.loadMaze(selectedFile.getName());
                
                // Start game directly with loaded maze
                GameController gameCtrl = new GameController(stage, loadedMaze);
                Scene scene = new Scene(gameCtrl.getView(), 
                                      Constants.WINDOW_WIDTH, 
                                      Constants.WINDOW_HEIGHT);
                stage.setScene(scene);
                
                // Start game loop
                javafx.application.Platform.runLater(() -> {
                    gameCtrl.start();
                });
                
            } catch (Exception e) {
                System.out.println("Error opening file: " + selectedFile.getName());
            }
        }
    }
    
    private void openSettings() {
        SettingsController settingsCtrl = new SettingsController(stage, false);
        Scene scene = new Scene(settingsCtrl.getView(), 
                              Constants.WINDOW_WIDTH, 
                              Constants.WINDOW_HEIGHT);
        stage.setScene(scene);
    }
    
    private void showHighScores() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("High Scores");
        alert.setHeaderText("High Scores");
        alert.setContentText("High scores display will be implemented here");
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
