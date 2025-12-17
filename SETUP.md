# Setup Guide - Scientific Calculator with Ethiopian Currency Converter

## Prerequisites

Before running the application, you need to install the following software:

### 1. Java Development Kit (JDK) 17 or higher

**Download and Install:**
1. Go to [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://adoptium.net/)
2. Download JDK 17 or higher for Windows
3. Run the installer and follow the setup wizard
4. Verify installation by opening Command Prompt and typing:
   ```cmd
   java -version
   javac -version
   ```

### 2. Apache Maven 3.6 or higher

**Download and Install:**
1. Go to [Apache Maven](https://maven.apache.org/download.cgi)
2. Download the Binary zip archive (e.g., `apache-maven-3.9.5-bin.zip`)
3. Extract to a folder like `C:\apache-maven-3.9.5`
4. Add Maven to your PATH:
   - Open System Properties → Advanced → Environment Variables
   - Add `C:\apache-maven-3.9.5\bin` to your PATH variable
   - Create a new system variable `MAVEN_HOME` with value `C:\apache-maven-3.9.5`
5. Verify installation by opening a new Command Prompt and typing:
   ```cmd
   mvn -version
   ```

## Running the Application

### Option 1: Using the Batch File (Recommended)
1. Double-click `run.bat` in the project folder
2. The script will check prerequisites and run the application automatically

### Option 2: Manual Command Line
1. Open Command Prompt in the project directory
2. Run the following commands:
   ```cmd
   mvn clean compile
   mvn javafx:run
   ```

### Option 3: Using an IDE
1. Import the project into your IDE (IntelliJ IDEA, Eclipse, VS Code)
2. Make sure the IDE recognizes it as a Maven project
3. Run the main class: `com.calculator.CalculatorApp`

## Troubleshooting

### Common Issues:

**1. "mvn is not recognized as a command"**
- Maven is not installed or not in PATH
- Follow the Maven installation steps above
- Restart your command prompt after adding to PATH

**2. "java is not recognized as a command"**
- Java is not installed or not in PATH
- Install JDK 17 or higher
- Make sure JAVA_HOME is set correctly

**3. JavaFX Runtime Components Missing**
- The project includes JavaFX dependencies in pom.xml
- Run with `mvn javafx:run` instead of `java -jar`

**4. Module Path Issues**
- Make sure you're using Java 17 or higher
- The project uses Java modules (module-info.java)

**5. Build Failures**
- Check internet connection (Maven downloads dependencies)
- Try running `mvn clean` first, then `mvn compile`

### IDE-Specific Setup:

**IntelliJ IDEA:**
1. File → Open → Select the project folder
2. Wait for Maven import to complete
3. Go to Run → Edit Configurations
4. Add new Application configuration:
   - Main class: `com.calculator.CalculatorApp`
   - Module: `calculator`
   - VM options: `--module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml`

**Eclipse:**
1. File → Import → Existing Maven Projects
2. Select the project folder
3. Right-click project → Run As → Java Application
4. Select `CalculatorApp` as main class

**VS Code:**
1. Open the project folder
2. Install Java Extension Pack
3. The project should be automatically recognized
4. Use F5 to run or use the Run button

## Project Structure Verification

After setup, your project should look like this:
```
scientific-calculator/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── com/calculator/
│   │   │   │   ├── CalculatorApp.java
│   │   │   │   ├── CalculatorController.java
│   │   │   │   ├── model/
│   │   │   │   │   ├── CalculationHistory.java
│   │   │   │   │   └── CurrencyConverter.java
│   │   │   │   └── service/
│   │   │   │       └── CalculatorEngine.java
│   │   │   └── module-info.java
│   │   └── resources/
│   │       └── styles/
│   │           └── calculator.css
├── pom.xml
├── run.bat
├── README.md
└── SETUP.md
```

## Performance Tips

1. **First Run**: The first run may take longer as Maven downloads dependencies
2. **Memory**: The application uses minimal memory (~50MB)
3. **Storage**: History is saved to `calculator_history.json` in the project directory

## Getting Help

If you encounter issues:
1. Check this setup guide first
2. Verify all prerequisites are installed correctly
3. Try running from a fresh command prompt
4. Check the console output for specific error messages

## Next Steps

Once the application is running:
1. Try basic calculations to test functionality
2. Switch between Calculator and Currency Converter tabs
3. Test the dark/light theme toggle
4. Explore scientific functions and history features

Happy calculating! 🧮