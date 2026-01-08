package com.mazesolver.algorithm;

import com.mazesolver.model.*;
import java.util.*;

public class BFSAlgorithm implements PathfindingAlgorithm {
    
    @Override
    public AlgorithmResult findPath(Maze maze, Position start, List<Position> destinations) {
        long startTime = System.currentTimeMillis();
        List<Position> fullPath = new ArrayList<>();
        int totalNodesExplored = 0;
        
        Position current = start;
        Set<Position> remainingDests = new HashSet<>(destinations);
        
        while (!remainingDests.isEmpty()) {
            List<Position> segment = bfs(maze, current, remainingDests);
            if (segment.isEmpty()) break;
            
            totalNodesExplored += segment.size();
            if (!fullPath.isEmpty()) segment.remove(0);
            fullPath.addAll(segment);
            
            current = segment.get(segment.size() - 1);
            remainingDests.remove(current);
        }
        
        long endTime = System.currentTimeMillis();
        Path path = new Path(fullPath, getAlgorithmName());
        return new AlgorithmResult(path, totalNodesExplored, endTime - startTime);
    }
    
    private List<Position> bfs(Maze maze, Position start, Set<Position> goals) {
        Queue<Position> queue = new LinkedList<>();
        Map<Position, Position> parent = new HashMap<>();
        Set<Position> visited = new HashSet<>();
        
        queue.add(start);
        visited.add(start);
        parent.put(start, null);
        
        while (!queue.isEmpty()) {
            Position current = queue.poll();
            
            if (goals.contains(current)) {
                return reconstructPath(parent, current);
            }
            
            for (Position neighbor : maze.getNeighbors(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    parent.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }
        
        return new ArrayList<>();
    }
    
    private List<Position> reconstructPath(Map<Position, Position> parent, Position end) {
        List<Position> path = new ArrayList<>();
        Position current = end;
        while (current != null) {
            path.add(0, current);
            current = parent.get(current);
        }
        return path;
    }
    
    @Override
    public String getAlgorithmName() {
        return "BFS";
    }
    
    @Override
    public String getPseudocode() {
        return """
            BFS ALGORITHM
            -------------
            queue = {start}
            visited = {start}
            parent = {}
            
            while queue not empty:
                current = queue.dequeue()
                if current is goal:
                    return reconstruct_path(parent, current)
                
                for each neighbor of current:
                    if neighbor not in visited:
                        visited.add(neighbor)
                        parent[neighbor] = current
                        queue.enqueue(neighbor)
            
            return failure""";
    }
}
