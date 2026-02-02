package com.mazesolver.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

class MazeTest {
    
    private Maze maze;
    
    @BeforeEach
    void setUp() {
        maze = new Maze(10, 10);
    }
    
    @Test
    void testMazeCreation() {
        assertNotNull(maze);
        assertEquals(10, maze.getRows());
        assertEquals(10, maze.getColumns());
    }
    
    @Test
    void testSetStartPosition() {
        Position start = new Position(1, 1);
        maze.setStartPosition(start);
        assertEquals(start, maze.getStartPosition());
        assertEquals(Cell.CellType.START, maze.getCell(start).getType());
    }
    
    @Test
    void testAddDestination() {
        Position dest = new Position(5, 5);
        maze.addDestination(dest);
        assertTrue(maze.getDestinations().contains(dest));
        assertEquals(Cell.CellType.DESTINATION, maze.getCell(dest).getType());
    }
    
    @Test
    void testSetWall() {
        Position pos = new Position(3, 3);
        maze.setWall(pos, true);
        assertFalse(maze.isWalkable(pos));
        
        maze.setWall(pos, false);
        assertTrue(maze.isWalkable(pos));
    }
    
    @Test
    void testGetNeighbors() {
        Position center = new Position(5, 5);
        List<Position> neighbors = maze.getNeighbors(center);
        
        assertEquals(4, neighbors.size());
        assertTrue(neighbors.contains(new Position(4, 5))); // North
        assertTrue(neighbors.contains(new Position(6, 5))); // South
        assertTrue(neighbors.contains(new Position(5, 4))); // West
        assertTrue(neighbors.contains(new Position(5, 6))); // East
    }
    
    @Test
    void testGetNeighborsWithWalls() {
        Position center = new Position(5, 5);
        maze.setWall(new Position(4, 5), true); // Block north
        
        List<Position> neighbors = maze.getNeighbors(center);
        assertEquals(3, neighbors.size());
        assertFalse(neighbors.contains(new Position(4, 5)));
    }
    
    @Test
    void testIsValid() {
        assertTrue(maze.isValid(new Position(0, 0)));
        assertTrue(maze.isValid(new Position(9, 9)));
        assertFalse(maze.isValid(new Position(-1, 0)));
        assertFalse(maze.isValid(new Position(0, 10)));
        assertFalse(maze.isValid(new Position(10, 0)));
    }
}
