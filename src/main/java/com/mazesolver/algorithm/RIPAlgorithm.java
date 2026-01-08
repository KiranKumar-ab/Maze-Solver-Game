package com.mazesolver.algorithm;

import com.mazesolver.model.*;
import com.mazesolver.routing.*;
import com.mazesolver.util.Constants;
import java.util.*;

public class RIPAlgorithm implements PathfindingAlgorithm {
    
    @Override
    public AlgorithmResult findPath(Maze maze, Position start, List<Position> destinations) {
        long startTime = System.currentTimeMillis();
        
        // Initialize routing tables for all nodes
        Map<Position, RoutingTable> routingTables = initializeRoutingTables(maze);
        
        // Run Bellman-Ford updates until convergence
        int iterations = runDistanceVectorProtocol(maze, routingTables);
        
        // Build path using routing tables
        List<Position> fullPath = buildPathFromRoutingTables(
            maze, routingTables, start, destinations
        );
        
        long endTime = System.currentTimeMillis();
        Path path = new Path(fullPath, getAlgorithmName());
        AlgorithmResult result = new AlgorithmResult(path, fullPath.size(), endTime - startTime);
        result.addData("iterations", iterations);
        result.addData("routingTables", routingTables);
        
        return result;
    }
    
    private Map<Position, RoutingTable> initializeRoutingTables(Maze maze) {
        Map<Position, RoutingTable> tables = new HashMap<>();
        
        for (int r = 0; r < maze.getRows(); r++) {
            for (int c = 0; c < maze.getColumns(); c++) {
                Position pos = new Position(r, c);
                if (maze.isWalkable(pos)) {
                    RoutingTable table = new RoutingTable(pos);
                    table.addRoute(pos, pos, 0); // Route to self
                    tables.put(pos, table);
                }
            }
        }
        
        return tables;
    }
    
    private int runDistanceVectorProtocol(Maze maze, Map<Position, RoutingTable> tables) {
        boolean changed = true;
        int iterations = 0;
        
        while (changed && iterations < Constants.RIP_MAX_HOP_COUNT) {
            changed = false;
            iterations++;
            
            for (Position pos : tables.keySet()) {
                RoutingTable currentTable = tables.get(pos);
                
                for (Position neighbor : maze.getNeighbors(pos)) {
                    RoutingTable neighborTable = tables.get(neighbor);
                    
                    // Update routes based on neighbor's table
                    for (RoutingEntry entry : neighborTable.getAllRoutes()) {
                        int newDistance = entry.getDistance() + 1;
                        
                        if (newDistance <= Constants.RIP_MAX_HOP_COUNT) {
                            boolean updated = currentTable.updateRoute(
                                entry.getDestination(), neighbor, newDistance
                            );
                            if (updated) changed = true;
                        }
                    }
                }
            }
        }
        
        return iterations;
    }
    
    private List<Position> buildPathFromRoutingTables(
        Maze maze, Map<Position, RoutingTable> tables, 
        Position start, List<Position> destinations) {
        
        List<Position> path = new ArrayList<>();
        Position current = start;
        Set<Position> visited = new HashSet<>();
        path.add(current);
        visited.add(current);
        
        Set<Position> remaining = new HashSet<>(destinations);
        
        while (!remaining.isEmpty()) {
            Position nearest = findNearestDestination(current, remaining, tables);
            if (nearest == null) break;
            
            List<Position> segment = followRoutingTable(tables, current, nearest, visited);
            if (segment.isEmpty()) break;
            
            path.addAll(segment);
            segment.forEach(visited::add);
            current = nearest;
            remaining.remove(nearest);
        }
        
        return path;
    }
    
    private Position findNearestDestination(Position current, Set<Position> destinations, 
                                           Map<Position, RoutingTable> tables) {
        RoutingTable table = tables.get(current);
        return destinations.stream()
            .filter(dest -> table.hasRoute(dest))
            .min(Comparator.comparingInt(dest -> table.getDistance(dest)))
            .orElse(null);
    }
    
    private List<Position> followRoutingTable(Map<Position, RoutingTable> tables, 
                                              Position start, Position goal, Set<Position> visited) {
        List<Position> path = new ArrayList<>();
        Position current = start;
        
        while (!current.equals(goal) && !visited.contains(current)) {
            RoutingTable table = tables.get(current);
            Position nextHop = table.getNextHop(goal);
            
            if (nextHop == null || nextHop.equals(current)) break;
            
            path.add(nextHop);
            current = nextHop;
        }
        
        return path;
    }
    
    @Override
    public String getAlgorithmName() {
        return "RIP";
    }
    
    @Override
    public String getPseudocode() {
        return """
            RIP (Distance Vector) ALGORITHM
            -------------------------------
            // Initialize routing tables
            for each node:
                routing_table[node][node] = 0
            
            // Bellman-Ford updates
            changed = true
            while changed and iterations < MAX_HOPS:
                changed = false
                for each node:
                    for each neighbor:
                        for each destination in neighbor's table:
                            new_distance = neighbor_distance[dest] + 1
                            if new_distance < current_distance[dest]:
                                update routing_table[node][dest] = new_distance
                                next_hop[dest] = neighbor
                                changed = true
            
            // Follow routing table to build path
            current = start
            while current != goal:
                current = next_hop[current][goal]
                add current to path""";
    }
}
