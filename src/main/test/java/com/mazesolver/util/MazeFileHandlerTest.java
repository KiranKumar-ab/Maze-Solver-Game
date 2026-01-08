package com.mazesolver.util;

import com.mazesolver.model.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;

class MazeFileHandlerTest {
    
    private static final String TEST_FILENAME = "test_maze.txt";
    
    @AfterEach
    void cleanup() {
        try {
            MazeFileHandler.deleteMaze(TEST_FILENAME);
        } catch (IOException e) {
            // Ignore
        }
    }
    
    @Test
    void testSaveAndLoadMaze() throws IOException {
        // Create test maze
        Maze original = new Maze(10, 10);
        original.setStartPosition(new Position(1, 1));
        original.addDestination(new Position(8, 8));
        original.setWall(new Position(5, 5), true);
        
        // Save
        MazeFileHandler.saveMaze(original, TEST_FILENAME);
        assertTrue(MazeFileHandler.mazeExists(TEST_FILENAME));
        
        // Load
        Maze loaded = MazeFileHandler.loadMaze(TEST_FILENAME);
        
        // Verify
        assertEquals(original.getRows(), loaded.getRows());
        assertEquals(original.getColumns(), loaded.getColumns());
        assertEquals(original.getStartPosition(), loaded.getStartPosition());
        assertEquals(original.getDestinations().size(), loaded.getDestinations().size());
    }
    
    @Test
    void testLoadNonexistentMaze() {
        assertThrows(IOException.class, () -> {
            MazeFileHandler.loadMaze("nonexistent.txt");
        });
    }
}
