package com.mazesolver.algorithm;

import com.mazesolver.util.Constants;

/**
 * Factory for creating pathfinding algorithm instances
 * Allows easy addition of new algorithms
 */
public class AlgorithmFactory {
    
    /**
     * Create algorithm instance by name
     */
    public static PathfindingAlgorithm createAlgorithm(String algorithmName) {
        return switch (algorithmName) {
            case Constants.ALGO_ASTAR -> new AStarAlgorithm();
            case Constants.ALGO_BFS -> new BFSAlgorithm();
            case Constants.ALGO_DFS -> new DFSAlgorithm();
//            case Constants.ALGO_RIP -> new RIPAlgorithm();
            case Constants.ALGO_OSPF -> new OSPFAlgorithm();
            default -> throw new IllegalArgumentException("Unknown algorithm: " + algorithmName);
        };
    }
    
    /**
     * Get all available algorithm names
     */
    public static String[] getAllAlgorithmNames() {
        return new String[] {
            Constants.ALGO_ASTAR,
            Constants.ALGO_BFS,
            Constants.ALGO_DFS,
//            Constants.ALGO_RIP,
            Constants.ALGO_OSPF
        };
    }
    
    /**
     * Check if algorithm name is valid
     */
    public static boolean isValidAlgorithm(String algorithmName) {
        try {
            createAlgorithm(algorithmName);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
