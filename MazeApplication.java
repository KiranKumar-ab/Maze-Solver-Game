package com.mazesolver;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.mazesolver.controller.MainMenuController;
import com.mazesolver.util.Constants;

/**
 * Main application entry point for Maze Solver Game
 */
public class MazeApplication extends Application {
    
    private Stage primaryStage;
    
    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        primaryStage.setTitle(Constants.APP_TITLE);
        primaryStage.setResizable(false);
        
        showMainMenu();
        
        primaryStage.show();
    }
    
    private void showMainMenu() {
        MainMenuController controller = new MainMenuController(primaryStage);
        Scene scene = new Scene(controller.getView(), 
                              Constants.WINDOW_WIDTH, 
                              Constants.WINDOW_HEIGHT);
        scene.getStylesheets().add(
            getClass().getResource("/styles/dark-theme.css").toExternalForm()
        );
        primaryStage.setScene(scene);
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
