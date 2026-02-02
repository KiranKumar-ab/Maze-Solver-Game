package com.mazesolver.util;

/**
 * Central constants for the application
 */
public class Constants {
    
    // Application
    public static final String APP_TITLE = "Maze Solver - Routing Algorithms";
    public static final String VERSION = "1.0.0";
    
    // Window dimensions
    public static final int WINDOW_WIDTH = 1368;
    public static final int WINDOW_HEIGHT = 745;
    
    // Maze rendering
    public static final int TILE_SIZE = 50;
    public static final int MIN_MAZE_SIZE = 10;
    public static final int MAX_MAZE_SIZE = 50;
    public static final int DEFAULT_MAZE_SIZE = 20;
    
    // Game play
    public static final int PLAYER_MOVE_DELAY_MS = 100;
    public static final int ALGORITHM_ANIMATION_DELAY_MS = 50;
    
    // Scoring
    public static final int SCORE_PER_DESTINATION = 100;
    public static final int PENALTY_PER_EXTRA_STEP = 2;
    public static final int BONUS_EFFICIENCY_MULTIPLIER = 10;
    
    // File paths
    public static final String MAZES_DIR = "src/main/resources/mazes/";
    public static final String SCORES_FILE = "src/main/resources/data/scores.json";
    public static final String DEFAULT_MAZE_FILE = "default_maze.txt";
    
    // Routing protocol parameters
    public static final int RIP_MAX_HOP_COUNT = 15;
    public static final int RIP_UPDATE_INTERVAL_MS = 30000; // 30 seconds (instant in game)
    public static final int OSPF_DEFAULT_COST = 1;
    public static final int OSPF_BACKBONE_AREA = 0;
    
    // Algorithm names
    public static final String ALGO_ASTAR = "A*";
    public static final String ALGO_BFS = "BFS";
    public static final String ALGO_DFS = "DFS";
//    public static final String ALGO_RIP = "RIP";
    public static final String ALGO_OSPF = "OSPF";
    
    private Constants() {
        // Prevent instantiation
    }
}
