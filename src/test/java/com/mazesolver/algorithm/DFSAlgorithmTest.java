package com.mazesolver.algorithm;

import com.mazesolver.model.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

class DFSAlgorithmTest {
    
    private Maze maze;
    private DFSAlgorithm dfs;
    
    @BeforeEach
    void setUp() {
        maze = new Maze(10, 10);
        dfs = new DFSAlgorithm();
    }
    
    @Test
    void testFindPath() {
        List<Position> destinations = List.of(new Position(5, 5));
        AlgorithmResult result = dfs.findPath(maze, new Position(0, 0), destinations);
        
        assertNotNull(result);
        assertTrue(result.getPath().getLength() > 0);
        // DFS doesn't guarantee shortest path
    }
    
    @Test
    void testAlgorithmName() {
        assertEquals("DFS", dfs.getAlgorithmName());
    }
}
