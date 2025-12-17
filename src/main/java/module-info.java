module calculator {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;
    requires org.json;
    
    exports com.calculator;
    exports com.calculator.model;
    exports com.calculator.service;
}