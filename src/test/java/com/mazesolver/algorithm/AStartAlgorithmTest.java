package com.mazesolver.algorithm;

import com.mazesolver.model.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

class AStarAlgorithmTest {
    
    private Maze maze;
    private AStarAlgorithm astar;
    
    @BeforeEach
    void setUp() {
        maze = new Maze(10, 10);
        maze.setStartPosition(new Position(0, 0));
        astar = new AStarAlgorithm();
    }
    
    @Test
    void testFindPathStraightLine() {
        List<Position> destinations = List.of(new Position(0, 5));
        AlgorithmResult result = astar.findPath(maze, new Position(0, 0), destinations);
        
        assertNotNull(result);
        assertNotNull(result.getPath());
        assertTrue(result.getPath().getLength() >= 6);
    }
    
    @Test
    void testFindPathWithObstacles() {
        // Create a wall
        for (int i = 1; i < 9; i++) {
            maze.setWall(new Position(5, i), true);
        }
        
        List<Position> destinations = List.of(new Position(9, 5));
        AlgorithmResult result = astar.findPath(maze, new Position(0, 5), destinations);
        
        assertNotNull(result);
        assertTrue(result.getPath().getLength() > 0);
    }
    
    @Test
    void testMultipleDestinations() {
        List<Position> destinations = List.of(
            new Position(5, 5),
            new Position(9, 9)
        );
        
        AlgorithmResult result = astar.findPath(maze, new Position(0, 0), destinations);
        assertNotNull(result);
        assertTrue(result.getPath().getLength() > 0);
    }
    
    @Test
    void testAlgorithmName() {
        assertEquals("A*", astar.getAlgorithmName());
    }
    
    @Test
    void testPseudocodeNotEmpty() {
        String pseudocode = astar.getPseudocode();
        assertNotNull(pseudocode);
        assertFalse(pseudocode.isEmpty());
        assertTrue(pseudocode.contains("A*"));
    }
}
