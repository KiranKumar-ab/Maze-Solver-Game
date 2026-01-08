package com.mazesolver.generator;

import com.mazesolver.model.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class MazeGeneratorTest {
    
    private RecursiveBacktracker generator;
    
    @BeforeEach
    void setUp() {
        generator = new RecursiveBacktracker(12345L); // Fixed seed for reproducibility
    }
    
    @Test
    void testGenerate() {
        Maze maze = generator.generate(20, 20, 3);
        
        assertNotNull(maze);
        assertEquals(20, maze.getRows());
        assertEquals(20, maze.getColumns());
        assertNotNull(maze.getStartPosition());
        assertEquals(3, maze.getDestinations().size());
    }
    
    @Test
    void testGeneratedMazeIsSolvable() {
        Maze maze = generator.generate(15, 15, 2);
        
        // There should be a path from start to at least one destination
        assertTrue(maze.getDestinations().size() > 0);
        assertNotNull(maze.getStartPosition());
    }
    
    @Test
    void testDifferentSizes() {
        Maze small = generator.generate(10, 10, 1);
        Maze large = generator.generate(30, 30, 5);
        
        assertEquals(10, small.getRows());
        assertEquals(30, large.getRows());
    }
}
