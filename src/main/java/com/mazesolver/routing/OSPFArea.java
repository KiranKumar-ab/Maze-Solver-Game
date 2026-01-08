package com.mazesolver.routing;

import com.mazesolver.model.Position;
import java.util.*;

/**
 * Represents an OSPF area
 */
public class OSPFArea {
    private final int areaId;
    private final Set<OSPFNode> nodes;
    private final Set<OSPFNode> areaBorderRouters;
    
    public OSPFArea(int areaId) {
        this.areaId = areaId;
        this.nodes = new HashSet<>();
        this.areaBorderRouters = new HashSet<>();
    }
    
    public int getAreaId() {
        return areaId;
    }
    
    public boolean isBackbone() {
        return areaId == 0;
    }
    
    /**
     * Add node to this area
     */
    public void addNode(OSPFNode node) {
        nodes.add(node);
    }
    
    /**
     * Add ABR to this area
     */
    public void addABR(OSPFNode abr) {
        areaBorderRouters.add(abr);
    }
    
    /**
     * Get all nodes in area
     */
    public Set<OSPFNode> getNodes() {
        return new HashSet<>(nodes);
    }
    
    /**
     * Get all ABRs in area
     */
    public Set<OSPFNode> getABRs() {
        return new HashSet<>(areaBorderRouters);
    }
    
    /**
     * Check if position is in this area
     */
    public boolean containsPosition(Position pos) {
        return nodes.stream()
            .anyMatch(node -> node.getPosition().equals(pos));
    }
    
    /**
     * Get node at position
     */
    public OSPFNode getNode(Position pos) {
        return nodes.stream()
            .filter(node -> node.getPosition().equals(pos))
            .findFirst()
            .orElse(null);
    }
    
    /**
     * Get number of nodes in area
     */
    public int size() {
        return nodes.size();
    }
    
    @Override
    public String toString() {
        return String.format("Area %d: %d nodes, %d ABRs", 
                           areaId, nodes.size(), areaBorderRouters.size());
    }
}
