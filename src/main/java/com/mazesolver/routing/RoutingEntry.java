package com.mazesolver.routing;

import com.mazesolver.model.Position;

/**
 * Represents a single entry in a routing table
 */
public class RoutingEntry {
    private final Position destination;
    private Position nextHop;
    private int distance;
    
    public RoutingEntry(Position destination, Position nextHop, int distance) {
        this.destination = destination;
        this.nextHop = nextHop;
        this.distance = distance;
    }
    
    public Position getDestination() { return destination; }
    public Position getNextHop() { return nextHop; }
    public int getDistance() { return distance; }
    
    public void setNextHop(Position nextHop) { this.nextHop = nextHop; }
    public void setDistance(int distance) { this.distance = distance; }
    
    @Override
    public String toString() {
        return String.format("Dest: %s, NextHop: %s, Dist: %d", 
                           destination, nextHop, distance);
    }
}
