#!/bin/bash

echo "Scientific Calculator with Ethiopian Currency Converter"
echo "======================================================="
echo

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "ERROR: Maven is not installed or not in PATH"
    echo
    echo "Please install Maven first:"
    echo "- Ubuntu/Debian: sudo apt install maven"
    echo "- macOS: brew install maven"
    echo "- Or download from https://maven.apache.org/download.cgi"
    echo
    exit 1
fi

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "ERROR: Java is not installed or not in PATH"
    echo
    echo "Please install Java 17 or higher first"
    echo
    exit 1
fi

echo "Building and running the application..."
echo

# Clean and compile
mvn clean compile
if [ $? -ne 0 ]; then
    echo
    echo "ERROR: Build failed"
    exit 1
fi

# Run the application
mvn javafx:run