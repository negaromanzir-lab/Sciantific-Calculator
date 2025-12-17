package com.calculator.service;

import java.util.Stack;
import java.util.HashMap;
import java.util.Map;

public class CalculatorEngine {
    
    public enum AngleMode {
        DEGREES, RADIANS
    }
    
    private AngleMode angleMode = AngleMode.DEGREES;
    private double memory = 0.0;
    
    public void setAngleMode(AngleMode mode) {
        this.angleMode = mode;
    }
    
    public AngleMode getAngleMode() {
        return angleMode;
    }
    
    public double evaluate(String expression) throws Exception {
        // Replace display symbols with calculation symbols
        expression = preprocessExpression(expression);
        
        // Handle scientific functions first
        expression = evaluateScientificFunctions(expression);
        
        // Evaluate basic arithmetic
        return evaluateArithmetic(expression);
    }
    
    private String preprocessExpression(String expr) {
        return expr.replace("×", "*")
                  .replace("÷", "/")
                  .replace("π", String.valueOf(Math.PI))
                  .replace("e", String.valueOf(Math.E));
    }
    
    private String evaluateScientificFunctions(String expr) throws Exception {
        // Handle functions like sin, cos, tan, ln, log, etc.
        Map<String, java.util.function.Function<Double, Double>> functions = new HashMap<>();
        
        functions.put("sin", x -> angleMode == AngleMode.DEGREES ? Math.sin(Math.toRadians(x)) : Math.sin(x));
        functions.put("cos", x -> angleMode == AngleMode.DEGREES ? Math.cos(Math.toRadians(x)) : Math.cos(x));
        functions.put("tan", x -> angleMode == AngleMode.DEGREES ? Math.tan(Math.toRadians(x)) : Math.tan(x));
        functions.put("sin⁻¹", x -> angleMode == AngleMode.DEGREES ? Math.toDegrees(Math.asin(x)) : Math.asin(x));
        functions.put("cos⁻¹", x -> angleMode == AngleMode.DEGREES ? Math.toDegrees(Math.acos(x)) : Math.acos(x));
        functions.put("tan⁻¹", x -> angleMode == AngleMode.DEGREES ? Math.toDegrees(Math.atan(x)) : Math.atan(x));
        functions.put("ln", Math::log);
        functions.put("log", x -> Math.log10(x));
        functions.put("√", Math::sqrt);
        functions.put("∛", x -> Math.cbrt(x));
        functions.put("eˣ", Math::exp);
        functions.put("10ˣ", x -> Math.pow(10, x));
        functions.put("|x|", Math::abs);
        
        // Process functions
        for (Map.Entry<String, java.util.function.Function<Double, Double>> entry : functions.entrySet()) {
            String func = entry.getKey();
            while (expr.contains(func + "(")) {
                int start = expr.indexOf(func + "(");
                int parenCount = 1;
                int end = start + func.length() + 1;
                
                while (end < expr.length() && parenCount > 0) {
                    if (expr.charAt(end) == '(') parenCount++;
                    if (expr.charAt(end) == ')') parenCount--;
                    end++;
                }
                
                if (parenCount == 0) {
                    String innerExpr = expr.substring(start + func.length() + 1, end - 1);
                    double value = evaluateArithmetic(innerExpr);
                    double result = entry.getValue().apply(value);
                    expr = expr.substring(0, start) + result + expr.substring(end);
                } else {
                    throw new Exception("Mismatched parentheses");
                }
            }
        }
        
        // Handle special functions
        expr = handleFactorial(expr);
        expr = handlePower(expr);
        
        return expr;
    }
    
    private String handleFactorial(String expr) throws Exception {
        while (expr.contains("!")) {
            int pos = expr.indexOf("!");
            int start = pos - 1;
            
            // Find the start of the number
            while (start >= 0 && (Character.isDigit(expr.charAt(start)) || expr.charAt(start) == '.')) {
                start--;
            }
            start++;
            
            String numberStr = expr.substring(start, pos);
            double number = Double.parseDouble(numberStr);
            double result = factorial((int) number);
            
            expr = expr.substring(0, start) + result + expr.substring(pos + 1);
        }
        return expr;
    }
    
    private String handlePower(String expr) throws Exception {
        // Handle x², x³, xʸ
        expr = expr.replace("x²", "^2");
        expr = expr.replace("x³", "^3");
        expr = expr.replace("xʸ", "^");
        
        while (expr.contains("^")) {
            int pos = expr.indexOf("^");
            
            // Find base
            int baseStart = pos - 1;
            while (baseStart >= 0 && (Character.isDigit(expr.charAt(baseStart)) || expr.charAt(baseStart) == '.')) {
                baseStart--;
            }
            baseStart++;
            
            // Find exponent
            int expEnd = pos + 1;
            while (expEnd < expr.length() && (Character.isDigit(expr.charAt(expEnd)) || expr.charAt(expEnd) == '.')) {
                expEnd++;
            }
            
            double base = Double.parseDouble(expr.substring(baseStart, pos));
            double exponent = Double.parseDouble(expr.substring(pos + 1, expEnd));
            double result = Math.pow(base, exponent);
            
            expr = expr.substring(0, baseStart) + result + expr.substring(expEnd);
        }
        
        return expr;
    }
    
    private double factorial(int n) {
        if (n < 0) throw new IllegalArgumentException("Factorial of negative number");
        if (n <= 1) return 1;
        double result = 1;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }
    
    private double evaluateArithmetic(String expr) throws Exception {
        // Simple arithmetic evaluator using stacks
        Stack<Double> values = new Stack<>();
        Stack<Character> operators = new Stack<>();
        
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            
            if (c == ' ') continue;
            
            if (Character.isDigit(c) || c == '.') {
                StringBuilder sb = new StringBuilder();
                while (i < expr.length() && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                    sb.append(expr.charAt(i++));
                }
                i--; // Back up one position
                values.push(Double.parseDouble(sb.toString()));
            } else if (c == '(') {
                operators.push(c);
            } else if (c == ')') {
                while (operators.peek() != '(') {
                    values.push(applyOperation(operators.pop(), values.pop(), values.pop()));
                }
                operators.pop(); // Remove '('
            } else if (isOperator(c)) {
                while (!operators.empty() && hasPrecedence(c, operators.peek())) {
                    values.push(applyOperation(operators.pop(), values.pop(), values.pop()));
                }
                operators.push(c);
            }
        }
        
        while (!operators.empty()) {
            values.push(applyOperation(operators.pop(), values.pop(), values.pop()));
        }
        
        return values.pop();
    }
    
    private boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/' || c == '%';
    }
    
    private boolean hasPrecedence(char op1, char op2) {
        if (op2 == '(' || op2 == ')') return false;
        if ((op1 == '*' || op1 == '/' || op1 == '%') && (op2 == '+' || op2 == '-')) return false;
        return true;
    }
    
    private double applyOperation(char op, double b, double a) throws Exception {
        switch (op) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/':
                if (b == 0) throw new Exception("Division by zero");
                return a / b;
            case '%': return a % b;
            default: throw new Exception("Invalid operator");
        }
    }
    
    // Memory functions
    public void memoryStore(double value) {
        memory = value;
    }
    
    public double memoryRecall() {
        return memory;
    }
    
    public void memoryAdd(double value) {
        memory += value;
    }
    
    public void memorySubtract(double value) {
        memory -= value;
    }
    
    public void memoryClear() {
        memory = 0.0;
    }
}