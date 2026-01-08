package com.mazesolver.model;

import java.util.*;

/**
 * Manages the overall game state
 */
public class GameState {
    
    public enum State {
        MENU,
        PLAYING,
        PAUSED,
        FINISHED
    }
    
    private final Maze maze;
    private final Player player;
    private State currentState;
    private long startTime;
    private long elapsedTime;
    private final Map<String, Path> algorithmPaths;
    private final Map<String, Integer> algorithmNodesExplored;
    
    public GameState(Maze maze) {
        this.maze = maze;
        this.player = new Player(maze.getStartPosition());
        this.currentState = State.MENU;
        this.algorithmPaths = new HashMap<>();
        this.algorithmNodesExplored = new HashMap<>();
    }
    
    public Maze getMaze() { return maze; }
    public Player getPlayer() { return player; }
    public State getCurrentState() { return currentState; }
    
    public void setState(State state) {
        this.currentState = state;
        if (state == State.PLAYING && startTime == 0) {
            startTime = System.currentTimeMillis();
        }
    }
    
    public void startGame() {
        setState(State.PLAYING);
        startTime = System.currentTimeMillis();
    }
    
    public void pauseGame() {
        if (currentState == State.PLAYING) {
            setState(State.PAUSED);
        }
    }
    
    public void resumeGame() {
        if (currentState == State.PAUSED) {
            setState(State.PLAYING);
        }
    }
    
    public void finishGame() {
        setState(State.FINISHED);
        elapsedTime = System.currentTimeMillis() - startTime;
    }
    
    public long getElapsedTime() {
        if (currentState == State.PLAYING) {
            return System.currentTimeMillis() - startTime;
        }
        return elapsedTime;
    }
    
    public void addAlgorithmPath(String algorithmName, Path path, int nodesExplored) {
        algorithmPaths.put(algorithmName, path);
        algorithmNodesExplored.put(algorithmName, nodesExplored);
    }
    
    public Map<String, Path> getAlgorithmPaths() {
        return new HashMap<>(algorithmPaths);
    }
    
    public Map<String, Integer> getAlgorithmNodesExplored() {
        return new HashMap<>(algorithmNodesExplored);
    }
    
    public boolean hasCollectedAllDestinations() {
        return player.getDestinationsVisited() == maze.getDestinations().size();
    }
    
    public int calculateScore() {
        // Base score from destinations collected
        int score = player.getDestinationsVisited() * 100;
        
        // Find best algorithm path length
        int bestPathLength = algorithmPaths.values().stream()
            .mapToInt(Path::getLength)
            .min()
            .orElse(player.getMoveCount());
        
        // Penalty for extra steps
        int extraSteps = Math.max(0, player.getMoveCount() - bestPathLength);
        score -= extraSteps * 2;
        
        // Efficiency bonus
        if (bestPathLength > 0) {
            double efficiency = (double) bestPathLength / player.getMoveCount();
            score += (int) (efficiency * 100);
        }
        
        return Math.max(0, score);
    }
    
    public void reset() {
        player.reset(maze.getStartPosition());
        currentState = State.MENU;
        startTime = 0;
        elapsedTime = 0;
        algorithmPaths.clear();
        algorithmNodesExplored.clear();
    }
}
