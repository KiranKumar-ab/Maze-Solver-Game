package com.mazesolver.controller;

import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.canvas.*;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import com.mazesolver.algorithm.*;
import com.mazesolver.generator.*;
import com.mazesolver.model.*;
import com.mazesolver.view.*;
import com.mazesolver.util.*;
import java.util.*;

/**
 * Main game controller - handles gameplay logic
 */
public class GameController {
    
    private final Stage stage;
    private final BorderPane view;
    private final GameState gameState;
    private final Canvas mazeCanvas;
    private final MazeRenderer renderer;
    
    private Label scoreLabel;
    private Label destinationsLabel;
    private Label movesLabel;
    private Timeline gameLoop;
    
    private boolean[] algorithmsVisible = new boolean[5]; // Track which algorithms are shown
    
    public GameController(Stage stage, int mazeSize, int numDestinations) {
        this.stage = stage;
        
        // Generate maze
        MazeGenerator generator = new RecursiveBacktracker();
        Maze maze = generator.generate(mazeSize, mazeSize, numDestinations);
        
        this.gameState = new GameState(maze);
        this.mazeCanvas = new Canvas(mazeSize * Constants.TILE_SIZE, 
                                     mazeSize * Constants.TILE_SIZE);
        this.renderer = new MazeRenderer(mazeCanvas);
        
        this.view = createView();
        setupKeyboardControls();
        
        System.out.println("GameController initialized");
        System.out.println("Maze size: " + mazeSize + "x" + mazeSize);
        System.out.println("Start position: " + maze.getStartPosition());
        System.out.println("Game state: " + gameState.getCurrentState());
    }

   /**
      * Constructor for loading a pre-existing maze
      */
     public GameController(Stage stage, Maze loadedMaze) {
         this.stage = stage;
         this.gameState = new GameState(loadedMaze);
         
         int mazeSize = loadedMaze.getRows();
         this.mazeCanvas = new Canvas(mazeSize * Constants.TILE_SIZE, 
                                      mazeSize * Constants.TILE_SIZE);
         this.renderer = new MazeRenderer(mazeCanvas);
         
         this.view = createView();
         setupKeyboardControls();
         
         System.out.println("GameController initialized with loaded maze");
         System.out.println("Maze size: " + mazeSize + "x" + mazeSize);
         System.out.println("Start position: " + loadedMaze.getStartPosition());
         System.out.println("Destinations: " + loadedMaze.getDestinations().size());
     } 

    private BorderPane createView() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + toHex(ColorScheme.BACKGROUND));
        
        // Center: Maze canvas in a StackPane for better focus handling
        StackPane canvasContainer = new StackPane(mazeCanvas);
        canvasContainer.setStyle("-fx-background-color: " + toHex(ColorScheme.BACKGROUND));
        
        ScrollPane scrollPane = new ScrollPane(canvasContainer);
        scrollPane.setStyle("-fx-background: " + toHex(ColorScheme.BACKGROUND));
        scrollPane.setFocusTraversable(false);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        
        root.setCenter(scrollPane);
        
        // Top: Game info
        root.setTop(createTopPanel());
        
        // Right: Controls and info
        root.setRight(createRightPanel());
        
        return root;
    }
    
    private HBox createTopPanel() {
        HBox panel = new HBox(20);
        panel.setPadding(new Insets(15));
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setStyle("-fx-background-color: " + toHex(ColorScheme.PANEL_BG));
        
        scoreLabel = new Label("Score: 0");
        destinationsLabel = new Label("Destinations: 0/" + 
                                     gameState.getMaze().getDestinations().size());
        movesLabel = new Label("Moves: 0");
        
        scoreLabel.setStyle("-fx-text-fill: " + toHex(ColorScheme.TEXT_PRIMARY) + 
                          "; -fx-font-size: 16px;");
        destinationsLabel.setStyle("-fx-text-fill: " + toHex(ColorScheme.TEXT_PRIMARY) + 
                                  "; -fx-font-size: 16px;");
        movesLabel.setStyle("-fx-text-fill: " + toHex(ColorScheme.TEXT_PRIMARY) + 
                          "; -fx-font-size: 16px;");
        
        Button pauseBtn = new Button("Pause");
        Button menuBtn = new Button("Menu");
        
        // Disable focus traversal for buttons
        pauseBtn.setFocusTraversable(false);
        menuBtn.setFocusTraversable(false);
        
        pauseBtn.setOnAction(e -> togglePause());
        menuBtn.setOnAction(e -> returnToMenu());
        
        panel.getChildren().addAll(scoreLabel, destinationsLabel, movesLabel, 
                                   pauseBtn, menuBtn);
        return panel;
    }
    
    private VBox createRightPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(15));
        panel.setPrefWidth(300);
        panel.setStyle("-fx-background-color: " + toHex(ColorScheme.PANEL_BG));
        
        Label controlsLabel = new Label("Controls:");
        controlsLabel.setStyle("-fx-text-fill: " + toHex(ColorScheme.TEXT_PRIMARY) + 
                             "; -fx-font-size: 18px; -fx-font-weight: bold;");
        
        Label arrowKeys = new Label("Arrow Keys: Move");
        Label rKey = new Label("R: Reset");
        Label spaceKey = new Label("Space: Pause");
        Label numbersKey = new Label("1-4: Toggle Algorithms");
        Label clickHint = new Label("Click on maze to focus");
        
        arrowKeys.setStyle("-fx-text-fill: " + toHex(ColorScheme.TEXT_SECONDARY));
        rKey.setStyle("-fx-text-fill: " + toHex(ColorScheme.TEXT_SECONDARY));
        spaceKey.setStyle("-fx-text-fill: " + toHex(ColorScheme.TEXT_SECONDARY));
        numbersKey.setStyle("-fx-text-fill: " + toHex(ColorScheme.TEXT_SECONDARY));
        clickHint.setStyle("-fx-text-fill: " + toHex(ColorScheme.DESTINATION) + 
                          "; -fx-font-weight: bold;");
        
        Button compareBtn = new Button("Compare Algorithms");
        compareBtn.setPrefWidth(250);
        compareBtn.setFocusTraversable(false); // Disable focus traversal
        compareBtn.setOnAction(e -> showComparison());
        
        panel.getChildren().addAll(controlsLabel, arrowKeys, rKey, spaceKey, 
                                   numbersKey, new Separator(), clickHint, compareBtn);
        
        return panel;
    }
    
    private void setupKeyboardControls() {
        // CRITICAL: Add key handler to the SCENE, not just the view
        // This will be set in the calling code where we have access to the scene
        
        // Add handler to view as backup
        view.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, event -> {
            handleKeyPress(event);
        });
        
        // Make view and canvas focusable
        view.setFocusTraversable(true);
        mazeCanvas.setFocusTraversable(true);
        
        // Click anywhere to focus
        view.setOnMouseClicked(e -> {
            view.requestFocus();
            System.out.println("View focused"); // Debug
        });
        
        mazeCanvas.setOnMouseClicked(e -> {
            mazeCanvas.requestFocus();
            System.out.println("Canvas focused"); // Debug
        });
        
        // Request initial focus
        javafx.application.Platform.runLater(() -> {
            view.requestFocus();
            System.out.println("Initial focus requested");
        });
    }
    
    private void handleKeyPress(javafx.scene.input.KeyEvent event) {
        System.out.println("Key pressed: " + event.getCode()); // Debug
        
        if (gameState.getCurrentState() != GameState.State.PLAYING) {
            System.out.println("Game not in PLAYING state: " + gameState.getCurrentState());
            return;
        }
        
        Position current = gameState.getPlayer().getCurrentPosition();
        Position next = null;
        
        KeyCode code = event.getCode();
        switch (code) {
            case UP:
                next = new Position(current.getRow() - 1, current.getCol());
                event.consume();
                System.out.println("UP pressed, moving to: " + next);
                break;
            case DOWN:
                next = new Position(current.getRow() + 1, current.getCol());
                event.consume();
                System.out.println("DOWN pressed, moving to: " + next);
                break;
            case LEFT:
                next = new Position(current.getRow(), current.getCol() - 1);
                event.consume();
                System.out.println("LEFT pressed, moving to: " + next);
                break;
            case RIGHT:
                next = new Position(current.getRow(), current.getCol() + 1);
                event.consume();
                System.out.println("RIGHT pressed, moving to: " + next);
                break;
            case R:
                resetGame();
                event.consume();
                System.out.println("Reset game");
                break;
            case SPACE:
                togglePause();
                event.consume();
                System.out.println("Toggle pause");
                break;
            case ESCAPE:
                returnToMenu();
                event.consume();
                break;
            default:
                break;
        }
        
        if (next != null) {
            if (gameState.getMaze().isWalkable(next)) {
                movePlayer(next);
                System.out.println("Player moved to: " + next);
            } else {
                System.out.println("Cannot move to: " + next + " (not walkable)");
            }
        }
    }
    
    private void movePlayer(Position newPosition) {
        gameState.getPlayer().moveTo(newPosition);
        
        // Check if destination reached
        if (gameState.getMaze().getCell(newPosition).isDestination() &&
            !gameState.getPlayer().hasVisitedDestination(newPosition)) {
            gameState.getPlayer().visitDestination(newPosition);
        }
        
        updateLabels();
        
        // Check win condition
        if (gameState.hasCollectedAllDestinations()) {
            gameWon();
        }
    }
    
    private void startGameLoop() {
        gameState.startGame();
        System.out.println("Game loop started, state: " + gameState.getCurrentState());
        
        gameLoop = new Timeline(new KeyFrame(Duration.millis(16), e -> {
            renderer.render(gameState, algorithmsVisible);
        }));
        gameLoop.setCycleCount(Timeline.INDEFINITE);
        gameLoop.play();
    }
    
    private void updateLabels() {
        scoreLabel.setText("Score: " + gameState.calculateScore());
        destinationsLabel.setText("Destinations: " + 
            gameState.getPlayer().getDestinationsVisited() + "/" + 
            gameState.getMaze().getDestinations().size());
        movesLabel.setText("Moves: " + gameState.getPlayer().getMoveCount());
    }
    
    private void togglePause() {
        if (gameState.getCurrentState() == GameState.State.PLAYING) {
            gameState.pauseGame();
            gameLoop.pause();
        } else if (gameState.getCurrentState() == GameState.State.PAUSED) {
            gameState.resumeGame();
            gameLoop.play();
        }
    }
    
    private void resetGame() {
        gameState.reset();
        updateLabels();
    }
    
    private void gameWon() {
        gameState.finishGame();
        gameLoop.stop();
        
        // Run all algorithms for comparison
        runAllAlgorithms();
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Congratulations!");
        alert.setHeaderText("You completed the maze!");
        alert.setContentText(String.format(
            "Final Score: %d\nMoves: %d\nTime: %.1fs",
            gameState.calculateScore(),
            gameState.getPlayer().getMoveCount(),
            gameState.getElapsedTime() / 1000.0
        ));
        alert.showAndWait();
        
        showComparison();
    }
    
    private void runAllAlgorithms() {
        String[] algorithms = AlgorithmFactory.getAllAlgorithmNames();
        
        for (String algoName : algorithms) {
            PathfindingAlgorithm algo = AlgorithmFactory.createAlgorithm(algoName);
            AlgorithmResult result = algo.findPath(
                gameState.getMaze(),
                gameState.getMaze().getStartPosition(),
                gameState.getMaze().getDestinations()
            );
            gameState.addAlgorithmResult(algoName, result);
        }
        
        // Calculate composite scores
        String error = CompositeScoreCalculator.calculateCompositeScores(gameState);
        if (error != null) {
            System.out.println("Composite score calculation failed: " + error);
        }
    }
    
    private void showComparison() {
        if (gameState.getAlgorithmPaths().isEmpty()) {
            runAllAlgorithms();
        }
        
        ComparisonController compCtrl = new ComparisonController(stage, gameState);
        Scene scene = new Scene(compCtrl.getView(),
				Constants.WINDOW_WIDTH,
				Constants.WINDOW_HEIGHT);
        stage.setScene(scene);
    }
    
    private void returnToMenu() {
        gameLoop.stop();
        MainMenuController menuCtrl = new MainMenuController(stage);
        Scene scene = new Scene(menuCtrl.getView(),
				Constants.WINDOW_WIDTH,
				Constants.WINDOW_HEIGHT);;
        stage.setScene(scene);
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
    
    /**
     * Public method to start game loop - called after scene is set
     */
    public void start() {
        startGameLoop();
    }
}
