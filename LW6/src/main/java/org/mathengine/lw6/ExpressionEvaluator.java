package org.mathengine.lw6;


import java.util.*;

public class ExpressionEvaluator {

    private static final Set<Character> OPERATORS = new HashSet<>(Arrays.asList('+', '-', '*', '/'));

    public double evaluate(String expression) throws CalculatorException {
        // Validate expression
        validateExpression(expression);

        // Convert to RPN
        List<String> rpn = infixToRPN(expression);

        // Evaluate RPN
        return evaluateRPN(rpn);
    }

    public String getRPNString(String expression) throws CalculatorException {
        // Validate expression
        validateExpression(expression);

        // Convert to RPN
        List<String> rpn = infixToRPN(expression);

        // Join RPN tokens with spaces
        return String.join(" ", rpn);
    }

    private void validateExpression(String expr) throws CalculatorException {
        if (expr == null || expr.trim().isEmpty()) {
            throw new CalculatorException("Ошибка: Пустое выражение");
        }

        // Check bracket matching
        int bracketCount = 0;
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (c == '(') {
                bracketCount++;
                // Check for empty brackets
                if (i + 1 < expr.length() && expr.charAt(i + 1) == ')') {
                    throw new CalculatorException("Ошибка: Пустые скобки");
                }
            } else if (c == ')') {
                bracketCount--;
                if (bracketCount < 0) {
                    throw new CalculatorException("Ошибка: Не хватает открывающей скобки");
                }
            }
        }

        if (bracketCount > 0) {
            throw new CalculatorException("Ошибка: Не хватает закрывающей скобки");
        }

        // Check operator placement
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);

            if (OPERATORS.contains(c)) {
                // Check for operator at start (except minus for negative numbers)
                if (i == 0 && c != '-') {
                    throw new CalculatorException("Ошибка: Оператор в начале выражения");
                }

                // Check for operator at end
                if (i == expr.length() - 1) {
                    throw new CalculatorException("Ошибка: Оператор в конце выражения");
                }

                // Check for consecutive operators (except minus for negative numbers)
                if (i > 0) {
                    char prev = expr.charAt(i - 1);
                    if (OPERATORS.contains(prev) && c != '-') {
                        throw new CalculatorException("Ошибка: Два оператора подряд");
                    }
                    // Special case: operator after operator, even with minus
                    if (OPERATORS.contains(prev) && prev != '(' && c != '-') {
                        throw new CalculatorException("Ошибка: Два оператора подряд");
                    }
                }

                // Check for operator after opening bracket (except minus)
                if (i > 0 && expr.charAt(i - 1) == '(' && c != '-') {
                    throw new CalculatorException("Ошибка: Оператор после открывающей скобки");
                }

                // Check for operator before closing bracket
                if (i + 1 < expr.length() && expr.charAt(i + 1) == ')') {
                    throw new CalculatorException("Ошибка: Оператор перед закрывающей скобкой");
                }
            }
        }

        // Check decimal points
        int i = 0;
        while (i < expr.length()) {
            if (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.') {
                int dotCount = 0;
                int start = i;

                while (i < expr.length() && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                    if (expr.charAt(i) == '.') {
                        dotCount++;
                        if (dotCount > 1) {
                            throw new CalculatorException("Ошибка: Несколько десятичных точек в числе");
                        }
                        // Check if dot is at start or end of number
                        if (i == start || i == expr.length() - 1 || !Character.isDigit(expr.charAt(i + 1))) {
                            if (i == expr.length() - 1 || !Character.isDigit(expr.charAt(i + 1))) {
                                throw new CalculatorException("Ошибка: Точка в неправильном месте");
                            }
                        }
                    }
                    i++;
                }
            } else {
                i++;
            }
        }
    }

    private List<String> infixToRPN(String expression) throws CalculatorException {
        List<String> output = new ArrayList<>();
        Stack<Character> operators = new Stack<>();

        int i = 0;
        while (i < expression.length()) {
            char c = expression.charAt(i);

            // Skip whitespace
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }

            // Number (including decimals and negative numbers)
            if (Character.isDigit(c) || c == '.') {
                StringBuilder number = new StringBuilder();
                while (i < expression.length() && (Character.isDigit(expression.charAt(i)) || expression.charAt(i) == '.')) {
                    number.append(expression.charAt(i));
                    i++;
                }
                output.add(number.toString());
                continue;
            }

            // Handle negative numbers
            if (c == '-' && (i == 0 || expression.charAt(i - 1) == '(' || OPERATORS.contains(expression.charAt(i - 1)))) {
                StringBuilder number = new StringBuilder("-");
                i++;
                while (i < expression.length() && (Character.isDigit(expression.charAt(i)) || expression.charAt(i) == '.')) {
                    number.append(expression.charAt(i));
                    i++;
                }
                output.add(number.toString());
                continue;
            }

            // Operator
            if (OPERATORS.contains(c)) {
                while (!operators.isEmpty() && operators.peek() != '(' &&
                        getPrecedence(operators.peek()) >= getPrecedence(c)) {
                    output.add(String.valueOf(operators.pop()));
                }
                operators.push(c);
                i++;
                continue;
            }

            // Left parenthesis
            if (c == '(') {
                operators.push(c);
                i++;
                continue;
            }

            // Right parenthesis
            if (c == ')') {
                while (!operators.isEmpty() && operators.peek() != '(') {
                    output.add(String.valueOf(operators.pop()));
                }
                if (!operators.isEmpty()) {
                    operators.pop(); // Remove '('
                }
                i++;
                continue;
            }

            i++;
        }

        while (!operators.isEmpty()) {
            output.add(String.valueOf(operators.pop()));
        }

        return output;
    }

    private double evaluateRPN(List<String> rpn) throws CalculatorException {
        Stack<Double> stack = new Stack<>();

        for (String token : rpn) {
            if (isOperator(token)) {
                if (stack.size() < 2) {
                    throw new CalculatorException("Ошибка: Недостаточно операндов");
                }

                double b = stack.pop();
                double a = stack.pop();
                double result = applyOperator(token.charAt(0), a, b);
                stack.push(result);
            } else {
                try {
                    stack.push(Double.parseDouble(token));
                } catch (NumberFormatException e) {
                    throw new CalculatorException("Ошибка: Неверный формат числа");
                }
            }
        }

        if (stack.size() != 1) {
            throw new CalculatorException("Ошибка: Недостаточно операндов");
        }

        return stack.pop();
    }

    private double applyOperator(char op, double a, double b) throws CalculatorException {
        switch (op) {
            case '+':
                return a + b;
            case '-':
                return a - b;
            case '*':
                return a * b;
            case '/':
                if (b == 0) {
                    throw new CalculatorException("Ошибка: Деление на ноль");
                }
                return a / b;
            default:
                throw new CalculatorException("Ошибка: Неизвестный оператор");
        }
    }

    private int getPrecedence(char op) {
        switch (op) {
            case '+':
            case '-':
                return 1;
            case '*':
            case '/':
                return 2;
            default:
                return 0;
        }
    }

    private boolean isOperator(String token) {
        return token.length() == 1 && OPERATORS.contains(token.charAt(0));
    }
}