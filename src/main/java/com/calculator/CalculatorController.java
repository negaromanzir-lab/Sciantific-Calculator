package com.calculator;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import com.calculator.model.CalculationHistory;
import com.calculator.model.CurrencyConverter;
import com.calculator.service.CalculatorEngine;

public class CalculatorController {
    
    private TextField displayField;
    private TextArea historyArea;
    private CalculatorEngine engine;
    private CalculationHistory history;
    private CurrencyConverter currencyConverter;
    private VBox mainView;
    private TabPane tabPane;
    private boolean isDarkMode = false;
    
    public CalculatorController() {
        engine = new CalculatorEngine();
        history = new CalculationHistory();
        currencyConverter = new CurrencyConverter();
        initializeView();
    }
    
    private void initializeView() {
        mainView = new VBox(10);
        mainView.setPadding(new Insets(15));
        
        // Create header with theme toggle
        HBox header = createHeader();
        
        // Create tab pane
        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        
        // Calculator tab
        Tab calculatorTab = new Tab("Calculator");
        calculatorTab.setContent(createCalculatorView());
        
        // Currency converter tab
        Tab currencyTab = new Tab("Currency Converter");
        currencyTab.setContent(createCurrencyView());
        
        tabPane.getTabs().addAll(calculatorTab, currencyTab);
        
        mainView.getChildren().addAll(header, tabPane);
        VBox.setVgrow(tabPane, Priority.ALWAYS);
    }
    
    private HBox createHeader() {
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_RIGHT);
        
        Label titleLabel = new Label("Scientific Calculator & ETB Converter");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        titleLabel.getStyleClass().add("title-label");
        
        Button themeToggle = new Button("🌙");
        themeToggle.getStyleClass().add("theme-button");
        themeToggle.setOnAction(e -> toggleTheme());
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        header.getChildren().addAll(titleLabel, spacer, themeToggle);
        return header;
    }
    
    private VBox createCalculatorView() {
        VBox calculatorView = new VBox(10);
        calculatorView.setPadding(new Insets(10));
        
        // Display
        displayField = new TextField("0");
        displayField.setEditable(false);
        displayField.setAlignment(Pos.CENTER_RIGHT);
        displayField.setFont(Font.font("Consolas", 24));
        displayField.getStyleClass().add("display-field");
        displayField.setPrefHeight(60);
        
        // Main content area
        HBox mainContent = new HBox(10);
        
        // Calculator buttons
        VBox buttonArea = createButtonPanel();
        
        // History panel
        VBox historyPanel = createHistoryPanel();
        
        mainContent.getChildren().addAll(buttonArea, historyPanel);
        HBox.setHgrow(buttonArea, Priority.ALWAYS);
        
        calculatorView.getChildren().addAll(displayField, mainContent);
        VBox.setVgrow(mainContent, Priority.ALWAYS);
        
        return calculatorView;
    }
    
    private VBox createButtonPanel() {
        VBox buttonPanel = new VBox(5);
        buttonPanel.setPrefWidth(500);
        
        // Mode toggle
        HBox modeRow = new HBox(5);
        ToggleButton degRadToggle = new ToggleButton("DEG");
        degRadToggle.getStyleClass().add("mode-button");
        degRadToggle.setOnAction(e -> {
            if (degRadToggle.isSelected()) {
                degRadToggle.setText("RAD");
                engine.setAngleMode(CalculatorEngine.AngleMode.RADIANS);
            } else {
                degRadToggle.setText("DEG");
                engine.setAngleMode(CalculatorEngine.AngleMode.DEGREES);
            }
        });
        modeRow.getChildren().add(degRadToggle);
        
        // Scientific functions row 1
        GridPane scientificGrid1 = new GridPane();
        scientificGrid1.setHgap(5);
        scientificGrid1.setVgap(5);
        
        String[][] scientificButtons1 = {
            {"sin", "cos", "tan", "ln", "log"},
            {"sin⁻¹", "cos⁻¹", "tan⁻¹", "eˣ", "10ˣ"},
            {"π", "e", "x²", "x³", "xʸ"},
            {"√", "∛", "ⁿ√", "x!", "|x|"}
        };
        
        for (int row = 0; row < scientificButtons1.length; row++) {
            for (int col = 0; col < scientificButtons1[row].length; col++) {
                Button btn = new Button(scientificButtons1[row][col]);
                btn.getStyleClass().add("scientific-button");
                btn.setPrefSize(80, 40);
                btn.setOnAction(e -> handleScientificFunction(btn.getText()));
                scientificGrid1.add(btn, col, row);
            }
        }
        
        // Basic calculator grid
        GridPane basicGrid = new GridPane();
        basicGrid.setHgap(5);
        basicGrid.setVgap(5);
        
        String[][] basicButtons = {
            {"MC", "MR", "M+", "M-", "C"},
            {"(", ")", "±", "%", "÷"},
            {"7", "8", "9", "×", "CE"},
            {"4", "5", "6", "-", "⌫"},
            {"1", "2", "3", "+", "="},
            {"0", ".", "", "", ""}
        };
        
        for (int row = 0; row < basicButtons.length; row++) {
            for (int col = 0; col < basicButtons[row].length; col++) {
                if (!basicButtons[row][col].isEmpty()) {
                    Button btn = new Button(basicButtons[row][col]);
                    btn.setPrefSize(80, 50);
                    
                    if (basicButtons[row][col].equals("=")) {
                        btn.getStyleClass().add("equals-button");
                        basicGrid.add(btn, col, row, 1, 2); // Span 2 rows
                    } else if (basicButtons[row][col].equals("0")) {
                        btn.getStyleClass().add("number-button");
                        basicGrid.add(btn, col, row, 2, 1); // Span 2 columns
                    } else if ("0123456789.".contains(basicButtons[row][col])) {
                        btn.getStyleClass().add("number-button");
                        basicGrid.add(btn, col, row);
                    } else {
                        btn.getStyleClass().add("operator-button");
                        basicGrid.add(btn, col, row);
                    }
                    
                    btn.setOnAction(e -> handleButtonClick(btn.getText()));
                }
            }
        }
        
        buttonPanel.getChildren().addAll(modeRow, scientificGrid1, basicGrid);
        return buttonPanel;
    }
    
    private VBox createHistoryPanel() {
        VBox historyPanel = new VBox(5);
        historyPanel.setPrefWidth(300);
        
        Label historyLabel = new Label("History");
        historyLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        historyArea = new TextArea();
        historyArea.setEditable(false);
        historyArea.getStyleClass().add("history-area");
        historyArea.setPrefRowCount(20);
        
        Button clearHistoryBtn = new Button("Clear History");
        clearHistoryBtn.getStyleClass().add("clear-button");
        clearHistoryBtn.setOnAction(e -> clearHistory());
        
        historyPanel.getChildren().addAll(historyLabel, historyArea, clearHistoryBtn);
        VBox.setVgrow(historyArea, Priority.ALWAYS);
        
        return historyPanel;
    }
    
    private VBox createCurrencyView() {
        return currencyConverter.createCurrencyConverterView();
    }
    
    private void handleButtonClick(String buttonText) {
        switch (buttonText) {
            case "=":
                calculateResult();
                break;
            case "C":
                clear();
                break;
            case "CE":
                clearEntry();
                break;
            case "⌫":
                backspace();
                break;
            case "±":
                toggleSign();
                break;
            default:
                appendToDisplay(buttonText);
                break;
        }
    }
    
    private void handleScientificFunction(String function) {
        String currentText = displayField.getText();
        if (currentText.equals("0")) {
            displayField.setText(function + "(");
        } else {
            displayField.setText(currentText + function + "(");
        }
    }
    
    private void calculateResult() {
        try {
            String expression = displayField.getText();
            double result = engine.evaluate(expression);
            
            // Add to history
            history.addCalculation(expression, result);
            updateHistoryDisplay();
            
            displayField.setText(String.valueOf(result));
        } catch (Exception e) {
            displayField.setText("Error");
        }
    }
    
    private void clear() {
        displayField.setText("0");
    }
    
    private void clearEntry() {
        displayField.setText("0");
    }
    
    private void backspace() {
        String current = displayField.getText();
        if (current.length() > 1) {
            displayField.setText(current.substring(0, current.length() - 1));
        } else {
            displayField.setText("0");
        }
    }
    
    private void toggleSign() {
        String current = displayField.getText();
        if (!current.equals("0")) {
            if (current.startsWith("-")) {
                displayField.setText(current.substring(1));
            } else {
                displayField.setText("-" + current);
            }
        }
    }
    
    private void appendToDisplay(String text) {
        String current = displayField.getText();
        if (current.equals("0") && !"0123456789.".contains(text)) {
            displayField.setText(text);
        } else if (current.equals("0") && "0123456789".contains(text)) {
            displayField.setText(text);
        } else {
            displayField.setText(current + text);
        }
    }
    
    private void updateHistoryDisplay() {
        historyArea.setText(history.getFormattedHistory());
        historyArea.setScrollTop(Double.MAX_VALUE);
    }
    
    private void clearHistory() {
        history.clearHistory();
        historyArea.clear();
    }
    
    private void toggleTheme() {
        isDarkMode = !isDarkMode;
        if (isDarkMode) {
            mainView.getStyleClass().add("dark-theme");
        } else {
            mainView.getStyleClass().remove("dark-theme");
        }
    }
    
    public VBox getView() {
        return mainView;
    }
}