import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Calculator extends JFrame implements ActionListener {
    private JTextField display;
    private JTextArea historyArea;
    private StringBuilder currentInput;
    private double num1, num2, result;
    private char operator;
    private boolean operatorPressed = false;
    private JButton clearHistoryButton;

    public Calculator() {
        setTitle("Calculator App with History");
        setSize(400, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        currentInput = new StringBuilder();

        // ---------- Display ----------
        display = new JTextField();
        display.setEditable(false);
        display.setFont(new Font("Arial", Font.BOLD, 28));
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        add(display, BorderLayout.NORTH);

        // ---------- Buttons ----------
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(4, 4, 10, 10));

        String[] buttons = {
            "7", "8", "9", "/",
            "4", "5", "6", "*",
            "1", "2", "3", "-",
            "0", "C", "=", "+"
        };

        for (String text : buttons) {
            JButton button = new JButton(text);
            button.setFont(new Font("Arial", Font.BOLD, 20));
            button.addActionListener(this);
            buttonPanel.add(button);
        }

        add(buttonPanel, BorderLayout.CENTER);

        // ---------- History Panel ----------
        JPanel historyPanel = new JPanel(new BorderLayout(5, 5));
        historyArea = new JTextArea(6, 20);
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Consolas", Font.PLAIN, 16));

        JScrollPane scrollPane = new JScrollPane(historyArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("History"));
        historyPanel.add(scrollPane, BorderLayout.CENTER);

        // ---------- Clear History Button ----------
        clearHistoryButton = new JButton("Clear History");
        clearHistoryButton.setFont(new Font("Arial", Font.BOLD, 14));
        clearHistoryButton.addActionListener(e -> historyArea.setText(""));
        historyPanel.add(clearHistoryButton, BorderLayout.SOUTH);

        add(historyPanel, BorderLayout.SOUTH);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        if (Character.isDigit(command.charAt(0))) {
            // Number pressed
            currentInput.append(command);
            display.setText(currentInput.toString());
        } else if (command.equals("C")) {
            // Clear current input (does not clear history)
            currentInput.setLength(0);
            display.setText("");
            operatorPressed = false;
        } else if (command.equals("=")) {
            // Perform calculation
            try {
                // If user typed like "123+456", split will work.
                String expr = currentInput.toString();
                // If user pressed = immediately after an operator (invalid), ignore
                if (expr.isEmpty() || expr.endsWith("+") || expr.endsWith("-") || expr.endsWith("*") || expr.endsWith("/")) {
                    return;
                }

                // Find operator index (first occurrence of any operator)
                int opIndex = -1;
                for (int i = 0; i < expr.length(); i++) {
                    char c = expr.charAt(i);
                    if (c == '+' || c == '-' || c == '*' || c == '/') {
                        opIndex = i;
                        break;
                    }
                }
                if (opIndex == -1) return;

                String left = expr.substring(0, opIndex);
                String right = expr.substring(opIndex + 1);
                operator = expr.charAt(opIndex);

                if (left.isEmpty() || right.isEmpty()) return;

                num1 = Double.parseDouble(left);
                num2 = Double.parseDouble(right);

                switch (operator) {
                    case '+': result = num1 + num2; break;
                    case '-': result = num1 - num2; break;
                    case '*': result = num1 * num2; break;
                    case '/':
                        if (num2 == 0) {
                            display.setText("Error: /0");
                            currentInput.setLength(0);
                            operatorPressed = false;
                            return;
                        }
                        result = num1 / num2;
                        break;
                    default:
                        return;
                }

                String expression = left + " " + operator + " " + right + " = " + result;
                display.setText(String.valueOf(result));
                historyArea.append(expression + "\n");

                // Keep the result as the current input so user can do: result + 5 ...
                currentInput.setLength(0);
                // store result as new current input (without trailing .0 if integer)
                String resultStr = formatResult(result);
                currentInput.append(resultStr);
                operatorPressed = false;
            } catch (Exception ex) {
                display.setText("Error");
                currentInput.setLength(0);
                operatorPressed = false;
            }
        } else {
            // Operator pressed (+ - * /)
            // Two scenarios:
            // 1) User has typed a number and presses operator -> append operator
            // 2) User just got a result (currentInput holds that result) and presses operator -> append operator
            // Prevent multiple operator presses in a row.
            if (operatorPressed) {
                // ignore if operator already placed
                return;
            }

            if (currentInput.length() == 0) {
                // No currentInput but display may have a result (user pressed = before)
                String disp = display.getText().trim();
                if (!disp.isEmpty()) {
                    // use displayed value as left operand
                    currentInput.append(disp);
                } else {
                    // nothing to operate on
                    return;
                }
            }

            // append operator
            currentInput.append(command);
            operator = command.charAt(0);
            operatorPressed = true;
            display.setText(currentInput.toString());
        }
    }

    private String formatResult(double value) {
        if (value == (long) value) {
            return String.format("%d", (long) value);
        } else {
            return String.valueOf(value);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Calculator().setVisible(true));
    }
}
