package com.mazesolver.view;

import javafx.scene.paint.Color;

/**
 * Color scheme inspired by Red Blob Games for dark mode
 */
public class ColorScheme {
    
    // Background colors
    public static final Color BACKGROUND = Color.web("#1a1a2e");
    public static final Color GRID_LINE = Color.web("#16213e");
    
    // Cell colors
    public static final Color EMPTY_CELL = Color.web("#0f3460");
    public static final Color WALL = Color.web("#533483");
    public static final Color START = Color.web("#00ff88");
    public static final Color DESTINATION = Color.web("#ff006e");
    
    // Player and path colors
    public static final Color PLAYER = Color.web("#ffbe0b");
    public static final Color USER_PATH = Color.web("#fb5607");
    
    // Algorithm visualization colors
    public static final Color ASTAR_PATH = Color.web("#00f5ff");
    public static final Color BFS_PATH = Color.web("#7209b7");
    public static final Color DFS_PATH = Color.web("#f72585");
    public static final Color RIP_PATH = Color.web("#4cc9f0");
    public static final Color OSPF_PATH = Color.web("#4361ee");
    
    // Exploration colors (semi-transparent)
    public static final Color VISITED = Color.web("#5a189a", 0.3);
    public static final Color FRONTIER = Color.web("#f72585", 0.2);
    
    // UI colors
    public static final Color TEXT_PRIMARY = Color.web("#f8f9fa");
    public static final Color TEXT_SECONDARY = Color.web("#adb5bd");
    public static final Color BUTTON_PRIMARY = Color.web("#4361ee");
    public static final Color BUTTON_HOVER = Color.web("#3a0ca3");
    public static final Color PANEL_BG = Color.web("#0f3460");
    
    // Routing protocol visualization
    public static final Color ROUTING_TABLE_BG = Color.web("#16213e");
    public static final Color ROUTING_TABLE_HEADER = Color.web("#4361ee");
    public static final Color SPF_CALCULATION = Color.web("#f72585");
    
    /**
     * Get algorithm path color by name
     */
    public static Color getAlgorithmColor(String algorithmName) {
        return switch (algorithmName) {
            case "A*" -> ASTAR_PATH;
            case "BFS" -> BFS_PATH;
            case "DFS" -> DFS_PATH;
//            case "RIP" -> RIP_PATH;
            case "OSPF" -> OSPF_PATH;
            default -> TEXT_PRIMARY;
        };
    }
    
    private ColorScheme() {
        // Prevent instantiation
    }
}
