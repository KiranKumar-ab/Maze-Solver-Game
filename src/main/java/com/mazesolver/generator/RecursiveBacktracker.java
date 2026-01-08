package com.mazesolver.generator;

import com.mazesolver.model.*;
import java.util.*;

/**
 * Generates mazes using recursive backtracking algorithm
 */
public class RecursiveBacktracker implements MazeGenerator {
    
    private Random random;
    
    public RecursiveBacktracker() {
        this.random = new Random();
    }
    
    public RecursiveBacktracker(long seed) {
        this.random = new Random(seed);
    }
    
    @Override
    public Maze generate(int rows, int cols, int numDestinations) {
        Maze maze = new Maze(rows, cols);
        
        // Fill with walls initially
        fillWithWalls(maze);
        
        // Generate paths using recursive backtracking
        Position start = new Position(1, 1);
        Set<Position> visited = new HashSet<>();
        carvePassages(maze, start, visited);
        
        // Set start position
        maze.setStartPosition(start);
        
        // Place destinations randomly
        placeDestinations(maze, numDestinations, visited);
        
        return maze;
    }
    
    private void fillWithWalls(Maze maze) {
        for (int r = 0; r < maze.getRows(); r++) {
            for (int c = 0; c < maze.getColumns(); c++) {
                maze.setWall(new Position(r, c), true);
            }
        }
    }
    
    private void carvePassages(Maze maze, Position current, Set<Position> visited) {
        visited.add(current);
        maze.setWall(current, false); // Make it walkable
        
        // Get neighbors in random order
        List<Position> neighbors = getUnvisitedNeighbors(maze, current, visited);
        Collections.shuffle(neighbors, random);
        
        for (Position next : neighbors) {
            if (!visited.contains(next)) {
                // Carve path between current and next
                Position between = getPositionBetween(current, next);
                if (between != null) {
                    maze.setWall(between, false);
                }
                carvePassages(maze, next, visited);
            }
        }
    }
    
    private List<Position> getUnvisitedNeighbors(Maze maze, Position pos, Set<Position> visited) {
        List<Position> neighbors = new ArrayList<>();
        int[][] directions = {{-2, 0}, {0, 2}, {2, 0}, {0, -2}}; // Move by 2
        
        for (int[] dir : directions) {
            Position neighbor = new Position(
                pos.getRow() + dir[0],
                pos.getCol() + dir[1]
            );
            
            if (maze.isValid(neighbor) && !visited.contains(neighbor)) {
                neighbors.add(neighbor);
            }
        }
        
        return neighbors;
    }
    
    private Position getPositionBetween(Position a, Position b) {
        int row = (a.getRow() + b.getRow()) / 2;
        int col = (a.getCol() + b.getCol()) / 2;
        return new Position(row, col);
    }
    
    private void placeDestinations(Maze maze, int numDestinations, Set<Position> validPositions) {
        List<Position> candidates = new ArrayList<>(validPositions);
        Collections.shuffle(candidates, random);
        
        int placed = 0;
        for (Position pos : candidates) {
            if (placed >= numDestinations) break;
            
            // Don't place on start
            if (!pos.equals(maze.getStartPosition())) {
                maze.addDestination(pos);
                placed++;
            }
        }
    }
}
