package com.mazesolver.model;

/**
 * Represents a single cell in the maze
 */
public class Cell {
    
    public enum CellType {
        EMPTY,
        WALL,
        START,
        DESTINATION
    }
    
    private final Position position;
    private CellType type;
    private int areaId; // For OSPF multi-area
    
    public Cell(Position position, CellType type) {
        this.position = position;
        this.type = type;
        this.areaId = 0; // Default backbone area
    }
    
    public Position getPosition() { return position; }
    public CellType getType() { return type; }
    public void setType(CellType type) { this.type = type; }
    
    public int getAreaId() { return areaId; }
    public void setAreaId(int areaId) { this.areaId = areaId; }
    
    public boolean isWalkable() {
        return type != CellType.WALL;
    }
    
    public boolean isDestination() {
        return type == CellType.DESTINATION;
    }
    
    @Override
    public String toString() {
        return position + ":" + type;
    }
}
