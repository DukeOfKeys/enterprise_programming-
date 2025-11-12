package org.mathengine.lw6;


import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CalculatorApp extends Application {

    private TextField display;
    private Label rpnLabel;
    private Label errorLabel;
    private StringBuilder currentExpression;
    private ExpressionEvaluator evaluator;

    @Override
    public void start(Stage primaryStage) {
        currentExpression = new StringBuilder();
        evaluator = new ExpressionEvaluator();

        // Main layout
        VBox root = new VBox(10);
        root.setPadding(new Insets(15));
        root.setAlignment(Pos.CENTER);

        // Display
        display = new TextField();
        display.setEditable(false);
        display.setAlignment(Pos.CENTER_RIGHT);
        display.setPrefHeight(50);
        display.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // RPN Label
        rpnLabel = new Label("Польская запись: ");
        rpnLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #0066cc; -fx-font-weight: bold;");
        rpnLabel.setWrapText(true);
        rpnLabel.setMaxWidth(400);
        rpnLabel.setAlignment(Pos.CENTER);
        rpnLabel.setMinHeight(30);

        // Error label
        errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 14px; -fx-font-weight: bold;");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setMaxWidth(400);
        errorLabel.setAlignment(Pos.CENTER);
        errorLabel.setMinHeight(30);

        // Button grid
        GridPane buttonGrid = createButtonGrid();

        root.getChildren().addAll(display, rpnLabel, errorLabel, buttonGrid);

        Scene scene = new Scene(root, 450, 600);

        // Add keyboard support
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyPress);

        primaryStage.setTitle("JavaFX Калькулятор (RPN)");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    private GridPane createButtonGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER);

        // First row: C, (, ), ← (Backspace)
        addButton(grid, "C", 0, 0, this::handleClear);
        addButton(grid, "(", 1, 0, this::handleInput);
        addButton(grid, ")", 2, 0, this::handleInput);
        addButton(grid, "←", 3, 0, this::handleBackspace);

        // Number and operator buttons
        String[][] buttons = {
                {"7", "8", "9", "/"},
                {"4", "5", "6", "*"},
                {"1", "2", "3", "-"},
                {"0", ".", "=", "+"}
        };

        for (int row = 0; row < buttons.length; row++) {
            for (int col = 0; col < buttons[row].length; col++) {
                String text = buttons[row][col];
                if (!text.isEmpty()) {
                    if (text.equals("=")) {
                        addButton(grid, text, col, row + 1, this::handleEquals);
                    } else {
                        addButton(grid, text, col, row + 1, this::handleInput);
                    }
                }
            }
        }

        return grid;
    }

    private void addButton(GridPane grid, String text, int col, int row, ButtonHandler handler) {
        Button button = new Button(text);
        button.setPrefSize(80, 60);
        button.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        button.setOnAction(e -> handler.handle(text));
        grid.add(button, col, row);
    }

    private void handleInput(String value) {
        currentExpression.append(value);
        display.setText(currentExpression.toString());
        errorLabel.setVisible(false);
        updateRPNDisplay();
    }

    private void handleClear(String value) {
        currentExpression.setLength(0);
        display.setText("");
        errorLabel.setVisible(false);
        rpnLabel.setText("Польская запись: ");
    }

    private void handleBackspace(String value) {
        if (currentExpression.length() > 0) {
            currentExpression.setLength(currentExpression.length() - 1);
            display.setText(currentExpression.toString());
            errorLabel.setVisible(false);
            updateRPNDisplay();
        }
    }

    private void handleEquals(String value) {
        String expression = currentExpression.toString().trim();

        if (expression.isEmpty()) {
            showError("Ошибка: Пустое выражение");
            rpnLabel.setText("Польская запись: ");
            return;
        }

        try {
            double result = evaluator.evaluate(expression);

            // Format result
            String resultStr;
            if (result == (long) result) {
                resultStr = String.format("%d", (long) result);
            } else {
                resultStr = String.format("%.6f", result).replaceAll("0*$", "").replaceAll("\\.$", "");
            }

            display.setText(resultStr);
            currentExpression.setLength(0);
            currentExpression.append(resultStr);
            errorLabel.setVisible(false);

        } catch (CalculatorException e) {
            showError(e.getMessage());
        }
    }

    private void updateRPNDisplay() {
        String expression = currentExpression.toString().trim();

        if (expression.isEmpty()) {
            rpnLabel.setText("Польская запись: ");
            return;
        }

        try {
            String rpn = evaluator.getRPNString(expression);
            rpnLabel.setText("Польская запись: " + rpn);
        } catch (CalculatorException e) {
            rpnLabel.setText("Польская запись: (некорректное выражение)");
        }
    }

    private void handleKeyPress(KeyEvent event) {
        String key = event.getText();
        KeyCode code = event.getCode();

        // Handle numbers
        if (key.matches("[0-9]")) {
            handleInput(key);
            event.consume();
        }
        // Handle operators
        else if (key.matches("[+\\-*/\\.]")){
            handleInput(key);
            event.consume();
        }
        // Handle parentheses
        else if (key.equals("(") || key.equals(")")) {
            handleInput(key);
            event.consume();
        }
        // Handle Enter/Return for equals
        else if (code == KeyCode.ENTER) {
            handleEquals("=");
            event.consume();
        }
        // Handle Backspace
        else if (code == KeyCode.BACK_SPACE) {
            handleBackspace("←");
            event.consume();
        }
        // Handle Escape for clear
        else if (code == KeyCode.ESCAPE) {
            handleClear("C");
            event.consume();
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        rpnLabel.setText("Польская запись: (ошибка)");
    }

    @FunctionalInterface
    private interface ButtonHandler {
        void handle(String value);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
