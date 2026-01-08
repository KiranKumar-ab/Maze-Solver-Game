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
    
    public AlgorithmResult(Path path, int nodesExplored, long executionTimeMs) {
        this.path = path;
        this.nodesExplored = nodesExplored;
        this.executionTimeMs = executionTimeMs;
        this.additionalData = new HashMap<>();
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
    
    @Override
    public String toString() {
        return String.format("Path length: %d, Nodes explored: %d, Time: %dms",
                           path.getLength(), nodesExplored, executionTimeMs);
    }
}
