package com.mazesolver.routing;

import com.mazesolver.model.Position;
import java.util.*;

/**
 * Routing table for distance-vector protocol (RIP)
 */
public class RoutingTable {
    private final Position nodePosition;
    private final Map<Position, RoutingEntry> routes;
    
    public RoutingTable(Position nodePosition) {
        this.nodePosition = nodePosition;
        this.routes = new HashMap<>();
    }
    
    public Position getNodePosition() {
        return nodePosition;
    }
    
    /**
     * Add or update a route
     */
    public void addRoute(Position destination, Position nextHop, int distance) {
        routes.put(destination, new RoutingEntry(destination, nextHop, distance));
    }
    
    /**
     * Update route if new distance is better
     * @return true if route was updated
     */
    public boolean updateRoute(Position destination, Position nextHop, int newDistance) {
        RoutingEntry existing = routes.get(destination);
        
        if (existing == null || newDistance < existing.getDistance()) {
            addRoute(destination, nextHop, newDistance);
            return true;
        }
        
        return false;
    }
    
    /**
     * Get next hop for a destination
     */
    public Position getNextHop(Position destination) {
        RoutingEntry entry = routes.get(destination);
        return entry != null ? entry.getNextHop() : null;
    }
    
    /**
     * Get distance to destination
     */
    public int getDistance(Position destination) {
        RoutingEntry entry = routes.get(destination);
        return entry != null ? entry.getDistance() : Integer.MAX_VALUE;
    }
    
    /**
     * Check if route exists to destination
     */
    public boolean hasRoute(Position destination) {
        return routes.containsKey(destination);
    }
    
    /**
     * Get all routing entries
     */
    public Collection<RoutingEntry> getAllRoutes() {
        return routes.values();
    }
    
    /**
     * Get formatted routing table for display
     */
    public String getFormattedTable() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Routing Table for %s\n", nodePosition));
        sb.append("-".repeat(50)).append("\n");
        sb.append(String.format("%-15s %-15s %-10s\n", "Destination", "Next Hop", "Distance"));
        sb.append("-".repeat(50)).append("\n");
        
        routes.values().stream()
            .sorted(Comparator.comparingInt(RoutingEntry::getDistance))
            .forEach(entry -> sb.append(String.format("%-15s %-15s %-10d\n",
                entry.getDestination(),
                entry.getNextHop(),
                entry.getDistance())));
        
        return sb.toString();
    }
    
    /**
     * Get size of routing table
     */
    public int size() {
        return routes.size();
    }
    
    /**
     * Clear all routes
     */
    public void clear() {
        routes.clear();
    }
}
