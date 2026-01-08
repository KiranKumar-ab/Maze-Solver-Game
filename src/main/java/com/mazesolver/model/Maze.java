package com.mazesolver.model;

import java.util.*;

/**
 * Represents the maze grid and manages destinations
 */
public class Maze {
    private final int rows;
    private final int cols;
    private final Cell[][] grid;
    private Position startPosition;
    private final List<Position> destinations;
    
    public Maze(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.grid = new Cell[rows][cols];
        this.destinations = new ArrayList<>();
        initializeGrid();
    }
    
    private void initializeGrid() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = new Cell(new Position(r, c), Cell.CellType.EMPTY);
            }
        }
    }
    
    public int getRows() { return rows; }
    public int getColumns() { return cols; }
    public Cell[][] getGrid() { return grid; }
    
    public Cell getCell(Position pos) {
        if (isValid(pos)) {
            return grid[pos.getRow()][pos.getCol()];
        }
        return null;
    }
    
    public Cell getCell(int row, int col) {
        return getCell(new Position(row, col));
    }
    
    public boolean isValid(Position pos) {
        return pos.getRow() >= 0 && pos.getRow() < rows &&
               pos.getCol() >= 0 && pos.getCol() < cols;
    }
    
    public boolean isWalkable(Position pos) {
        Cell cell = getCell(pos);
        return cell != null && cell.isWalkable();
    }
    
    public void setStartPosition(Position pos) {
        if (startPosition != null) {
            getCell(startPosition).setType(Cell.CellType.EMPTY);
        }
        this.startPosition = pos;
        getCell(pos).setType(Cell.CellType.START);
    }
    
    public Position getStartPosition() {
        return startPosition;
    }
    
    public void addDestination(Position pos) {
        if (!destinations.contains(pos)) {
            destinations.add(pos);
            getCell(pos).setType(Cell.CellType.DESTINATION);
        }
    }
    
    public void removeDestination(Position pos) {
        destinations.remove(pos);
        getCell(pos).setType(Cell.CellType.EMPTY);
    }
    
    public List<Position> getDestinations() {
        return new ArrayList<>(destinations);
    }
    
    public void setWall(Position pos, boolean isWall) {
        Cell cell = getCell(pos);
        if (cell != null) {
            cell.setType(isWall ? Cell.CellType.WALL : Cell.CellType.EMPTY);
        }
    }
    
    /**
     * Get all valid neighbors (4-directional movement)
     */
    public List<Position> getNeighbors(Position pos) {
        List<Position> neighbors = new ArrayList<>();
        int[][] directions = {{-1,0}, {0,1}, {1,0}, {0,-1}}; // N, E, S, W
        
        for (int[] dir : directions) {
            Position neighbor = new Position(
                pos.getRow() + dir[0],
                pos.getCol() + dir[1]
            );
            if (isValid(neighbor) && isWalkable(neighbor)) {
                neighbors.add(neighbor);
            }
        }
        return neighbors;
    }
    
    /**
     * Clear all destinations (for new game)
     */
    public void clearDestinations() {
        for (Position dest : new ArrayList<>(destinations)) {
            removeDestination(dest);
        }
    }
    
    /**
     * Get total number of cells
     */
    public int getTotalCells() {
        return rows * cols;
    }
}
