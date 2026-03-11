package calculator;

import java.awt.*;
import java.awt.event.KeyEvent;
import javax.swing.*;
import javax.swing.border.Border;

public class Calculator extends JFrame {

    private JTextArea display;

    private Logic logic = new Logic();

    public Calculator() {
        // Frame configuration
        setSize(400, 550);
        setTitle("Calculator");
        setLocationRelativeTo(null);
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Initialize other components
        init();

        keyBinds();
    }

    private void keyBinds() {
        display.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int code = e.getKeyCode();

                switch (code) {
                    case KeyEvent.VK_BACK_SPACE -> {
                        logic.backspace();
                        updateDisplay();
                        e.consume();
                    }
                    case KeyEvent.VK_ESCAPE -> {
                        logic.clear();
                        updateDisplay();
                        e.consume();
                    }
                    case KeyEvent.VK_ENTER -> display.setText(logic.getResult());
                }
            }

            @Override
            public void keyTyped(java.awt.event.KeyEvent e) {
                char c = e.getKeyChar();

                if (Character.isDigit(c)) {
                    logic.inputDigit(Character.getNumericValue(c));
                    updateDisplay();
                } else if (c == '+') {
                    logic.inputOperation(Operator.ADD);
                    updateDisplay();
                } else if (c == '-') {
                    logic.inputOperation(Operator.SUBTRACT);
                    updateDisplay();
                } else if (c == '*' || c == 'x' || c == '×') {
                    logic.inputOperation(Operator.MULTIPLY);
                    updateDisplay();
                } else if (c == '/') {
                    logic.inputOperation(Operator.DIVIDE);
                    updateDisplay();
                } else if (c == '^') {
                    logic.inputOperation(Operator.POWER);
                    updateDisplay();
                } else if (c == '|') {
                    logic.inputOperation(Operator.NTHROOT);
                    updateDisplay();
                } else if (c == '.') {
                    logic.inputDecimal();
                    updateDisplay();
                }
            }
        });
    }

    private void init() {
        Border border = BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(5, 5, 5, 5, Color.black),
                BorderFactory.createLoweredBevelBorder());

        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.add(Box.createVerticalStrut(25));

        display = new JTextArea();
        display.setEditable(false);
        display.setForeground(Color.white);
        display.setBackground(new Color(60, 60, 60));
        display.setCaretColor(new Color(60, 60, 60));
        display.setBorder(BorderFactory.createCompoundBorder(border, BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        display.setFont(new Font("BOLD", Font.BOLD, 25));
        display.setMaximumSize(new Dimension(325, 60));
        container.add(display);

        JPanel btnsContainer = createButtonsLayout();
        container.add(btnsContainer);

        add(container);
    }

    private JPanel createButtonsLayout() {
        int margin = 8;

        JPanel container = new JPanel(new GridLayout(1, 2, margin, margin));
        JPanel numbersPanel = new JPanel(new GridLayout(5, 2, margin, margin));
        JPanel opsPanel = new JPanel(new GridLayout(5, 2, margin, margin));

        container.setBackground(new Color(0, 0, 0, 0));
        numbersPanel.setBackground(new Color(0, 0, 0, 0));
        opsPanel.setBackground(new Color(0, 0, 0, 0));

        container.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // Clear button
        JButton clearBtn = createButton("C");
        clearBtn.setToolTipText("Clear display");
        clearBtn.addActionListener((e) -> {
            logic.clear();
            updateDisplay();
        });
        opsPanel.add(clearBtn);

        // Back button 
        JButton backBtn = createButton("⌫");
        backBtn.setToolTipText("Erase previous input");
        backBtn.addActionListener((e) -> {
            logic.backspace();
            updateDisplay();
        });
        opsPanel.add(backBtn);

        // Numbers buttons
        for (int i = 9; i >= 0; i--) {
            int val = i;
            JButton btn = createButton("" + i);
            btn.addActionListener((e) -> {
                logic.inputDigit(val);
                updateDisplay();
            });
            numbersPanel.add(btn);
        }

        // Operations buttons
        for (Operator operator : logic.getOperators()) {
            JButton btn = createButton(operator.getSymbol());
            btn.setToolTipText(operator.getToolTip());
            btn.addActionListener((e) -> {
                logic.inputOperation(operator);
                updateDisplay();
            });
            opsPanel.add(btn);
        }

        // Decimal point button
        JButton decimalBtn = createButton(".");
        decimalBtn.setToolTipText("Adds a decimal point");
        decimalBtn.addActionListener((e) -> {
            logic.inputDecimal();
            updateDisplay();
        });
        opsPanel.add(decimalBtn);

        // Equals button
        JButton equalsBtn = createButton("=");
        equalsBtn.setToolTipText("Evaluate operation");
        equalsBtn.addActionListener((e) -> {
            display.setText(logic.getResult());
            display.requestFocus();
        });
        opsPanel.add(equalsBtn);

        container.add(numbersPanel);
        container.add(opsPanel);

        return container;
    }

    private JButton createButton(String name) {
        JButton btn = new JButton(name);
        btn.setFont(new Font("BOLD", Font.BOLD, 30));
        btn.setBackground(Color.white);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createRaisedBevelBorder());
        return btn;
    }

    private void updateDisplay() {
        display.setText(logic.getDisplayText());
        display.requestFocus();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(
                    UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (ClassNotFoundException | IllegalAccessException | InstantiationException | UnsupportedLookAndFeelException e) {
            System.out.println("No s'ha establert el look desitjat: " + e);
        }

        new Calculator().setVisible(true);
    }
}
