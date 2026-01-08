package com.mazesolver.model;

import java.util.*;

/**
 * Represents a path through the maze
 */
public class Path {
    private final List<Position> positions;
    private final String algorithmName;
    
    public Path(String algorithmName) {
        this.positions = new ArrayList<>();
        this.algorithmName = algorithmName;
    }
    
    public Path(List<Position> positions, String algorithmName) {
        this.positions = new ArrayList<>(positions);
        this.algorithmName = algorithmName;
    }
    
    public void addPosition(Position pos) {
        positions.add(pos);
    }
    
    public List<Position> getPositions() {
        return Collections.unmodifiableList(positions);
    }
    
    public int getLength() {
        return positions.size();
    }
    
    public String getAlgorithmName() {
        return algorithmName;
    }
    
    public boolean contains(Position pos) {
        return positions.contains(pos);
    }
    
    public Position getLastPosition() {
        return positions.isEmpty() ? null : positions.get(positions.size() - 1);
    }
    
    @Override
    public String toString() {
        return algorithmName + " Path (length=" + getLength() + ")";
    }
}
