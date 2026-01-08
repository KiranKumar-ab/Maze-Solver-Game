package com.mazesolver.controller;

import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.Scene;
import com.mazesolver.view.ColorScheme;
import com.mazesolver.util.Constants;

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
        Button highScoresBtn = createButton("High Scores");
        Button exitBtn = createButton("Exit");
        
        newGameBtn.setOnAction(e -> startNewGame());
        loadMazeBtn.setOnAction(e -> loadMaze());
        settingsBtn.setOnAction(e -> openSettings());
        highScoresBtn.setOnAction(e -> showHighScores());
        exitBtn.setOnAction(e -> stage.close());
        
        VBox buttonBox = new VBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(newGameBtn, loadMazeBtn, settingsBtn, 
                                       highScoresBtn, exitBtn);
        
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
        // Show file chooser or maze list
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Load Maze");
        alert.setHeaderText("Load Maze Feature");
        alert.setContentText("Maze loading will be implemented here");
        alert.showAndWait();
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
