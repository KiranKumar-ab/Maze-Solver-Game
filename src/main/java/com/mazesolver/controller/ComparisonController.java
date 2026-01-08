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
        root.setTop(titleBox);
        
        // Center: Metrics table
        root.setCenter(createMetricsTable());
        
        // Right: Pseudocode display
        root.setRight(createPseudocodePanel());
        
        // Bottom: Buttons
        root.setBottom(createButtonPanel());
        
        return root;
    }
    
    private VBox createMetricsTable() {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));
        container.setAlignment(Pos.TOP_CENTER);
        
        // Player stats
        Label playerLabel = new Label("Your Performance:");
        playerLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + 
                            toHex(ColorScheme.TEXT_PRIMARY));
        
        GridPane playerGrid = createStatsGrid(
            "Player",
            gameState.getPlayer().getMoveCount(),
            gameState.getPlayer().getMoveCount(), // Nodes explored = path length
            gameState.calculateScore()
        );
        
        // Separator
        Separator sep1 = new Separator();
        sep1.setPrefWidth(600);
        
        // Algorithm stats
        Label algoLabel = new Label("Algorithm Performance:");
        algoLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + 
                          toHex(ColorScheme.TEXT_PRIMARY));
        
        VBox algorithmGrids = new VBox(10);
        Map<String, Path> paths = gameState.getAlgorithmPaths();
        Map<String, Integer> nodesExplored = gameState.getAlgorithmNodesExplored();
        
        for (String algoName : AlgorithmFactory.getAllAlgorithmNames()) {
            if (paths.containsKey(algoName)) {
                Path path = paths.get(algoName);
                int nodes = nodesExplored.getOrDefault(algoName, 0);
                
                GridPane grid = createStatsGrid(algoName, path.getLength(), nodes, 0);
                algorithmGrids.getChildren().add(grid);
            }
        }
        
        container.getChildren().addAll(playerLabel, playerGrid, sep1, algoLabel, algorithmGrids);
        
        ScrollPane scroll = new ScrollPane(container);
        scroll.setFitToWidth(true);
        VBox scrollContainer = new VBox(scroll);
        scrollContainer.setPrefWidth(700);
        
        return scrollContainer;
    }
    
    private GridPane createStatsGrid(String name, int pathLength, int nodesExplored, int score) {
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
        String efficiency = String.format("%.1f%%", 
            (double) pathLength / nodesExplored * 100);
        Label efficiencyLabel = new Label("Efficiency: " + efficiency);
        
        pathLabel.setStyle("-fx-text-fill: " + toHex(ColorScheme.TEXT_SECONDARY));
        nodesLabel.setStyle("-fx-text-fill: " + toHex(ColorScheme.TEXT_SECONDARY));
        efficiencyLabel.setStyle("-fx-text-fill: " + toHex(ColorScheme.TEXT_SECONDARY));
        
        if (score > 0) {
            Label scoreLabel = new Label("Score: " + score);
            scoreLabel.setStyle("-fx-text-fill: " + toHex(ColorScheme.TEXT_SECONDARY));
            grid.add(scoreLabel, 3, 0);
        }
        
        grid.add(nameLabel, 0, 0);
        grid.add(pathLabel, 1, 0);
        grid.add(nodesLabel, 2, 0);
        grid.add(efficiencyLabel, 3, 0);
        
        return grid;
    }
    
    private VBox createPseudocodePanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setPrefWidth(400);
        panel.setStyle("-fx-background-color: " + toHex(ColorScheme.PANEL_BG));
        
        Label title = new Label("Algorithm Pseudocode");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + 
                      toHex(ColorScheme.TEXT_PRIMARY));
        
        ComboBox<String> algoSelector = new ComboBox<>();
        algoSelector.getItems().addAll(AlgorithmFactory.getAllAlgorithmNames());
        algoSelector.setValue(selectedAlgorithm);
        algoSelector.setOnAction(e -> {
            selectedAlgorithm = algoSelector.getValue();
            updatePseudocode();
        });
        
        pseudocodeArea = new TextArea();
        pseudocodeArea.setEditable(false);
        pseudocodeArea.setWrapText(true);
        pseudocodeArea.setPrefHeight(500);
        pseudocodeArea.setStyle("-fx-control-inner-background: " + 
                               toHex(ColorScheme.BACKGROUND) + 
                               "; -fx-text-fill: " + toHex(ColorScheme.TEXT_PRIMARY) +
                               "; -fx-font-family: monospace; -fx-font-size: 12px;");
        
        updatePseudocode();
        
        panel.getChildren().addAll(title, algoSelector, pseudocodeArea);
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
        
        Button playAgainBtn = new Button("Play Again");
        Button menuBtn = new Button("Main Menu");
        Button exportBtn = new Button("Export Results");
        
        playAgainBtn.setPrefWidth(150);
        menuBtn.setPrefWidth(150);
        exportBtn.setPrefWidth(150);
        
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
