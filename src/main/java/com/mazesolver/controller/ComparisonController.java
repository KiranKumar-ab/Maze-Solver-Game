package com.mazesolver.controller;

import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import com.mazesolver.algorithm.*;
import com.mazesolver.model.*;
import com.mazesolver.view.ColorScheme;
import com.mazesolver.util.Constants;
import java.util.*;

/**
 * Controller for algorithm comparison screen
 */
public class ComparisonController {
    
    private final Stage stage;
    private final BorderPane view;
    private final GameState gameState;
    
    private String selectedAlgorithm = Constants.ALGO_ASTAR;
    private TextArea pseudocodeArea;
    
    public ComparisonController(Stage stage, GameState gameState) {
        this.stage = stage;
        this.gameState = gameState;
        this.view = createView();
    }
    
    private BorderPane createView() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + toHex(ColorScheme.BACKGROUND));
        
        // Top: Title
        Label title = new Label("Algorithm Comparison");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + 
                      toHex(ColorScheme.TEXT_PRIMARY));
        title.setPadding(new Insets(20));
        HBox titleBox = new HBox(title);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setStyle("-fx-background-color: " + toHex(ColorScheme.PANEL_BG));
        root.setTop(titleBox);
        
        // Center: Split between metrics and pseudocode
        HBox centerContent = new HBox(10);
        centerContent.getChildren().addAll(createMetricsTable(), createPseudocodePanel());
        
        ScrollPane centerScroll = new ScrollPane(centerContent);
        centerScroll.setFitToWidth(true);
        centerScroll.setStyle("-fx-background: " + toHex(ColorScheme.BACKGROUND));
        root.setCenter(centerScroll);
        
        // Bottom: Buttons (FIXED - make more visible)
        HBox buttonPanel = createButtonPanel();
        buttonPanel.setStyle("-fx-background-color: " + toHex(ColorScheme.PANEL_BG) + 
                           "; -fx-border-color: " + toHex(ColorScheme.BUTTON_PRIMARY) + 
                           "; -fx-border-width: 2 0 0 0;");
        root.setBottom(buttonPanel);
        
        return root;
    }
    
    private VBox createMetricsTable() {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));
        container.setAlignment(Pos.TOP_CENTER);
        container.setPrefWidth(600);
        container.setMaxWidth(600);
        
        // Check if composite scores were calculated successfully
        AlgorithmResult playerResult = gameState.getAlgorithmResults().get("Player");
        boolean scoresAvailable = playerResult != null && playerResult.getCompositeScore() > 0;
        
        // Player stats
        Label playerLabel = new Label("Your Performance:");
        playerLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + 
                            toHex(ColorScheme.TEXT_PRIMARY));
        
        GridPane playerGrid = createStatsGrid(
            "Player",
            gameState.getPlayer().getMoveCount(),
            gameState.getPlayer().getUniqueCellsVisited(),
            scoresAvailable ? playerResult.getCompositeScore() : -1,
            scoresAvailable
        );
        
        // Separator
        Separator sep1 = new Separator();
        sep1.setPrefWidth(550);
        
        // Algorithm stats
        Label algoLabel = new Label("Algorithm Performance:");
        algoLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + 
                          toHex(ColorScheme.TEXT_PRIMARY));
        
        VBox algorithmGrids = new VBox(10);
        Map<String, AlgorithmResult> results = gameState.getAlgorithmResults();
        
        for (String algoName : AlgorithmFactory.getAllAlgorithmNames()) {
            if (results.containsKey(algoName)) {
                AlgorithmResult result = results.get(algoName);
                
                GridPane grid = createStatsGrid(
                    algoName, 
                    result.getPath().getLength(), 
                    result.getNodesExplored(),
                    result.getCompositeScore(),
                    scoresAvailable
                );
                algorithmGrids.getChildren().add(grid);
            }
        }
        
        container.getChildren().addAll(playerLabel, playerGrid, sep1, algoLabel, algorithmGrids);
        
        return container;
    }
    
    private GridPane createStatsGrid(String name, int pathLength, int nodesExplored, 
                                     double compositeScore, boolean scoresAvailable) {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));
        grid.setStyle("-fx-background-color: " + toHex(ColorScheme.PANEL_BG) + 
                     "; -fx-background-radius: 5;");
        
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + 
                          toHex(ColorScheme.getAlgorithmColor(name)));
        
        Label pathLabel = new Label("Path Length: " + pathLength);
        Label nodesLabel = new Label("Nodes Explored: " + nodesExplored);
        
        // Composite Score display (replaces efficiency percentage)
        Label scoreLabel;
        if (scoresAvailable) {
            scoreLabel = new Label(String.format("Composite Score: %.2f", compositeScore));
        } else {
            scoreLabel = new Label("Composite Score: N/A (unsolvable maze)");
        }
        
        pathLabel.setStyle("-fx-text-fill: " + toHex(ColorScheme.TEXT_SECONDARY));
        nodesLabel.setStyle("-fx-text-fill: " + toHex(ColorScheme.TEXT_SECONDARY));
        scoreLabel.setStyle("-fx-text-fill: " + toHex(ColorScheme.TEXT_SECONDARY) + 
                           "; -fx-font-weight: bold;");
        
        grid.add(nameLabel, 0, 0);
        grid.add(pathLabel, 1, 0);
        grid.add(nodesLabel, 2, 0);
        grid.add(scoreLabel, 3, 0);
        
        return grid;
    }
    
    private VBox createPseudocodePanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setPrefWidth(450);
        panel.setMaxWidth(450);
        panel.setStyle("-fx-background-color: " + toHex(ColorScheme.PANEL_BG));
        
        Label title = new Label("Algorithm Pseudocode");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + 
                      toHex(ColorScheme.TEXT_PRIMARY));
        
        ComboBox<String> algoSelector = new ComboBox<>();
        algoSelector.getItems().addAll(AlgorithmFactory.getAllAlgorithmNames());
        algoSelector.setValue(selectedAlgorithm);
        algoSelector.setPrefWidth(400);
        algoSelector.setOnAction(e -> {
            selectedAlgorithm = algoSelector.getValue();
            updatePseudocode();
        });
        
        pseudocodeArea = new TextArea();
        pseudocodeArea.setEditable(false);
        pseudocodeArea.setWrapText(true);
        pseudocodeArea.setPrefHeight(500);
        pseudocodeArea.setMaxHeight(Double.MAX_VALUE);
        pseudocodeArea.setStyle("-fx-control-inner-background: " + 
                               toHex(ColorScheme.BACKGROUND) + 
                               "; -fx-text-fill: " + toHex(ColorScheme.TEXT_PRIMARY) +
                               "; -fx-font-family: monospace; -fx-font-size: 12px;");
        
        updatePseudocode();
        
        panel.getChildren().addAll(title, algoSelector, pseudocodeArea);
        VBox.setVgrow(pseudocodeArea, Priority.ALWAYS);
        return panel;
    }
    
    private void updatePseudocode() {
        PathfindingAlgorithm algo = AlgorithmFactory.createAlgorithm(selectedAlgorithm);
        pseudocodeArea.setText(algo.getPseudocode());
    }
    
    private HBox createButtonPanel() {
        HBox panel = new HBox(15);
        panel.setPadding(new Insets(20));
        panel.setAlignment(Pos.CENTER);
        panel.setMinHeight(80); // Ensure minimum height
        
        Button playAgainBtn = new Button("Play Again");
        Button menuBtn = new Button("Main Menu");
        Button exportBtn = new Button("Export Results");
        
        // Make buttons larger and more visible
        playAgainBtn.setPrefWidth(150);
        playAgainBtn.setPrefHeight(45);
        menuBtn.setPrefWidth(150);
        menuBtn.setPrefHeight(45);
        exportBtn.setPrefWidth(150);
        exportBtn.setPrefHeight(45);
        
        // Style buttons
        String buttonStyle = "-fx-font-size: 16px; -fx-font-weight: bold; " +
                           "-fx-background-color: " + toHex(ColorScheme.BUTTON_PRIMARY) + 
                           "; -fx-text-fill: white; -fx-background-radius: 5;";
        playAgainBtn.setStyle(buttonStyle);
        menuBtn.setStyle(buttonStyle);
        exportBtn.setStyle(buttonStyle);
        
        // Add hover effects
        playAgainBtn.setOnMouseEntered(e -> playAgainBtn.setStyle(buttonStyle.replace(
            toHex(ColorScheme.BUTTON_PRIMARY), toHex(ColorScheme.BUTTON_HOVER))));
        playAgainBtn.setOnMouseExited(e -> playAgainBtn.setStyle(buttonStyle));
        
        menuBtn.setOnMouseEntered(e -> menuBtn.setStyle(buttonStyle.replace(
            toHex(ColorScheme.BUTTON_PRIMARY), toHex(ColorScheme.BUTTON_HOVER))));
        menuBtn.setOnMouseExited(e -> menuBtn.setStyle(buttonStyle));
        
        exportBtn.setOnMouseEntered(e -> exportBtn.setStyle(buttonStyle.replace(
            toHex(ColorScheme.BUTTON_PRIMARY), toHex(ColorScheme.BUTTON_HOVER))));
        exportBtn.setOnMouseExited(e -> exportBtn.setStyle(buttonStyle));
        
        playAgainBtn.setOnAction(e -> playAgain());
        menuBtn.setOnAction(e -> returnToMenu());
        exportBtn.setOnAction(e -> exportResults());
        
        panel.getChildren().addAll(playAgainBtn, menuBtn, exportBtn);
        return panel;
    }
    
    private void playAgain() {
        SettingsController settingsCtrl = new SettingsController(stage, true);
        Scene scene = new Scene(settingsCtrl.getView(),
				Constants.WINDOW_WIDTH,
				Constants.WINDOW_HEIGHT);
        stage.setScene(scene);
    }
    
    private void returnToMenu() {
        MainMenuController menuCtrl = new MainMenuController(stage);
        Scene scene = new Scene(menuCtrl.getView(),
        						Constants.WINDOW_WIDTH,
        						Constants.WINDOW_HEIGHT);
        stage.setScene(scene);
    }
    
    private void exportResults() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Export");
        alert.setHeaderText("Export Results");
        alert.setContentText("Results export feature will be implemented here");
        alert.showAndWait();
    }
    
    private String toHex(javafx.scene.paint.Color color) {
        return String.format("#%02X%02X%02X",
            (int)(color.getRed() * 255),
            (int)(color.getGreen() * 255),
            (int)(color.getBlue() * 255));
    }
    
    public BorderPane getView() {
        return view;
    }
}
