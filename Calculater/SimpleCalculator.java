import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SimpleCalculator extends JFrame implements ActionListener {

    private final JTextField display;
    private double firstNumber = 0;
    private String operator = "";
    private boolean startNewNumber = true;

    public SimpleCalculator() {
        // 1. Setup the main window (JFrame)
        setTitle("Simple Calculator");
        setSize(320, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen
        setLayout(new BorderLayout(10, 10));

        // 2. Setup the Display Screen (JTextField)
        display = new JTextField("0");
        display.setFont(new Font("SansSerif", Font.BOLD, 28));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);
        display.setBackground(Color.WHITE);
        display.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        add(display, BorderLayout.NORTH);

        // 3. Setup the Button Grid (JPanel with GridLayout)
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(4, 4, 8, 8));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        String[] buttons = {
            "7", "8", "9", "/",
            "4", "5", "6", "*",
            "1", "2", "3", "-",
            "C", "0", "=", "+"
        };

        for (String text : buttons) {
            JButton button = new JButton(text);
            button.setFont(new Font("SansSerif", Font.BOLD, 20));
            button.setFocusPainted(false);
            button.addActionListener(this);
            
            // Optional: Highlight operator and clear buttons
            if ("/*-+=".contains(text)) {
                button.setBackground(new Color(230, 240, 255));
            } else if ("C".equals(text)) {
                button.setBackground(new Color(255, 225, 225));
            }
            
            buttonPanel.add(button);
        }

        add(buttonPanel, BorderLayout.CENTER);
    }

    // 4. Handle Button Clicks (Event Listener)
    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        // If a digit (0-9) is pressed
        if ("0123456789".contains(command)) {
            if (startNewNumber) {
                display.setText(command);
                startNewNumber = false;
            } else {
                // Prevent multiple leading zeros
                if (display.getText().equals("0")) {
                    display.setText(command);
                } else {
                    display.setText(display.getText() + command);
                }
            }
        } 
        // If Clear ('C') is pressed
        else if ("C".equals(command)) {
            display.setText("0");
            firstNumber = 0;
            operator = "";
            startNewNumber = true;
        } 
        // If Equals ('=') is pressed
        else if ("=".equals(command)) {
            if (!operator.isEmpty() && !startNewNumber) {
                double secondNumber = Double.parseDouble(display.getText());
                calculate(secondNumber);
                operator = "";
                startNewNumber = true;
            }
        } 
        // If an Operator (+, -, *, /) is pressed
        else {
            if (!operator.isEmpty() && !startNewNumber) {
                // Allows chaining operations (e.g., 5 + 3 + 2)
                double secondNumber = Double.parseDouble(display.getText());
                calculate(secondNumber);
            } else {
                firstNumber = Double.parseDouble(display.getText());
            }
            operator = command;
            startNewNumber = true;
        }
    }

    // 5. Perform the Arithmetic
    private void calculate(double secondNumber) {
        double result = 0;

        switch (operator) {
            case "+":
                result = firstNumber + secondNumber;
                break;
            case "-":
                result = firstNumber - secondNumber;
                break;
            case "*":
                result = firstNumber * secondNumber;
                break;
            case "/":
                if (secondNumber == 0) {
                    display.setText("Error: Div by 0");
                    firstNumber = 0;
                    operator = "";
                    startNewNumber = true;
                    return;
                }
                result = firstNumber / secondNumber;
                break;
        }

        // Format output: remove ".0" if the result is a whole number
        if (result == (long) result) {
            display.setText(String.valueOf((long) result));
        } else {
            display.setText(String.valueOf(result));
        }
        
        firstNumber = result;
    }

    // 6. Launch safely on the Event Dispatch Thread (EDT)
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SimpleCalculator calc = new SimpleCalculator();
            calc.setVisible(true);
        });
    }
}