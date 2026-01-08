package com.mazesolver.generator;

import com.mazesolver.model.Maze;

/**
 * Interface for maze generation algorithms
 */
public interface MazeGenerator {
    /**
     * Generate a new maze
     * @param rows Number of rows
     * @param cols Number of columns
     * @param numDestinations Number of destinations to place
     * @return Generated maze
     */
    Maze generate(int rows, int cols, int numDestinations);
}
