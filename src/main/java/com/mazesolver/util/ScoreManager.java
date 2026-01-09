package com.mazesolver.util;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.mazesolver.model.UserScore;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Manages loading and saving user scores
 */
public class ScoreManager {
    
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    
    /**
     * Load all scores from file
     */
    public static List<UserScore> loadScores() {
        java.nio.file.Path filepath = Paths.get(Constants.SCORES_FILE);
        
        if (!Files.exists(filepath)) {
            return new ArrayList<>();
        }
        
        try (Reader reader = Files.newBufferedReader(filepath)) {
            JsonObject json = gson.fromJson(reader, JsonObject.class);
            JsonArray scoresArray = json.getAsJsonArray("scores");
            
            if (scoresArray == null) {
                return new ArrayList<>();
            }
            
            List<UserScore> scores = new ArrayList<>();
            for (JsonElement element : scoresArray) {
                JsonObject scoreObj = element.getAsJsonObject();
                UserScore score = new UserScore(
                    scoreObj.get("username").getAsString(),
                    scoreObj.get("score").getAsInt(),
                    scoreObj.get("pathLength").getAsInt(),
                    scoreObj.get("nodesExplored").getAsInt(),
                    scoreObj.get("algorithm").getAsString(),
                    scoreObj.get("mazeSize").getAsString()
                );
                score.setTimestamp(scoreObj.get("timestamp").getAsLong());
                scores.add(score);
            }
            
            return scores;
        } catch (IOException e) {
            System.err.println("Error loading scores: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Save scores to file
     */
    public static void saveScores(List<UserScore> scores) {
        java.nio.file.Path filepath = Paths.get(Constants.SCORES_FILE);
        
        try {
            Files.createDirectories(filepath.getParent());
            
            JsonObject root = new JsonObject();
            JsonArray scoresArray = new JsonArray();
            
            for (UserScore score : scores) {
                JsonObject scoreObj = new JsonObject();
                scoreObj.addProperty("username", score.getUsername());
                scoreObj.addProperty("score", score.getScore());
                scoreObj.addProperty("pathLength", score.getPathLength());
                scoreObj.addProperty("nodesExplored", score.getNodesExplored());
                scoreObj.addProperty("algorithm", score.getAlgorithm());
                scoreObj.addProperty("mazeSize", score.getMazeSize());
                scoreObj.addProperty("timestamp", score.getTimestamp());
                scoresArray.add(scoreObj);
            }
            
            root.add("scores", scoresArray);
            
            try (Writer writer = Files.newBufferedWriter(filepath)) {
                gson.toJson(root, writer);
            }
        } catch (IOException e) {
            System.err.println("Error saving scores: " + e.getMessage());
        }
    }
    
    /**
     * Add new score
     */
    public static void addScore(UserScore newScore) {
        List<UserScore> scores = loadScores();
        scores.add(newScore);
        Collections.sort(scores); // Sort by score descending
        saveScores(scores);
    }
    
    /**
     * Get top N scores
     */
    public static List<UserScore> getTopScores(int n) {
        List<UserScore> scores = loadScores();
        Collections.sort(scores);
        return scores.subList(0, Math.min(n, scores.size()));
    }
    
    /**
     * Get scores for specific user
     */
    public static List<UserScore> getScoresForUser(String username) {
        return loadScores().stream()
            .filter(score -> score.getUsername().equals(username))
            .sorted()
            .toList();
    }
    
    /**
     * Get high score for user
     */
    public static int getHighScore(String username) {
        return getScoresForUser(username).stream()
            .mapToInt(UserScore::getScore)
            .max()
            .orElse(0);
    }
}
