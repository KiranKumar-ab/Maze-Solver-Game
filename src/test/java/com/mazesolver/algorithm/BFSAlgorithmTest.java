package com.mazesolver.algorithm;

import com.mazesolver.model.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

class BFSAlgorithmTest {
    
    private Maze maze;
    private BFSAlgorithm bfs;
    
    @BeforeEach
    void setUp() {
        maze = new Maze(10, 10);
        bfs = new BFSAlgorithm();
    }
    
    @Test
    void testFindShortestPath() {
        List<Position> destinations = List.of(new Position(5, 5));
        AlgorithmResult result = bfs.findPath(maze, new Position(0, 0), destinations);
        
        assertNotNull(result);
        // BFS guarantees shortest path in unweighted graph
        assertEquals(11, result.getPath().getLength()); // Manhattan distance + 1
    }
    
    @Test
    void testAlgorithmName() {
        assertEquals("BFS", bfs.getAlgorithmName());
    }
}
