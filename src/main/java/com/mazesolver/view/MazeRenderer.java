package com.mazesolver.view;

import javafx.scene.canvas.*;
import javafx.scene.paint.Color;
import com.mazesolver.model.*;
import com.mazesolver.util.Constants;
import java.util.*;

/**
 * Handles rendering of the maze, player, and algorithm visualizations
 */
public class MazeRenderer {
    
    private final Canvas canvas;
    private final GraphicsContext gc;
    
    public MazeRenderer(Canvas canvas) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();
    }
    
    /**
     * Main render method
     */
    public void render(GameState gameState, boolean[] algorithmsVisible) {
        Maze maze = gameState.getMaze();
        Player player = gameState.getPlayer();
        
        // Clear canvas
        gc.setFill(ColorScheme.BACKGROUND);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        
        // Render maze grid
        renderMaze(maze);
        
        // Render algorithm paths (if visible)
        if (algorithmsVisible != null) {
            renderAlgorithmPaths(gameState, algorithmsVisible);
        }
        
        // Render player path
        renderPath(player.getTraveledPath(), ColorScheme.USER_PATH, 3);
        
        // Render player
        renderPlayer(player.getCurrentPosition());
        
        // Render destinations
        renderDestinations(maze, player);
    }
    
    private void renderMaze(Maze maze) {
        for (int r = 0; r < maze.getRows(); r++) {
            for (int c = 0; c < maze.getColumns(); c++) {
                Cell cell = maze.getCell(r, c);
                renderCell(cell);
            }
        }
        
        // Draw grid lines
        gc.setStroke(ColorScheme.GRID_LINE);
        gc.setLineWidth(1);
        for (int r = 0; r <= maze.getRows(); r++) {
            gc.strokeLine(0, r * Constants.TILE_SIZE, 
                         maze.getColumns() * Constants.TILE_SIZE, 
                         r * Constants.TILE_SIZE);
        }
        for (int c = 0; c <= maze.getColumns(); c++) {
            gc.strokeLine(c * Constants.TILE_SIZE, 0, 
                         c * Constants.TILE_SIZE, 
                         maze.getRows() * Constants.TILE_SIZE);
        }
    }
    
    private void renderCell(Cell cell) {
        Position pos = cell.getPosition();
        int x = pos.getCol() * Constants.TILE_SIZE;
        int y = pos.getRow() * Constants.TILE_SIZE;
        
        Color color = switch (cell.getType()) {
            case WALL -> ColorScheme.WALL;
            case START -> ColorScheme.START;
            case DESTINATION -> ColorScheme.DESTINATION;
            default -> ColorScheme.EMPTY_CELL;
        };
        
        gc.setFill(color);
        gc.fillRect(x, y, Constants.TILE_SIZE, Constants.TILE_SIZE);
    }
    
    private void renderPlayer(Position pos) {
        int x = pos.getCol() * Constants.TILE_SIZE;
        int y = pos.getRow() * Constants.TILE_SIZE;
        int padding = 10;
        
        gc.setFill(ColorScheme.PLAYER);
        gc.fillOval(x + padding, y + padding, 
                   Constants.TILE_SIZE - 2 * padding, 
                   Constants.TILE_SIZE - 2 * padding);
        
        // Add border
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(2);
        gc.strokeOval(x + padding, y + padding, 
                     Constants.TILE_SIZE - 2 * padding, 
                     Constants.TILE_SIZE - 2 * padding);
    }
    
    private void renderDestinations(Maze maze, Player player) {
        for (Position dest : maze.getDestinations()) {
            int x = dest.getCol() * Constants.TILE_SIZE;
            int y = dest.getRow() * Constants.TILE_SIZE;
            
            if (player.hasVisitedDestination(dest)) {
                // Collected - draw checkmark
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(4);
                int centerX = x + Constants.TILE_SIZE / 2;
                int centerY = y + Constants.TILE_SIZE / 2;
                gc.strokeLine(centerX - 10, centerY, centerX - 3, centerY + 7);
                gc.strokeLine(centerX - 3, centerY + 7, centerX + 10, centerY - 10);
            } else {
                // Uncollected - draw X
                int padding = 15;
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(3);
                gc.strokeLine(x + padding, y + padding, 
                            x + Constants.TILE_SIZE - padding, 
                            y + Constants.TILE_SIZE - padding);
                gc.strokeLine(x + Constants.TILE_SIZE - padding, y + padding, 
                            x + padding, 
                            y + Constants.TILE_SIZE - padding);
            }
        }
    }
    
    private void renderPath(Path path, Color color, double lineWidth) {
        if (path.getLength() < 2) return;
        
        gc.setStroke(color);
        gc.setLineWidth(lineWidth);
        
        List<Position> positions = path.getPositions();
        for (int i = 0; i < positions.size() - 1; i++) {
            Position from = positions.get(i);
            Position to = positions.get(i + 1);
            
            int x1 = from.getCol() * Constants.TILE_SIZE + Constants.TILE_SIZE / 2;
            int y1 = from.getRow() * Constants.TILE_SIZE + Constants.TILE_SIZE / 2;
            int x2 = to.getCol() * Constants.TILE_SIZE + Constants.TILE_SIZE / 2;
            int y2 = to.getRow() * Constants.TILE_SIZE + Constants.TILE_SIZE / 2;
            
            gc.strokeLine(x1, y1, x2, y2);
        }
    }
    
    private void renderAlgorithmPaths(GameState gameState, boolean[] visible) {
        Map<String, Path> paths = gameState.getAlgorithmPaths();
        String[] algoNames = {"A*", "BFS", "DFS", "RIP", "OSPF"};
        
        for (int i = 0; i < algoNames.length && i < visible.length; i++) {
            if (visible[i] && paths.containsKey(algoNames[i])) {
                Path path = paths.get(algoNames[i]);
                Color color = ColorScheme.getAlgorithmColor(algoNames[i]);
                renderPath(path, color, 2);
            }
        }
    }
    
    /**
     * Render routing table visualization for RIP
     */
    public void renderRoutingTable(Position nodePos, String tableText) {
        int x = nodePos.getCol() * Constants.TILE_SIZE;
        int y = nodePos.getRow() * Constants.TILE_SIZE;
        
        // Draw background
        gc.setFill(ColorScheme.ROUTING_TABLE_BG);
        gc.fillRect(x + 5, y + 5, Constants.TILE_SIZE - 10, Constants.TILE_SIZE - 10);
        
        // Draw text
        gc.setFill(Color.WHITE);
        gc.fillText("RT", x + 15, y + 30);
    }
    
    /**
     * Render OSPF SPF calculation indicator
     */
    public void renderSPFCalculation(Position nodePos) {
        int x = nodePos.getCol() * Constants.TILE_SIZE;
        int y = nodePos.getRow() * Constants.TILE_SIZE;
        
        // Draw SPF indicator
        gc.setFill(ColorScheme.SPF_CALCULATION);
        gc.fillOval(x + 10, y + 10, 10, 10);
    }
}
