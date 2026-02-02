package com.mazesolver.util;

import com.mazesolver.algorithm.AlgorithmResult;
import com.mazesolver.model.*;
import com.mazesolver.routing.*;
import java.util.*;

/**
 * Calculates composite scores for routing algorithm comparison
 * Formula: Score = (0.5 × PathQuality + 0.35 × CompEfficiency - 0.15 × ProtocolOverhead) / 0.85 × 100
 */
public class CompositeScoreCalculator {
    
    // Weights for composite score
    private static final double WEIGHT_PATH_QUALITY = 0.5;
    private static final double WEIGHT_COMP_EFFICIENCY = 0.35;
    private static final double WEIGHT_PROTOCOL_OVERHEAD = 0.15;
    private static final double NORMALIZATION_FACTOR = 0.85; // Max possible without overhead
    
    /**
     * Calculate composite scores for all algorithms and player
     * Returns error message if BFS fails, null if successful
     */
    public static String calculateCompositeScores(GameState gameState) {
        Map<String, AlgorithmResult> results = gameState.getAlgorithmResults();
        
        // Get BFS as baseline
        AlgorithmResult bfsResult = results.get(Constants.ALGO_BFS);
        if (bfsResult == null || bfsResult.getPath().getLength() == 0) {
            return "unsolvable maze"; // Error: BFS failed
        }
        
        int optimalPathLength = bfsResult.getPath().getLength();
        
        // Calculate protocol overhead maximums for normalization (per-game max)
        ProtocolOverheadMax overheadMax = calculateOverheadMaximums(results);
        
        // Calculate composite scores for each algorithm
        for (Map.Entry<String, AlgorithmResult> entry : results.entrySet()) {
            String algoName = entry.getKey();
            AlgorithmResult result = entry.getValue();
            
            double pathQuality = calculatePathQuality(optimalPathLength, result.getPath().getLength());
            double compEfficiency = calculateComputationalEfficiency(
                result.getPath().getLength(), 
                result.getNodesExplored()
            );
            double protocolOverhead = calculateProtocolOverhead(algoName, result, overheadMax);
            
            double rawScore = (WEIGHT_PATH_QUALITY * pathQuality) +
                            (WEIGHT_COMP_EFFICIENCY * compEfficiency) -
                            (WEIGHT_PROTOCOL_OVERHEAD * protocolOverhead);
            
            double finalScore = (rawScore / NORMALIZATION_FACTOR) * 100;
            
            result.setCompositeScore(finalScore);
        }
        
        // Calculate player composite score
        calculatePlayerCompositeScore(gameState, optimalPathLength, overheadMax);
        
        return null; // Success
    }
    
    /**
     * Calculate path quality metric (0-100)
     * Higher is better
     */
    private static double calculatePathQuality(int optimalLength, int algorithmLength) {
        if (algorithmLength == 0) return 0.0;
        return ((double) optimalLength / algorithmLength) * 100.0;
    }
    
    /**
     * Calculate computational efficiency metric (0-100)
     * Higher is better
     */
    private static double calculateComputationalEfficiency(int pathLength, int nodesExplored) {
        if (nodesExplored == 0) return 0.0;
        return ((double) pathLength / nodesExplored) * 100.0;
    }
    
    /**
     * Calculate protocol overhead penalty (0-100)
     * Higher is worse (this is a penalty)
     */
    private static double calculateProtocolOverhead(String algorithmName, 
                                                    AlgorithmResult result,
                                                    ProtocolOverheadMax maxValues) {
        // Non-protocol algorithms have zero overhead
        if (!algorithmName.equals(Constants.ALGO_RIP) && !algorithmName.equals(Constants.ALGO_OSPF)) {
            return 0.0;
        }
        
        if (algorithmName.equals(Constants.ALGO_RIP)) {
            return calculateRIPOverhead(result, maxValues);
        } else {
            return calculateOSPFOverhead(result, maxValues);
        }
    }
    
    /**
     * Calculate RIP protocol overhead using mode of two components
     */
    private static double calculateRIPOverhead(AlgorithmResult result, ProtocolOverheadMax maxValues) {
        Object iterationsObj = result.getData("iterations");
        @SuppressWarnings("unchecked")
        Map<Position, RoutingTable> tablesObj = (Map<Position, RoutingTable>) result.getData("routingTables");
        
        if (iterationsObj == null || tablesObj == null) {
            return 0.0;
        }
        
        int iterations = (Integer) iterationsObj;
        
        // Collect routing table sizes per node
        List<Integer> tableSizes = new ArrayList<>();
        for (RoutingTable table : tablesObj.values()) {
            tableSizes.add(table.size());
        }
        
        // Normalize iterations (0-100)
        double normalizedIterations = maxValues.ripIterationsMax > 0 ?
            ((double) iterations / maxValues.ripIterationsMax) * 100.0 : 0.0;
        
        // Get mode of table sizes and normalize
        double modeTableSize = calculateMode(tableSizes);
        double normalizedTableSize = maxValues.ripTableSizeMax > 0 ?
            (modeTableSize / maxValues.ripTableSizeMax) * 100.0 : 0.0;
        
        // Return median of the two normalized components
        return calculateMedian(Arrays.asList(normalizedIterations, normalizedTableSize));
    }
    
    /**
     * Calculate OSPF protocol overhead using mode of two components
     */
    private static double calculateOSPFOverhead(AlgorithmResult result, ProtocolOverheadMax maxValues) {
        @SuppressWarnings("unchecked")
        Map<Position, Map<Position, Position>> spfTreesObj = 
            (Map<Position, Map<Position, Position>>) result.getData("spfTrees");
        
        if (spfTreesObj == null) {
            return 0.0;
        }
        
        // SPF count = number of nodes that ran Dijkstra
        int spfCount = spfTreesObj.size();
        
        // Collect SPF computation costs per node
        List<Integer> spfCosts = new ArrayList<>();
        for (Map<Position, Position> tree : spfTreesObj.values()) {
            spfCosts.add(tree.size()); // Size of SPF tree = nodes processed
        }
        
        // Normalize SPF count (0-100)
        double normalizedSPFCount = maxValues.ospfSPFCountMax > 0 ?
            ((double) spfCount / maxValues.ospfSPFCountMax) * 100.0 : 0.0;
        
        // Get mode of SPF costs and normalize
        double modeSPFCost = calculateMode(spfCosts);
        double normalizedSPFCost = maxValues.ospfSPFCostMax > 0 ?
            (modeSPFCost / maxValues.ospfSPFCostMax) * 100.0 : 0.0;
        
        // Return median of the two normalized components
        return calculateMedian(Arrays.asList(normalizedSPFCount, normalizedSPFCost));
    }
    
    /**
     * Calculate player composite score
     */
    private static void calculatePlayerCompositeScore(GameState gameState, 
                                                      int optimalPathLength,
                                                      ProtocolOverheadMax maxValues) {
        Player player = gameState.getPlayer();
        
        double pathQuality = calculatePathQuality(optimalPathLength, player.getMoveCount());
        double compEfficiency = calculateComputationalEfficiency(
            player.getMoveCount(),
            player.getUniqueCellsVisited()
        );
        double protocolOverhead = 0.0; // Player has no protocol overhead
        
        double rawScore = (WEIGHT_PATH_QUALITY * pathQuality) +
                        (WEIGHT_COMP_EFFICIENCY * compEfficiency) -
                        (WEIGHT_PROTOCOL_OVERHEAD * protocolOverhead);
        
        double finalScore = (rawScore / NORMALIZATION_FACTOR) * 100;
        
        // Store in game state for retrieval
        gameState.addAlgorithmResult("Player", new AlgorithmResult(
            player.getTraveledPath(),
            player.getUniqueCellsVisited(),
            0
        ) {{
            setCompositeScore(finalScore);
        }});
    }
    
    /**
     * Calculate maximum overhead values across all algorithms (per-game)
     */
    private static ProtocolOverheadMax calculateOverheadMaximums(Map<String, AlgorithmResult> results) {
        ProtocolOverheadMax max = new ProtocolOverheadMax();
        
        for (Map.Entry<String, AlgorithmResult> entry : results.entrySet()) {
            String algoName = entry.getKey();
            AlgorithmResult result = entry.getValue();
            
            if (algoName.equals(Constants.ALGO_RIP)) {
                Object iterationsObj = result.getData("iterations");
                @SuppressWarnings("unchecked")
                Map<Position, RoutingTable> tablesObj = 
                    (Map<Position, RoutingTable>) result.getData("routingTables");
                
                if (iterationsObj != null) {
                    max.ripIterationsMax = Math.max(max.ripIterationsMax, (Integer) iterationsObj);
                }
                
                if (tablesObj != null) {
                    for (RoutingTable table : tablesObj.values()) {
                        max.ripTableSizeMax = Math.max(max.ripTableSizeMax, table.size());
                    }
                }
            }
            
            if (algoName.equals(Constants.ALGO_OSPF)) {
                @SuppressWarnings("unchecked")
                Map<Position, Map<Position, Position>> spfTreesObj = 
                    (Map<Position, Map<Position, Position>>) result.getData("spfTrees");
                
                if (spfTreesObj != null) {
                    max.ospfSPFCountMax = Math.max(max.ospfSPFCountMax, spfTreesObj.size());
                    
                    for (Map<Position, Position> tree : spfTreesObj.values()) {
                        max.ospfSPFCostMax = Math.max(max.ospfSPFCostMax, tree.size());
                    }
                }
            }
        }
        
        return max;
    }
    
    /**
     * Calculate mode of a list of integers
     * Falls back to median if no clear mode exists
     */
    private static double calculateMode(List<Integer> values) {
        if (values.isEmpty()) return 0.0;
        
        Map<Integer, Integer> frequencyMap = new HashMap<>();
        for (Integer value : values) {
            frequencyMap.put(value, frequencyMap.getOrDefault(value, 0) + 1);
        }
        
        int maxFrequency = Collections.max(frequencyMap.values());
        
        // Check if there's a clear mode (appears more than once and more than others)
        List<Integer> modes = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entry : frequencyMap.entrySet()) {
            if (entry.getValue() == maxFrequency) {
                modes.add(entry.getKey());
            }
        }
        
        // If clear mode exists, return it
        if (maxFrequency > 1 && modes.size() == 1) {
            return modes.get(0);
        }
        
        // Otherwise fall back to median
        return calculateMedian(values.stream().map(Integer::doubleValue).toList());
    }
    
    /**
     * Calculate median of a list of values
     */
    private static double calculateMedian(List<Double> values) {
        if (values.isEmpty()) return 0.0;
        
        List<Double> sorted = new ArrayList<>(values);
        Collections.sort(sorted);
        
        int size = sorted.size();
        if (size % 2 == 0) {
            return (sorted.get(size / 2 - 1) + sorted.get(size / 2)) / 2.0;
        } else {
            return sorted.get(size / 2);
        }
    }
    
    /**
     * Helper class to store maximum overhead values
     */
    private static class ProtocolOverheadMax {
        int ripIterationsMax = 0;
        int ripTableSizeMax = 0;
        int ospfSPFCountMax = 0;
        int ospfSPFCostMax = 0;
    }
}
