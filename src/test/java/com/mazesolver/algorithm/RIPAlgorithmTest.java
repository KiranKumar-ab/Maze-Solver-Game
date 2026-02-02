package com.mazesolver.algorithm;

import com.mazesolver.model.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

class RIPAlgorithmTest {
    
    private Maze maze;
    private RIPAlgorithm rip;
    
    @BeforeEach
    void setUp() {
        maze = new Maze(10, 10);
        rip = new RIPAlgorithm();
    }
    
    @Test
    void testFindPath() {
        List<Position> destinations = List.of(new Position(5, 5));
        AlgorithmResult result = rip.findPath(maze, new Position(0, 0), destinations);
        
        assertNotNull(result);
        assertNotNull(result.getPath());
        assertTrue(result.getPath().getLength() > 0);
    }
    
    @Test
    void testRoutingTableCreation() {
        List<Position> destinations = List.of(new Position(5, 5));
        AlgorithmResult result = rip.findPath(maze, new Position(0, 0), destinations);
        
        assertNotNull(result.getData("routingTables"));
    }
    
    @Test
    void testAlgorithmName() {
        assertEquals("RIP", rip.getAlgorithmName());
    }
}
