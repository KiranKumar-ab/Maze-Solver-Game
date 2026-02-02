package com.mazesolver.util;

import com.mazesolver.model.Maze;
import com.mazesolver.model.Cell;
import com.mazesolver.model.Position;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Handles saving and loading mazes to/from text files
 */
public class MazeFileHandler {
    
    /**
     * Save maze to file
     */
    public static void saveMaze(Maze maze, String filename) throws IOException {
        java.nio.file.Path dir = Paths.get(Constants.MAZES_DIR);
        Files.createDirectories(dir);
        
        java.nio.file.Path filepath = dir.resolve(filename);
        
        try (BufferedWriter writer = Files.newBufferedWriter(filepath)) {
            writer.write("rows=" + maze.getRows());
            writer.newLine();
            writer.write("cols=" + maze.getColumns());
            writer.newLine();
            writer.write("s");
            writer.newLine();
            
            // Write maze grid
            for (int r = 0; r < maze.getRows(); r++) {
                for (int c = 0; c < maze.getColumns(); c++) {
                    Cell cell = maze.getCell(r, c);
                    char ch = switch (cell.getType()) {
                        case WALL -> '#';
                        case DESTINATION -> 'd';
                        case START -> 'S';
                        default -> '.';
                    };
                    writer.write(ch);
                }
                writer.newLine();
            }
            
            writer.write("e");
            writer.newLine();
        }
    }
    
    /**
     * Load maze from file
     */
    public static Maze loadMaze(String filename) throws IOException {
        java.nio.file.Path filepath = Paths.get(Constants.MAZES_DIR, filename);
        
        if (!Files.exists(filepath)) {
            throw new FileNotFoundException("Maze file not found: " + filename);
        }
        
        try (BufferedReader reader = Files.newBufferedReader(filepath)) {
            // Read dimensions
            String rowsLine = reader.readLine();
            String colsLine = reader.readLine();
            
            int rows = Integer.parseInt(rowsLine.split("=")[1]);
            int cols = Integer.parseInt(colsLine.split("=")[1]);
            
            Maze maze = new Maze(rows, cols);
            
            // Skip 's' marker
            reader.readLine();
            
            // Read maze grid
            for (int r = 0; r < rows; r++) {
                String line = reader.readLine();
                if (line == null || line.equals("e")) break;
                
                for (int c = 0; c < Math.min(line.length(), cols); c++) {
                    char ch = line.charAt(c);
                    Position pos = new Position(r, c);
                    
                    switch (ch) {
                        case '#' -> maze.setWall(pos, true);
                        case 'S' -> maze.setStartPosition(pos);
                        case 'd' -> maze.addDestination(pos);
                        default -> maze.setWall(pos, false);
                    }
                }
            }
            
            return maze;
        }
    }
    
    /**
     * List all saved maze files
     */
    public static List<String> listMazeFiles() throws IOException {
        java.nio.file.Path dir = Paths.get(Constants.MAZES_DIR);
        
        if (!Files.exists(dir)) {
            return new ArrayList<>();
        }
        
        List<String> files = new ArrayList<>();
        try (var stream = Files.list(dir)) {
            stream.filter(path -> path.toString().endsWith(".txt"))
                  .forEach(path -> files.add(path.getFileName().toString()));
        }
        
        return files;
    }
    
    /**
     * Check if maze file exists
     */
    public static boolean mazeExists(String filename) {
        java.nio.file.Path filepath = Paths.get(Constants.MAZES_DIR, filename);
        return Files.exists(filepath);
    }
    
    /**
     * Delete maze file
     */
    public static boolean deleteMaze(String filename) throws IOException {
        java.nio.file.Path filepath = Paths.get(Constants.MAZES_DIR, filename);
        return Files.deleteIfExists(filepath);
    }
}
