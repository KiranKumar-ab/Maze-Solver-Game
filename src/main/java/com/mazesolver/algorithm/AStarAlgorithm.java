package com.mazesolver.algorithm;

import com.mazesolver.model.*;
import java.util.*;

public class AStarAlgorithm implements PathfindingAlgorithm {
    
    private static class Node implements Comparable<Node> {
        Position pos;
        double g, h, f;
        Node parent;
        
        Node(Position pos, double g, double h, Node parent) {
            this.pos = pos;
            this.g = g;
            this.h = h;
            this.f = g + h;
            this.parent = parent;
        }
        
        @Override
        public int compareTo(Node other) {
            return Double.compare(this.f, other.f);
        }
    }
    
    @Override
    public AlgorithmResult findPath(Maze maze, Position start, List<Position> destinations) {
        long startTime = System.currentTimeMillis();
        List<Position> fullPath = new ArrayList<>();
        int totalNodesExplored = 0;
        
        Position current = start;
        List<Position> remainingDests = new ArrayList<>(destinations);
        
        // Visit each destination using A*
        while (!remainingDests.isEmpty()) {
            Position nearestDest = findNearestDestination(current, remainingDests);
            List<Position> segment = findPathSegment(maze, current, nearestDest);
            
            if (segment.isEmpty()) break;
            
            totalNodesExplored += segment.size();
            if (!fullPath.isEmpty()) segment.remove(0); // Remove duplicate start
            fullPath.addAll(segment);
            
            current = nearestDest;
            remainingDests.remove(nearestDest);
        }
        
        long endTime = System.currentTimeMillis();
        Path path = new Path(fullPath, getAlgorithmName());
        return new AlgorithmResult(path, totalNodesExplored, endTime - startTime);
    }
    
    private Position findNearestDestination(Position current, List<Position> destinations) {
        return destinations.stream()
            .min(Comparator.comparingInt(dest -> current.manhattanDistance(dest)))
            .orElse(destinations.get(0));
    }
    
    private List<Position> findPathSegment(Maze maze, Position start, Position goal) {
        PriorityQueue<Node> openSet = new PriorityQueue<>();
        Map<Position, Double> gScore = new HashMap<>();
        Set<Position> closedSet = new HashSet<>();
        
        Node startNode = new Node(start, 0, heuristic(start, goal), null);
        openSet.add(startNode);
        gScore.put(start, 0.0);
        
        while (!openSet.isEmpty()) {
            Node current = openSet.poll();
            
            if (current.pos.equals(goal)) {
                return reconstructPath(current);
            }
            
            closedSet.add(current.pos);
            
            for (Position neighbor : maze.getNeighbors(current.pos)) {
                if (closedSet.contains(neighbor)) continue;
                
                double tentativeG = current.g + 1;
                
                if (tentativeG < gScore.getOrDefault(neighbor, Double.MAX_VALUE)) {
                    gScore.put(neighbor, tentativeG);
                    double h = heuristic(neighbor, goal);
                    Node neighborNode = new Node(neighbor, tentativeG, h, current);
                    openSet.add(neighborNode);
                }
            }
        }
        
        return new ArrayList<>();
    }
    
    private double heuristic(Position a, Position b) {
        return a.manhattanDistance(b);
    }
    
    private List<Position> reconstructPath(Node node) {
        List<Position> path = new ArrayList<>();
        while (node != null) {
            path.add(0, node.pos);
            node = node.parent;
        }
        return path;
    }
    
    @Override
    public String getAlgorithmName() {
        return "A*";
    }
    
    @Override
    public String getPseudocode() {
        return """
            A* ALGORITHM
            ------------
            openSet = {start}
            gScore[start] = 0
            fScore[start] = heuristic(start, goal)
            
            while openSet not empty:
                current = node in openSet with lowest fScore
                if current == goal:
                    return reconstruct_path(current)
                
                remove current from openSet
                for each neighbor of current:
                    tentative_g = gScore[current] + 1
                    if tentative_g < gScore[neighbor]:
                        came_from[neighbor] = current
                        gScore[neighbor] = tentative_g
                        fScore[neighbor] = gScore[neighbor] + heuristic(neighbor, goal)
                        add neighbor to openSet
            
            return failure""";
    }
}
