package com.mazesolver.routing;

import com.mazesolver.model.Position;
import java.util.*;

/**
 * Represents an OSPF router node
 */
public class OSPFNode {
    private final Position position;
    private int areaId;
    private final Map<Position, Integer> linkStateCosts;
    private final Map<Position, Position> shortestPathTree;
    
    public OSPFNode(Position position, int areaId) {
        this.position = position;
        this.areaId = areaId;
        this.linkStateCosts = new HashMap<>();
        this.shortestPathTree = new HashMap<>();
    }
    
    public Position getPosition() { return position; }
    public int getAreaId() { return areaId; }
    public void setAreaId(int areaId) { this.areaId = areaId; }
    
    /**
     * Add link to neighbor with cost
     */
    public void addLink(Position neighbor, int cost) {
        linkStateCosts.put(neighbor, cost);
    }
    
    /**
     * Get cost to neighbor
     */
    public int getLinkCost(Position neighbor) {
        return linkStateCosts.getOrDefault(neighbor, Integer.MAX_VALUE);
    }
    
    /**
     * Get all neighbors
     */
    public Set<Position> getNeighbors() {
        return new HashSet<>(linkStateCosts.keySet());
    }
    
    /**
     * Set SPF tree result
     */
    public void setShortestPathTree(Map<Position, Position> tree) {
        this.shortestPathTree.clear();
        this.shortestPathTree.putAll(tree);
    }
    
    /**
     * Get next hop from SPF tree
     */
    public Position getNextHopFromSPF(Position destination) {
        if (shortestPathTree.isEmpty()) {
            return null;
        }
        
        // Trace back from destination to find next hop
        Position current = destination;
        Position previous = null;
        
        while (current != null && !current.equals(position)) {
            previous = current;
            current = shortestPathTree.get(current);
        }
        
        return previous;
    }
    
    /**
     * Check if this is an Area Border Router (ABR)
     */
    public boolean isABR() {
        // Node is ABR if it has neighbors in different areas
        return false; // Simplified for this implementation
    }
    
    @Override
    public String toString() {
        return String.format("OSPFNode[%s, Area=%d, Links=%d]", 
                           position, areaId, linkStateCosts.size());
    }
}
