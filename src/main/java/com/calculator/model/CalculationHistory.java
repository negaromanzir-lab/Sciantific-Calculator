package com.calculator.model;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class CalculationHistory {
    
    private List<HistoryEntry> history;
    private static final String HISTORY_FILE = "calculator_history.json";
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private Gson gson;
    
    public CalculationHistory() {
        history = new ArrayList<>();
        gson = new Gson();
        loadHistory();
    }
    
    public void addCalculation(String expression, double result) {
        HistoryEntry entry = new HistoryEntry(expression, result, LocalDateTime.now());
        history.add(entry);
        saveHistory();
    }
    
    public String getFormattedHistory() {
        StringBuilder sb = new StringBuilder();
        for (int i = history.size() - 1; i >= 0; i--) {
            HistoryEntry entry = history.get(i);
            sb.append(entry.getTimestamp().format(formatter)).append("\n");
            sb.append(entry.getExpression()).append(" = ").append(entry.getResult()).append("\n\n");
        }
        return sb.toString();
    }
    
    public void clearHistory() {
        history.clear();
        saveHistory();
    }
    
    public List<HistoryEntry> getHistory() {
        return new ArrayList<>(history);
    }
    
    private void saveHistory() {
        try (FileWriter writer = new FileWriter(HISTORY_FILE)) {
            gson.toJson(history, writer);
        } catch (IOException e) {
            System.err.println("Error saving history: " + e.getMessage());
        }
    }
    
    private void loadHistory() {
        File file = new File(HISTORY_FILE);
        if (file.exists()) {
            try (FileReader reader = new FileReader(file)) {
                Type listType = new TypeToken<List<HistoryEntry>>(){}.getType();
                List<HistoryEntry> loadedHistory = gson.fromJson(reader, listType);
                if (loadedHistory != null) {
                    history = loadedHistory;
                }
            } catch (IOException e) {
                System.err.println("Error loading history: " + e.getMessage());
            }
        }
    }
    
    public static class HistoryEntry {
        private String expression;
        private double result;
        private LocalDateTime timestamp;
        
        public HistoryEntry(String expression, double result, LocalDateTime timestamp) {
            this.expression = expression;
            this.result = result;
            this.timestamp = timestamp;
        }
        
        public String getExpression() { return expression; }
        public double getResult() { return result; }
        public LocalDateTime getTimestamp() { return timestamp; }
    }
}