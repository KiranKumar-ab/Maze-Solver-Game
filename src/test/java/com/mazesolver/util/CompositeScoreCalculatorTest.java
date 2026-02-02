package com.mazesolver.util;

import com.mazesolver.algorithm.*;
import com.mazesolver.model.*;
import com.mazesolver.routing.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

class CompositeScoreCalculatorTest {
    
    private Maze maze;
    private GameState gameState;
    
    @BeforeEach
    void setUp() {
        maze = new Maze(10, 10);
        maze.setStartPosition(new Position(0, 0));
        maze.addDestination(new Position(5, 5));
        gameState = new GameState(maze);
    }
    
    @Test
    void testCompositeScoreCalculation_AllAlgorithms() {
        // Create mock results for all algorithms
        createMockAlgorithmResults();
        
        // Calculate composite scores
        String error = CompositeScoreCalculator.calculateCompositeScores(gameState);
        
        // Should succeed
        assertNull(error);
        
        // All algorithms should have composite scores
        Map<String, AlgorithmResult> results = gameState.getAlgorithmResults();
        for (String algoName : AlgorithmFactory.getAllAlgorithmNames()) {
            AlgorithmResult result = results.get(algoName);
            assertNotNull(result, "Result for " + algoName + " should exist");
            assertTrue(result.getCompositeScore() > 0, 
                      algoName + " should have positive composite score");
            assertTrue(result.getCompositeScore() <= 100, 
                      algoName + " composite score should not exceed 100");
        }
    }
    
    @Test
    void testCompositeScore_BFSBaseline() {
        createMockAlgorithmResults();
        CompositeScoreCalculator.calculateCompositeScores(gameState);
        
        // BFS should have optimal path quality (100%)
        AlgorithmResult bfsResult = gameState.getAlgorithmResults().get(Constants.ALGO_BFS);
        AlgorithmResult astarResult = gameState.getAlgorithmResults().get(Constants.ALGO_ASTAR);
        
        // Both BFS and A* should have perfect path quality
        // A* should have better or equal composite score due to better search efficiency
        assertTrue(astarResult.getCompositeScore() >= bfsResult.getCompositeScore() - 5, 
                  "A* should be competitive with or better than BFS");
    }
    
    @Test
    void testCompositeScore_ProtocolOverheadPenalty() {
        createMockAlgorithmResults();
        CompositeScoreCalculator.calculateCompositeScores(gameState);
        
        AlgorithmResult ripResult = gameState.getAlgorithmResults().get(Constants.ALGO_RIP);
        AlgorithmResult ospfResult = gameState.getAlgorithmResults().get(Constants.ALGO_OSPF);
        AlgorithmResult astarResult = gameState.getAlgorithmResults().get(Constants.ALGO_ASTAR);
        
        // RIP and OSPF should have lower scores than A* due to protocol overhead
        assertTrue(astarResult.getCompositeScore() > ripResult.getCompositeScore(),
                  "A* should score higher than RIP due to no overhead");
        assertTrue(astarResult.getCompositeScore() > ospfResult.getCompositeScore(),
                  "A* should score higher than OSPF due to no overhead");
    }
    
    @Test
    void testCompositeScore_BFSFailure() {
        // Create results without BFS
        Path shortPath = new Path(new ArrayList<>(Arrays.asList(
            new Position(0, 0),
            new Position(5, 5)
        )), Constants.ALGO_ASTAR);
        
        AlgorithmResult astarResult = new AlgorithmResult(shortPath, 10, 5);
        gameState.addAlgorithmResult(Constants.ALGO_ASTAR, astarResult);
        
        // Should fail with error
        String error = CompositeScoreCalculator.calculateCompositeScores(gameState);
        
        assertNotNull(error);
        assertEquals("unsolvable maze", error);
    }
    
    @Test
    void testPlayerCompositeScore() {
        createMockAlgorithmResults();
        
        // Simulate player movement
        Player player = gameState.getPlayer();
        player.moveTo(new Position(1, 0));
        player.moveTo(new Position(2, 0));
        player.moveTo(new Position(3, 0));
        player.moveTo(new Position(4, 0));
        player.moveTo(new Position(5, 0));
        player.moveTo(new Position(5, 1));
        player.moveTo(new Position(5, 2));
        player.moveTo(new Position(5, 3));
        player.moveTo(new Position(5, 4));
        player.moveTo(new Position(5, 5));
        
        CompositeScoreCalculator.calculateCompositeScores(gameState);
        
        // Player should have a composite score
        AlgorithmResult playerResult = gameState.getAlgorithmResults().get("Player");
        assertNotNull(playerResult);
        assertTrue(playerResult.getCompositeScore() > 0);
        assertTrue(playerResult.getCompositeScore() <= 100);
    }
    
    @Test
    void testPlayerBacktrackingPenalty() {
        createMockAlgorithmResults();
        
        Player player = gameState.getPlayer();
        
        // Move forward then backtrack
        player.moveTo(new Position(1, 0));
        player.moveTo(new Position(2, 0));
        player.moveTo(new Position(1, 0)); // Backtrack
        player.moveTo(new Position(2, 0)); // Forward again
        player.moveTo(new Position(3, 0));
        
        CompositeScoreCalculator.calculateCompositeScores(gameState);
        
        AlgorithmResult playerResult = gameState.getAlgorithmResults().get("Player");
        
        // Player's nodes explored (unique cells) should be less than move count
        assertTrue(player.getUniqueCellsVisited() < player.getMoveCount(),
                  "Backtracking should result in fewer unique cells than moves");
    }
    
    @Test
    void testNormalizationTo100() {
        createMockAlgorithmResults();
        CompositeScoreCalculator.calculateCompositeScores(gameState);
        
        // Best possible score should be normalized to ~100
        AlgorithmResult bestResult = gameState.getAlgorithmResults().values().stream()
            .max(Comparator.comparingDouble(AlgorithmResult::getCompositeScore))
            .orElse(null);
        
        assertNotNull(bestResult);
        assertTrue(bestResult.getCompositeScore() <= 100,
                  "Maximum composite score should not exceed 100");
        assertTrue(bestResult.getCompositeScore() >= 85,
                  "Best algorithm should score near 100 after normalization");
    }
    
    // Helper method to create mock algorithm results
    private void createMockAlgorithmResults() {
        // BFS - optimal path (baseline)
        Path bfsPath = new Path(new ArrayList<>(Arrays.asList(
            new Position(0, 0),
            new Position(1, 0),
            new Position(2, 0),
            new Position(3, 0),
            new Position(4, 0),
            new Position(5, 0),
            new Position(5, 1),
            new Position(5, 2),
            new Position(5, 3),
            new Position(5, 4),
            new Position(5, 5)
        )), Constants.ALGO_BFS);
        AlgorithmResult bfsResult = new AlgorithmResult(bfsPath, 50, 10);
        gameState.addAlgorithmResult(Constants.ALGO_BFS, bfsResult);
        
        // A* - optimal path, fewer nodes explored
        Path astarPath = new Path(bfsPath.getPositions(), Constants.ALGO_ASTAR);
        AlgorithmResult astarResult = new AlgorithmResult(astarPath, 25, 8);
        gameState.addAlgorithmResult(Constants.ALGO_ASTAR, astarResult);
        
        // DFS - longer path, many nodes explored
        List<Position> dfsPositions = new ArrayList<>(bfsPath.getPositions());
        dfsPositions.addAll(Arrays.asList(
            new Position(5, 6),
            new Position(5, 7),
            new Position(5, 6),
            new Position(5, 5)
        ));
        Path dfsPath = new Path(dfsPositions, Constants.ALGO_DFS);
        AlgorithmResult dfsResult = new AlgorithmResult(dfsPath, 80, 15);
        gameState.addAlgorithmResult(Constants.ALGO_DFS, dfsResult);
        
        // RIP - with protocol overhead
        Path ripPath = new Path(bfsPath.getPositions(), Constants.ALGO_RIP);
        AlgorithmResult ripResult = new AlgorithmResult(ripPath, 45, 12);
        ripResult.addData("iterations", 5);
        
        Map<Position, RoutingTable> routingTables = new HashMap<>();
        for (int i = 0; i < 10; i++) {
            RoutingTable table = new RoutingTable(new Position(i, 0));
            for (int j = 0; j < 8; j++) {
                table.addRoute(new Position(j, 0), new Position(j+1, 0), j);
            }
            routingTables.put(new Position(i, 0), table);
        }
        ripResult.addData("routingTables", routingTables);
        gameState.addAlgorithmResult(Constants.ALGO_RIP, ripResult);
        
        // OSPF - with protocol overhead
        Path ospfPath = new Path(bfsPath.getPositions(), Constants.ALGO_OSPF);
        AlgorithmResult ospfResult = new AlgorithmResult(ospfPath, 60, 20);
        
        Map<Position, Map<Position, Position>> spfTrees = new HashMap<>();
        for (int i = 0; i < 15; i++) {
            Map<Position, Position> tree = new HashMap<>();
            for (int j = 0; j < 10; j++) {
                tree.put(new Position(j, 0), new Position(j-1, 0));
            }
            spfTrees.put(new Position(i, 0), tree);
        }
        ospfResult.addData("spfTrees", spfTrees);
        gameState.addAlgorithmResult(Constants.ALGO_OSPF, ospfResult);
    }
}
