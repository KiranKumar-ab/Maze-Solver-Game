package com.mazesolver.algorithm;

import com.mazesolver.model.*;
import java.util.*;

/**
 * Container for algorithm execution results
 */
public class AlgorithmResult {
    private final Path path;
    private final int nodesExplored;
    private final long executionTimeMs;
    private final Map<String, Object> additionalData;
    private double compositeScore; // Comparative scoring metric
    
    public AlgorithmResult(Path path, int nodesExplored, long executionTimeMs) {
        this.path = path;
        this.nodesExplored = nodesExplored;
        this.executionTimeMs = executionTimeMs;
        this.additionalData = new HashMap<>();
        this.compositeScore = 0.0;
    }
    
    public Path getPath() { return path; }
    public int getNodesExplored() { return nodesExplored; }
    public long getExecutionTimeMs() { return executionTimeMs; }
    
    public void addData(String key, Object value) {
        additionalData.put(key, value);
    }
    
    public Object getData(String key) {
        return additionalData.get(key);
    }
    
    public Map<String, Object> getAllData() {
        return new HashMap<>(additionalData);
    }
    
    public double getCompositeScore() { return compositeScore; }
    public void setCompositeScore(double score) { this.compositeScore = score; }
    
    @Override
    public String toString() {
        return String.format("Path length: %d, Nodes explored: %d, Time: %dms, Score: %.2f",
                           path.getLength(), nodesExplored, executionTimeMs, compositeScore);
    }
}
