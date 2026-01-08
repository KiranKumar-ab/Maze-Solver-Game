package com.mazesolver.model;

/**
 * Represents a user's score
 */
public class UserScore implements Comparable<UserScore> {
    private String username;
    private int score;
    private int pathLength;
    private int nodesExplored;
    private String algorithm;
    private String mazeSize;
    private long timestamp;
    
    public UserScore(String username, int score, int pathLength, int nodesExplored,
                    String algorithm, String mazeSize) {
        this.username = username;
        this.score = score;
        this.pathLength = pathLength;
        this.nodesExplored = nodesExplored;
        this.algorithm = algorithm;
        this.mazeSize = mazeSize;
        this.timestamp = System.currentTimeMillis();
    }
    
    // Getters and setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    
    public int getPathLength() { return pathLength; }
    public void setPathLength(int pathLength) { this.pathLength = pathLength; }
    
    public int getNodesExplored() { return nodesExplored; }
    public void setNodesExplored(int nodesExplored) { this.nodesExplored = nodesExplored; }
    
    public String getAlgorithm() { return algorithm; }
    public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }
    
    public String getMazeSize() { return mazeSize; }
    public void setMazeSize(String mazeSize) { this.mazeSize = mazeSize; }
    
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    
    @Override
    public int compareTo(UserScore other) {
        return Integer.compare(other.score, this.score); // Descending order
    }
    
    @Override
    public String toString() {
        return String.format("%s: %d points (Path: %d, Nodes: %d)", 
                           username, score, pathLength, nodesExplored);
    }
}
