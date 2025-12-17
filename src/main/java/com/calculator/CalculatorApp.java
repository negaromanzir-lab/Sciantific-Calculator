package com.calculator;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class CalculatorApp extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        CalculatorController controller = new CalculatorController();
        Scene scene = new Scene(controller.getView(), 900, 700);
        
        // Load CSS
        scene.getStylesheets().add(getClass().getResource("/styles/calculator.css").toExternalForm());
        
        primaryStage.setTitle("Scientific Calculator with ETB Converter");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
