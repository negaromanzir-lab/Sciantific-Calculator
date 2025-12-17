# Scientific Calculator with Ethiopian Currency Converter

A modern, feature-rich scientific calculator application built with JavaFX that includes calculation history and Ethiopian Birr (ETB) currency conversion capabilities.

## Features

### 🔢 Calculator Features
- **Basic Operations**: Addition, subtraction, multiplication, division, percentage
- **Scientific Functions**: 
  - Trigonometric: sin, cos, tan, sin⁻¹, cos⁻¹, tan⁻¹
  - Logarithmic: ln, log (base 10)
  - Exponential: eˣ, 10ˣ, xʸ
  - Roots: √, ∛, ⁿ√
  - Power: x², x³
  - Special: factorial (!), absolute value (|x|)
  - Constants: π, e
- **Memory Functions**: MC, MR, M+, M-
- **Angle Modes**: Degrees ↔ Radians toggle
- **Error Handling**: Division by zero, invalid input protection

### 🕘 History Features
- Automatic calculation history with timestamps
- Scrollable history panel
- Persistent storage (saves to JSON file)
- Clear history option
- Reusable previous calculations

### 💱 Currency Converter
- Convert Ethiopian Birr (ETB) to/from:
  - USD (US Dollar)
  - EUR (Euro)
  - GBP (British Pound)
  - SAR (Saudi Riyal)
  - AED (UAE Dirham)
  - CNY (Chinese Yuan)
- Real-time exchange rate updates
- Currency swap functionality
- Last updated timestamp
- Accurate rounding (4 decimal places)

### 🎨 User Interface
- Clean, modern design
- Dark mode & light mode toggle
- Responsive layout
- Tabbed interface (Calculator | Currency Converter)
- Professional color scheme
- Intuitive button layout

## Requirements

- Java 17 or higher
- Maven 3.6 or higher
- JavaFX 19

## Installation & Running

1. **Clone or download the project**

2. **Build the project**:
   ```bash
   mvn clean compile
   ```

3. **Run the application**:
   ```bash
   mvn javafx:run
   ```

   Or alternatively:
   ```bash
   mvn clean javafx:run
   ```

## Usage

### Calculator Tab
1. Use the number buttons (0-9) and operators (+, -, ×, ÷) for basic calculations
2. Click scientific function buttons for advanced operations
3. Toggle between DEG/RAD modes for trigonometric functions
4. Use memory buttons (MC, MR, M+, M-) for memory operations
5. View calculation history in the right panel
6. Clear history using the "Clear History" button

### Currency Converter Tab
1. Enter the amount to convert
2. Select source and target currencies from dropdowns
3. Click "Convert" to see the result
4. Use the swap button (⇄) to quickly reverse currencies
5. Click "Refresh Rates" to update exchange rates
6. View last updated timestamp at the bottom

### Theme Toggle
- Click the moon/sun button (🌙) in the top-right to switch between light and dark themes

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   ├── com/calculator/
│   │   │   ├── CalculatorApp.java          # Main application class
│   │   │   ├── CalculatorController.java   # Main UI controller
│   │   │   ├── model/
│   │   │   │   ├── CalculationHistory.java # History management
│   │   │   │   └── CurrencyConverter.java  # Currency conversion logic
│   │   │   └── service/
│   │   │       └── CalculatorEngine.java   # Calculation engine
│   │   └── module-info.java                # Module descriptor
│   └── resources/
│       └── styles/
│           └── calculator.css              # Application styling
├── pom.xml                                 # Maven configuration
└── README.md                               # This file
```

## Technical Details

- **Architecture**: MVC pattern with separate model, view, and controller components
- **Persistence**: JSON-based history storage using Gson
- **Styling**: CSS-based theming with light/dark mode support
- **Error Handling**: Comprehensive error handling for mathematical operations
- **Memory Management**: Built-in memory functions for calculator operations
- **Currency Data**: Configurable exchange rates with API integration capability

## Customization

### Adding New Currencies
1. Edit the `currencies` array in `CurrencyConverter.java`
2. Add default exchange rates in the `defaultRates` map
3. Update the API integration in `fetchExchangeRates()` method

### Modifying Themes
1. Edit `calculator.css` to customize colors and styling
2. Add new CSS classes for additional theme variants
3. Update the theme toggle logic in `CalculatorController.java`

### Extending Calculator Functions
1. Add new function buttons in `createButtonPanel()`
2. Implement the mathematical logic in `CalculatorEngine.java`
3. Update the expression parser to handle new functions

## License

This project is open source and available under the MIT License.

## Contributing

Contributions are welcome! Please feel free to submit pull requests or open issues for bugs and feature requests.