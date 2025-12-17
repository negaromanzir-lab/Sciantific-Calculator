package com.calculator.model;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class CurrencyConverter {
    
    private Map<String, Double> exchangeRates;
    private LocalDateTime lastUpdated;
    private TextField amountField;
    private ComboBox<String> fromCurrency;
    private ComboBox<String> toCurrency;
    private Label resultLabel;
    private Label lastUpdatedLabel;
    private Button convertButton;
    private Button refreshRatesButton;
    
    // Supported currencies
    private final String[] currencies = {"ETB", "USD", "EUR", "GBP", "SAR", "AED", "CNY"};
    
    // Default exchange rates (fallback when API is not available)
    private final Map<String, Double> defaultRates = Map.of(
        "USD", 55.50,  // 1 USD = 55.50 ETB
        "EUR", 60.25,  // 1 EUR = 60.25 ETB
        "GBP", 70.80,  // 1 GBP = 70.80 ETB
        "SAR", 14.80,  // 1 SAR = 14.80 ETB
        "AED", 15.10,  // 1 AED = 15.10 ETB
        "CNY", 7.65    // 1 CNY = 7.65 ETB
    );
    
    public CurrencyConverter() {
        exchangeRates = new HashMap<>(defaultRates);
        lastUpdated = LocalDateTime.now();
    }
    
    public VBox createCurrencyConverterView() {
        VBox currencyView = new VBox(15);
        currencyView.setPadding(new Insets(20));
        currencyView.setAlignment(Pos.TOP_CENTER);
        
        // Title
        Label titleLabel = new Label("Ethiopian Birr (ETB) Currency Converter");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        titleLabel.getStyleClass().add("currency-title");
        
        // Input section
        VBox inputSection = createInputSection();
        
        // Result section
        VBox resultSection = createResultSection();
        
        // Control buttons
        HBox buttonSection = createButtonSection();
        
        // Last updated info
        lastUpdatedLabel = new Label("Last updated: " + lastUpdated.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        lastUpdatedLabel.getStyleClass().add("last-updated-label");
        
        currencyView.getChildren().addAll(
            titleLabel,
            inputSection,
            buttonSection,
            resultSection,
            lastUpdatedLabel
        );
        
        return currencyView;
    }
    
    private VBox createInputSection() {
        VBox inputSection = new VBox(10);
        inputSection.setAlignment(Pos.CENTER);
        
        // Amount input
        Label amountLabel = new Label("Amount:");
        amountLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        amountField = new TextField("1.00");
        amountField.setAlignment(Pos.CENTER_RIGHT);
        amountField.setFont(Font.font("Consolas", 16));
        amountField.setPrefWidth(200);
        amountField.getStyleClass().add("amount-field");
        
        // Currency selection
        HBox currencySelection = new HBox(10);
        currencySelection.setAlignment(Pos.CENTER);
        
        Label fromLabel = new Label("From:");
        fromCurrency = new ComboBox<>();
        fromCurrency.getItems().addAll(currencies);
        fromCurrency.setValue("ETB");
        fromCurrency.getStyleClass().add("currency-combo");
        
        Button swapButton = new Button("⇄");
        swapButton.getStyleClass().add("swap-button");
        swapButton.setOnAction(e -> swapCurrencies());
        
        Label toLabel = new Label("To:");
        toCurrency = new ComboBox<>();
        toCurrency.getItems().addAll(currencies);
        toCurrency.setValue("USD");
        toCurrency.getStyleClass().add("currency-combo");
        
        currencySelection.getChildren().addAll(fromLabel, fromCurrency, swapButton, toLabel, toCurrency);
        
        inputSection.getChildren().addAll(amountLabel, amountField, currencySelection);
        return inputSection;
    }
    
    private VBox createResultSection() {
        VBox resultSection = new VBox(10);
        resultSection.setAlignment(Pos.CENTER);
        
        Label resultTitleLabel = new Label("Result:");
        resultTitleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        resultLabel = new Label("0.00");
        resultLabel.setFont(Font.font("Consolas", 24));
        resultLabel.getStyleClass().add("result-label");
        
        resultSection.getChildren().addAll(resultTitleLabel, resultLabel);
        return resultSection;
    }
    
    private HBox createButtonSection() {
        HBox buttonSection = new HBox(10);
        buttonSection.setAlignment(Pos.CENTER);
        
        convertButton = new Button("Convert");
        convertButton.getStyleClass().add("convert-button");
        convertButton.setOnAction(e -> convertCurrency());
        
        refreshRatesButton = new Button("Refresh Rates");
        refreshRatesButton.getStyleClass().add("refresh-button");
        refreshRatesButton.setOnAction(e -> refreshExchangeRates());
        
        buttonSection.getChildren().addAll(convertButton, refreshRatesButton);
        return buttonSection;
    }
    
    private void swapCurrencies() {
        String temp = fromCurrency.getValue();
        fromCurrency.setValue(toCurrency.getValue());
        toCurrency.setValue(temp);
        convertCurrency(); // Auto-convert after swap
    }
    
    private void convertCurrency() {
        try {
            double amount = Double.parseDouble(amountField.getText());
            String from = fromCurrency.getValue();
            String to = toCurrency.getValue();
            
            double result = convert(amount, from, to);
            resultLabel.setText(String.format("%.4f %s", result, to));
            
        } catch (NumberFormatException e) {
            resultLabel.setText("Invalid amount");
        } catch (Exception e) {
            resultLabel.setText("Conversion error");
        }
    }
    
    private double convert(double amount, String fromCurrency, String toCurrency) {
        if (fromCurrency.equals(toCurrency)) {
            return amount;
        }
        
        // Convert to ETB first if not already
        double amountInETB;
        if (fromCurrency.equals("ETB")) {
            amountInETB = amount;
        } else {
            double rate = exchangeRates.getOrDefault(fromCurrency, 1.0);
            amountInETB = amount * rate;
        }
        
        // Convert from ETB to target currency
        if (toCurrency.equals("ETB")) {
            return amountInETB;
        } else {
            double rate = exchangeRates.getOrDefault(toCurrency, 1.0);
            return amountInETB / rate;
        }
    }
    
    private void refreshExchangeRates() {
        refreshRatesButton.setDisabled(true);
        refreshRatesButton.setText("Updating...");
        
        CompletableFuture.supplyAsync(this::fetchExchangeRates)
            .thenAccept(success -> Platform.runLater(() -> {
                refreshRatesButton.setDisabled(false);
                refreshRatesButton.setText("Refresh Rates");
                
                if (success) {
                    lastUpdated = LocalDateTime.now();
                    lastUpdatedLabel.setText("Last updated: " + lastUpdated.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                    convertCurrency(); // Re-convert with new rates
                    showAlert("Success", "Exchange rates updated successfully!");
                } else {
                    showAlert("Warning", "Could not fetch latest rates. Using cached rates.");
                }
            }));
    }
    
    private boolean fetchExchangeRates() {
        try {
            // Using a free API service (you may need to register for an API key)
            // For demo purposes, we'll simulate the API call
            
            // In a real implementation, you would make an HTTP request like this:
            /*
            String apiUrl = "https://api.exchangerate-api.com/v4/latest/ETB";
            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            
            JSONObject json = new JSONObject(response.toString());
            JSONObject rates = json.getJSONObject("rates");
            
            // Update exchange rates
            for (String currency : currencies) {
                if (!currency.equals("ETB") && rates.has(currency)) {
                    exchangeRates.put(currency, rates.getDouble(currency));
                }
            }
            */
            
            // For demo purposes, simulate slight rate changes
            for (String currency : currencies) {
                if (!currency.equals("ETB")) {
                    double currentRate = exchangeRates.get(currency);
                    double variation = (Math.random() - 0.5) * 0.1; // ±5% variation
                    exchangeRates.put(currency, currentRate * (1 + variation));
                }
            }
            
            return true;
        } catch (Exception e) {
            System.err.println("Error fetching exchange rates: " + e.getMessage());
            return false;
        }
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}