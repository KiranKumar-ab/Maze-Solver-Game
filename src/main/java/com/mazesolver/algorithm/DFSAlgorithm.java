package com.mazesolver.algorithm;

import com.mazesolver.model.*;
import java.util.*;

public class DFSAlgorithm implements PathfindingAlgorithm {
    
    @Override
    public AlgorithmResult findPath(Maze maze, Position start, List<Position> destinations) {
        long startTime = System.currentTimeMillis();
        List<Position> fullPath = new ArrayList<>();
        int totalNodesExplored = 0;
        
        Position current = start;
        Set<Position> remainingDests = new HashSet<>(destinations);
        
        while (!remainingDests.isEmpty()) {
            List<Position> segment = dfs(maze, current, remainingDests);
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
    
    private List<Position> dfs(Maze maze, Position start, Set<Position> goals) {
        Stack<Position> stack = new Stack<>();
        Map<Position, Position> parent = new HashMap<>();
        Set<Position> visited = new HashSet<>();
        
        stack.push(start);
        parent.put(start, null);
        
        while (!stack.isEmpty()) {
            Position current = stack.pop();
            
            if (visited.contains(current)) continue;
            visited.add(current);
            
            if (goals.contains(current)) {
                return reconstructPath(parent, current);
            }
            
            for (Position neighbor : maze.getNeighbors(current)) {
                if (!visited.contains(neighbor)) {
                    parent.putIfAbsent(neighbor, current);
                    stack.push(neighbor);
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
        return "DFS";
    }
    
    @Override
    public String getPseudocode() {
        return """
            DFS ALGORITHM
            -------------
            stack = {start}
            visited = {}
            parent = {}
            
            while stack not empty:
                current = stack.pop()
                if current in visited:
                    continue
                visited.add(current)
                
                if current is goal:
                    return reconstruct_path(parent, current)
                
                for each neighbor of current:
                    if neighbor not in visited:
                        parent[neighbor] = current
                        stack.push(neighbor)
            
            return failure""";
    }
}
