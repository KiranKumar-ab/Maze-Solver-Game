package com.mazesolver.algorithm;

import com.mazesolver.model.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

class OSPFAlgorithmTest {
    
    private Maze maze;
    private OSPFAlgorithm ospf;
    
    @BeforeEach
    void setUp() {
        maze = new Maze(10, 10);
        ospf = new OSPFAlgorithm();
    }
    
    @Test
    void testFindPath() {
        List<Position> destinations = List.of(new Position(5, 5));
        AlgorithmResult result = ospf.findPath(maze, new Position(0, 0), destinations);
        
        assertNotNull(result);
        assertNotNull(result.getPath());
        assertTrue(result.getPath().getLength() > 0);
    }
    
    @Test
    void testSPFTreeCreation() {
        List<Position> destinations = List.of(new Position(5, 5));
        AlgorithmResult result = ospf.findPath(maze, new Position(0, 0), destinations);
        
        assertNotNull(result.getData("spfTrees"));
    }
    
    @Test
    void testAlgorithmName() {
        assertEquals("OSPF", ospf.getAlgorithmName());
    }
    
    @Test
    void testMultiArea() {
        List<Position> destinations = List.of(new Position(9, 9));
        AlgorithmResult result = ospf.findPath(maze, new Position(0, 0), destinations);
        
        // Should handle multi-area routing
        assertTrue(result.getPath().getLength() > 0);
    }
}
