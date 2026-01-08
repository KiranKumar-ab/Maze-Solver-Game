package com.mazesolver.algorithm;

import com.mazesolver.model.*;
import java.util.List;

/**
 * Interface for all pathfinding algorithms
 */
public interface PathfindingAlgorithm {
    
    /**
     * Find path from start to all destinations
     * @param maze The maze to solve
     * @param start Starting position
     * @param destinations List of destinations to visit
     * @return Algorithm result containing path and metrics
     */
    AlgorithmResult findPath(Maze maze, Position start, List<Position> destinations);
    
    /**
     * Get the name of this algorithm
     */
    String getAlgorithmName();
    
    /**
     * Get pseudocode for educational display
     */
    String getPseudocode();
}
