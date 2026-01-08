package com.mazesolver.algorithm;

import com.mazesolver.model.*;
import com.mazesolver.routing.*;
import java.util.*;

public class OSPFAlgorithm implements PathfindingAlgorithm {
    
    @Override
    public AlgorithmResult findPath(Maze maze, Position start, List<Position> destinations) {
        long startTime = System.currentTimeMillis();
        
        // Assign areas to cells (multi-area OSPF)
        assignAreas(maze);
        
        // Each node builds complete topology and runs Dijkstra
        Map<Position, Map<Position, Position>> shortestPaths = 
            buildShortestPathTrees(maze);
        
        // Build path using SPF trees
        List<Position> fullPath = buildPathFromSPF(
            maze, shortestPaths, start, destinations
        );
        
        long endTime = System.currentTimeMillis();
        Path path = new Path(fullPath, getAlgorithmName());
        AlgorithmResult result = new AlgorithmResult(path, fullPath.size(), endTime - startTime);
        result.addData("spfTrees", shortestPaths);
        
        return result;
    }
    
    private void assignAreas(Maze maze) {
        // Divide maze into areas for multi-area OSPF
        int rows = maze.getRows();
        int cols = maze.getColumns();
        int areaRows = rows / 2;
        
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell cell = maze.getCell(r, c);
                if (cell.isWalkable()) {
                    int areaId = (r < areaRows) ? 0 : 1; // Area 0 (backbone) or Area 1
                    cell.setAreaId(areaId);
                }
            }
        }
    }
    
    private Map<Position, Map<Position, Position>> buildShortestPathTrees(Maze maze) {
        Map<Position, Map<Position, Position>> allTrees = new HashMap<>();
        
        for (int r = 0; r < maze.getRows(); r++) {
            for (int c = 0; c < maze.getColumns(); c++) {
                Position source = new Position(r, c);
                if (maze.isWalkable(source)) {
                    Map<Position, Position> spfTree = runDijkstra(maze, source);
                    allTrees.put(source, spfTree);
                }
            }
        }
        
        return allTrees;
    }
    
    private Map<Position, Position> runDijkstra(Maze maze, Position source) {
        Map<Position, Integer> distance = new HashMap<>();
        Map<Position, Position> parent = new HashMap<>();
        PriorityQueue<Position> pq = new PriorityQueue<>(
            Comparator.comparingInt(p -> distance.getOrDefault(p, Integer.MAX_VALUE))
        );
        
        distance.put(source, 0);
        parent.put(source, null);
        pq.add(source);
        
        while (!pq.isEmpty()) {
            Position current = pq.poll();
            int currentDist = distance.get(current);
            
            for (Position neighbor : maze.getNeighbors(current)) {
                int newDist = currentDist + 1; // Cost = 1 (non-weighted)
                
                if (newDist < distance.getOrDefault(neighbor, Integer.MAX_VALUE)) {
                    distance.put(neighbor, newDist);
                    parent.put(neighbor, current);
                    pq.remove(neighbor);
                    pq.add(neighbor);
                }
            }
        }
        
        return parent;
    }
    
    private List<Position> buildPathFromSPF(
        Maze maze, Map<Position, Map<Position, Position>> spfTrees,
        Position start, List<Position> destinations) {
        
        List<Position> path = new ArrayList<>();
        Position current = start;
        path.add(current);
        
        Set<Position> remaining = new HashSet<>(destinations);
        
        while (!remaining.isEmpty()) {
            Position nearest = findNearestDestination(current, remaining, spfTrees);
            if (nearest == null) break;
            
            List<Position> segment = extractPath(spfTrees.get(current), nearest);
            if (segment.isEmpty()) break;
            
            segment.remove(0); // Remove duplicate start
            path.addAll(segment);
            current = nearest;
            remaining.remove(nearest);
        }
        
        return path;
    }
    
    private Position findNearestDestination(Position current, Set<Position> destinations,
                                           Map<Position, Map<Position, Position>> spfTrees) {
        Map<Position, Position> tree = spfTrees.get(current);
        return destinations.stream()
            .filter(tree::containsKey)
            .min(Comparator.comparingInt(dest -> getPathLength(tree, dest)))
            .orElse(null);
    }
    
    private int getPathLength(Map<Position, Position> tree, Position dest) {
        int length = 0;
        Position current = dest;
        while (tree.get(current) != null) {
            length++;
            current = tree.get(current);
        }
        return length;
    }
    
    private List<Position> extractPath(Map<Position, Position> tree, Position dest) {
        List<Position> path = new ArrayList<>();
        Position current = dest;
        
        while (current != null) {
            path.add(0, current);
            current = tree.get(current);
        }
        
        return path;
    }
    
    @Override
    public String getAlgorithmName() {
        return "OSPF";
    }
    
    @Override
    public String getPseudocode() {
        return """
            OSPF (Link State) ALGORITHM
            ---------------------------
            // Each node builds complete topology database
            for each node:
                topology_db = flood_LSAs()  // All nodes get same info
            
            // Each node independently runs SPF (Dijkstra)
            for each node as source:
                distance[source] = 0
                pq.add(source)
                
                while pq not empty:
                    current = pq.extract_min()
                    for each neighbor of current:
                        new_dist = distance[current] + cost(current, neighbor)
                        if new_dist < distance[neighbor]:
                            distance[neighbor] = new_dist
                            parent[neighbor] = current
                            pq.add(neighbor)
            
            // Follow SPF tree to build path
            path = reconstruct_path(parent, start, goal)""";
    }
}
