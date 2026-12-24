
package com.example.calculator;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

public class MainActivity extends Activity {

    private TextView display;
    private TextView result;
    private boolean isDegree = true;
    private boolean newInput = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        display = findViewById(R.id.display);
        result = findViewById(R.id.result);

        int[] buttonIds = {
                R.id.bSin, R.id.bCos, R.id.bTan, R.id.bLog, R.id.bLn,
                R.id.bSqrt, R.id.bAsin, R.id.bAcos, R.id.bAtan,
                R.id.bCubeRoot, R.id.bSquare, R.id.bCube, R.id.bPower,
                R.id.bPi, R.id.bE, R.id.bFactorial,
                R.id.bOpen, R.id.bClose, R.id.bPercent,
                R.id.bSeven, R.id.bEight, R.id.bNine,
                R.id.bDivide, R.id.bDelete,
                R.id.bFour, R.id.bFive, R.id.bSix,
                R.id.bMultiply, R.id.bClear,
                R.id.bOne, R.id.bTwo, R.id.bThree,
                R.id.bMinus, R.id.bReciprocal,
                R.id.bZero, R.id.bDot, R.id.bMode,
                R.id.bPlus, R.id.bEqual
        };

        for (int id : buttonIds) {
            Button button = findViewById(id);
            button.setOnClickListener(this::onButtonClick);
        }
    }

    public void onButtonClick(View view) {
        Button button = (Button) view;
        String value = button.getText().toString();
        String current = display.getText().toString();

        switch (value) {

            case "AC":
                display.setText("");
                result.setText("0");
                newInput = false;
                break;

            case "DEL":
                if (!current.isEmpty()) {
                    display.setText(current.substring(0, current.length() - 1));
                }
                break;

            case "=":
                calculate();
                break;

            case "DEG":
            case "RAD":
                isDegree = !isDegree;
                button.setText(isDegree ? "DEG" : "RAD");
                break;

            case "sin":
            case "cos":
            case "tan":
            case "sin⁻¹":
            case "cos⁻¹":
            case "tan⁻¹":
            case "log":
            case "ln":
            case "√":
            case "∛":
                appendFunction(value);
                break;

            case "π":
                append("π");
                break;

            case "e":
                append("e");
                break;

            case "x²":
                append("^2");
                break;

            case "x³":
                append("^3");
                break;

            case "xʸ":
                append("^");
                break;

            case "1/x":
                append("^(-1)");
                break;

            default:
                append(value);
                break;
        }
    }

    private void appendFunction(String value) {
        String function;

        switch (value) {
            case "sin⁻¹": function = "asin("; break;
            case "cos⁻¹": function = "acos("; break;
            case "tan⁻¹": function = "atan("; break;
            case "√": function = "sqrt("; break;
            case "∛": function = "cbrt("; break;
            default: function = value + "(";
        }

        append(function);
    }

    private void append(String value) {
        String current = display.getText().toString();

        if (newInput) {
            boolean operator = value.equals("+")
                    || value.equals("−")
                    || value.equals("×")
                    || value.equals("÷")
                    || value.equals("^")
                    || value.equals("!")
                    || value.equals("%")
                    || value.equals("^2")
                    || value.equals("^3");

            current = operator ? result.getText().toString() : "";
            newInput = false;
        }

        display.setText(current + value);
    }

    private void calculate() {
        String expression = display.getText().toString();

        if (expression.isEmpty()) {
            return;
        }

        try {
            Parser parser = new Parser(expression, isDegree);
            double answer = parser.parse();

            if (Double.isNaN(answer) || Double.isInfinite(answer)) {
                throw new ArithmeticException("Invalid result");
            }

            result.setText(format(answer));
            display.setText(expression + "\n= " + format(answer));
            newInput = true;

        } catch (Exception e) {
            result.setText("Error");
            Toast.makeText(
                    this,
                    "Invalid expression",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private String format(double value) {
        if (value == Math.rint(value)
                && Math.abs(value) < 1e15) {
            return String.format(Locale.US, "%.0f", value);
        }

        return String.format(Locale.US, "%.10g", value);
    }

    // Mathematical expression parser
    private static class Parser {

        private final String input;
        private final boolean degree;
        private int pos = -1;
        private int ch;

        Parser(String input, boolean degree) {
            this.input = input.replace("×", "*")
                    .replace("÷", "/")
                    .replace("−", "-")
                    .replace(" ", "");
            this.degree = degree;
        }

        private void nextChar() {
            pos++;
            ch = pos < input.length()
                    ? input.charAt(pos) : -1;
        }

        private boolean eat(int character) {
            while (ch == ' ') nextChar();

            if (ch == character) {
                nextChar();
                return true;
            }
            return false;
        }

        double parse() {
            nextChar();
            double value = expression();

            if (ch != -1) {
                throw new RuntimeException("Unexpected character");
            }

            return value;
        }

        // Addition and subtraction
        private double expression() {
            double value = term();

            while (true) {
                if (eat('+')) {
                    value += term();
                } else if (eat('-')) {
                    value -= term();
                } else {
                    return value;
                }
            }
        }

        // Multiplication, division and implicit multiplication
        private double term() {
            double value = unary();

            while (true) {
                if (eat('*')) {
                    value *= unary();
                } else if (eat('/')) {
                    double divisor = unary();
                    if (divisor == 0) {
                        throw new ArithmeticException("Division by zero");
                    }
                    value /= divisor;
                } else if (ch == '(' ||
                        (ch >= 'a' && ch <= 'z') ||
                        ch == 'π' || ch == 'e') {
                    value *= unary();
                } else {
                    return value;
                }
            }
        }

        // Positive and negative values
        private double unary() {
            if (eat('+')) return unary();
            if (eat('-')) return -unary();
            return power();
        }

        // Exponents
        private double power() {
            double value = postfix();

            if (eat('^')) {
                value = Math.pow(value, unary());
            }

            return value;
        }

        // Factorial and percentage
        private double postfix() {
            double value = primary();

            while (true) {
                if (eat('!')) {
                    value = factorial(value);
                } else if (eat('%')) {
                    value /= 100.0;
                } else {
                    return value;
                }
            }
        }

        private double factorial(double n) {
            if (n < 0 || n != Math.floor(n) || n > 170) {
                throw new ArithmeticException("Invalid factorial");
            }

            double answer = 1;

            for (int i = 2; i <= (int) n; i++) {
                answer *= i;
            }

            return answer;
        }

        // Numbers, constants, brackets and functions
        private double primary() {

            if (eat('(')) {
                double value = expression();

                if (!eat(')')) {
                    throw new RuntimeException("Missing bracket");
                }

                return value;
            }

            if (ch >= '0' && ch <= '9' || ch == '.') {
                int start = pos;

                while ((ch >= '0' && ch <= '9') || ch == '.') {
                    nextChar();
                }

                if (ch == 'E' || ch == 'e') {
                    nextChar();
                    if (ch == '+' || ch == '-') nextChar();

                    while (ch >= '0' && ch <= '9') {
                        nextChar();
                    }
                }

                return Double.parseDouble(
                        input.substring(start, pos)
                );
            }

            if (ch == 'π') {
                nextChar();
                return Math.PI;
            }

            if (ch == 'e') {
                nextChar();
                return Math.E;
            }

            if (ch >= 'a' && ch <= 'z') {

                int start = pos;

                while (ch >= 'a' && ch <= 'z') {
                    nextChar();
                }

                String function = input.substring(start, pos);

                if (function.equals("pi")) return Math.PI;

                double argument = primary();

                return applyFunction(function, argument);
            }

            throw new RuntimeException("Unexpected input");
        }

        private double applyFunction(String function, double x) {

            double angle = degree ? Math.toRadians(x) : x;

            switch (function) {

                case "sin": return Math.sin(angle);
                case "cos": return Math.cos(angle);
                case "tan": return Math.tan(angle);

                case "asin":
                    return degree
                            ? Math.toDegrees(Math.asin(x))
                            : Math.asin(x);

                case "acos":
                    return degree
                            ? Math.toDegrees(Math.acos(x))
                            : Math.acos(x);

                case "atan":
                    return degree
                            ? Math.toDegrees(Math.atan(x))
                            : Math.atan(x);

                case "log": return Math.log10(x);
                case "ln": return Math.log(x);
                case "sqrt": return Math.sqrt(x);
                case "cbrt": return Math.cbrt(x);

                default:
                    throw new RuntimeException("Unknown function");
            }
        }
    }
}
