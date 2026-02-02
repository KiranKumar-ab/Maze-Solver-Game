package com.mazesolver.model;

import java.util.*;

/**
 * Represents the player in the maze
 */
public class Player {
    private Position currentPosition;
    private final Path traveledPath;
    private final Set<Position> visitedDestinations;
    private final Set<Position> uniqueCellsVisited; // Track unique cells for composite score
    private int moveCount;
    
    public Player(Position startPosition) {
        this.currentPosition = startPosition;
        this.traveledPath = new Path("Player");
        this.visitedDestinations = new HashSet<>();
        this.uniqueCellsVisited = new HashSet<>();
        this.moveCount = 0;
        traveledPath.addPosition(startPosition);
        uniqueCellsVisited.add(startPosition);
    }
    
    public void moveTo(Position newPosition) {
        this.currentPosition = newPosition;
        traveledPath.addPosition(newPosition);
        uniqueCellsVisited.add(newPosition);
        moveCount++;
    }
    
    public Position getCurrentPosition() {
        return currentPosition;
    }
    
    public Path getTraveledPath() {
        return traveledPath;
    }
    
    public int getMoveCount() {
        return moveCount;
    }
    
    public int getUniqueCellsVisited() {
        return uniqueCellsVisited.size();
    }
    
    public void visitDestination(Position dest) {
        visitedDestinations.add(dest);
    }
    
    public boolean hasVisitedDestination(Position dest) {
        return visitedDestinations.contains(dest);
    }
    
    public Set<Position> getVisitedDestinations() {
        return new HashSet<>(visitedDestinations);
    }
    
    public int getDestinationsVisited() {
        return visitedDestinations.size();
    }
    
    public void reset(Position startPosition) {
        this.currentPosition = startPosition;
        this.traveledPath.getPositions().clear();
        this.traveledPath.addPosition(startPosition);
        this.visitedDestinations.clear();
        this.uniqueCellsVisited.clear();
        this.uniqueCellsVisited.add(startPosition);
        this.moveCount = 0;
    }
}
