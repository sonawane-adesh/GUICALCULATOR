
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.Arrays;

public class CalculatorGUI extends JFrame implements ActionListener, KeyListener {
    private JTextField display;
    private JTextArea historyArea;
    private boolean darkMode = true;

    
    private Double num1 = null, num2 = null;
    private Character operator = null;

    public CalculatorGUI() {
        setTitle("Professional Scientific Calculator");
        setSize(780, 540);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setMinimumSize(new Dimension(680, 460));

       
        display = new JTextField();
        display.setEditable(false);
        display.setFont(new Font("Consolas", Font.PLAIN, 24));
        display.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(display, BorderLayout.NORTH);

        
        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        JScrollPane historyScroll = new JScrollPane(historyArea);
        historyScroll.setPreferredSize(new Dimension(240, 0));
        add(historyScroll, BorderLayout.EAST);

        
        JPanel panel = new JPanel(new GridLayout(7, 6, 8, 8));

        String[] buttons = {
            "7","8","9","+","sin","cos",
            "4","5","6","-","tan","log",
            "1","2","3","*","ln","exp",
            "0",".","%","/","π","^",
            "√","C","CE","⌫","=","Theme",
            "Save","Load","ClearHist","(",")","Ans"
        };

        for (String b : buttons) {
            JButton btn = new JButton(b);
            btn.setFont(new Font("Arial", Font.BOLD, 18));
            btn.setFocusPainted(false);
            btn.addActionListener(this);
            panel.add(btn);
        }
        add(panel, BorderLayout.CENTER);

        
        applyTheme();

        
        addKeyListener(this);
        setFocusable(true);
        requestFocusInWindow();

        
        setLocationRelativeTo(null);
        setVisible(true);
    }

    
    private void applyTheme() {
        Color bg, fg, btnBg, btnFg, histBg, histFg;
        if (darkMode) {
            bg = new Color(30, 30, 30);
            fg = new Color(220, 220, 220);
            btnBg = new Color(55, 55, 55);
            btnFg = new Color(180, 220, 255);
            histBg = new Color(25, 25, 25);
            histFg = new Color(200, 200, 200);
        } else {
            bg = new Color(245, 245, 245);
            fg = new Color(20, 20, 20);
            btnBg = new Color(230, 230, 230);
            btnFg = new Color(0, 80, 150);
            histBg = new Color(250, 250, 250);
            histFg = new Color(30, 30, 30);
        }

        getContentPane().setBackground(bg);
        display.setBackground(bg);
        display.setForeground(fg);
        historyArea.setBackground(histBg);
        historyArea.setForeground(histFg);

        
        for (Component c : ((Container)getContentPane().getComponent(2)).getComponents()) {
            if (c instanceof JButton) {
                c.setBackground(btnBg);
                c.setForeground(btnFg);
            }
        }
    }

    
    private void resetAll() {
        display.setText("");
        num1 = null; num2 = null; operator = null;
    }

    private void backspace() {
        String t = display.getText();
        if (!t.isEmpty()) display.setText(t.substring(0, t.length() - 1));
    }

    private boolean hasOperatorInDisplay() {
        return display.getText().contains(" + ") || display.getText().contains(" - ")
            || display.getText().contains(" * ") || display.getText().contains(" / ")
            || display.getText().contains(" % ") || display.getText().contains(" ^ ");
    }

    private void appendHistory(String line) {
        historyArea.append(line + "\n");
        historyArea.setCaretPosition(historyArea.getDocument().getLength());
    }

    private Double parseNumber(String s) {
        if (s == null || s.isEmpty()) return null;
        try { return Double.parseDouble(s); } catch (NumberFormatException ex) { return null; }
    }

    private String formatDouble(double d) {
        String s = String.valueOf(d);
        if (s.endsWith(".0")) s = s.substring(0, s.length()-2);
        return s;
    }

    private void insertOperator(char op) {
        String t = display.getText().trim();
        if (t.isEmpty()) return;
        if (hasOperatorInDisplay()) return; 
        Double n = parseNumber(t);
        if (n == null) return;
        num1 = n; operator = op;
        display.setText(formatDouble(num1) + " " + op + " ");
    }

    private void setAnsToDisplay() {
       
        String all = historyArea.getText().trim();
        if (all.isEmpty()) return;
        String[] lines = all.split("\n");
        for (int i = lines.length-1; i >= 0; i--) {
            String line = lines[i];
            int idx = line.lastIndexOf(" = ");
            if (idx != -1) {
                String res = line.substring(idx + 3).trim();
                display.setText(res);
                return;
            }
        }
    }

    
    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        
        if (cmd.matches("\\d") || cmd.equals(".")) {
            display.setText(display.getText() + cmd);
            return;
        }

        
        if (cmd.equals("(") || cmd.equals(")")) {
            display.setText(display.getText() + cmd);
            return;
        }

        
        switch (cmd) {
            case "π":
                display.setText(String.valueOf(Math.PI));
                return;
            case "√":
                unaryCompute("√");
                return;
            case "sin": case "cos": case "tan": case "log": case "ln": case "exp":
                unaryCompute(cmd);
                return;
        }

       
        switch (cmd) {
            case "C":
                resetAll(); return;
            case "CE":
                
                backspace(); return;
            case "⌫":
                backspace(); return;
            case "Theme":
                darkMode = !darkMode; applyTheme(); return;
            case "Save":
                saveHistory(); return;
            case "Load":
                loadHistory(); return;
            case "ClearHist":
                historyArea.setText(""); return;
            case "Ans":
                setAnsToDisplay(); return;
        }

        if (Arrays.asList("+","-","*","/","%","^").contains(cmd)) {
            insertOperator(cmd.charAt(0));
            return;
        }

       
        if (cmd.equals("=")) {
            computeEquals();
        }
    }

    private void unaryCompute(String fn) {
        String t = display.getText().trim();
        Double v = parseNumber(t);
        if (v == null) return;
        double out;
        try {
            switch (fn) {
                case "√":
                    if (v < 0) { JOptionPane.showMessageDialog(this, "Negative root not allowed"); return; }
                    out = Math.sqrt(v); break;
                case "sin": out = Math.sin(Math.toRadians(v)); break;
                case "cos": out = Math.cos(Math.toRadians(v)); break;
                case "tan": out = Math.tan(Math.toRadians(v)); break;
                case "log":
                    if (v <= 0) { JOptionPane.showMessageDialog(this, "log10 domain: v > 0"); return; }
                    out = Math.log10(v); break;
                case "ln":
                    if (v <= 0) { JOptionPane.showMessageDialog(this, "ln domain: v > 0"); return; }
                    out = Math.log(v); break;
                case "exp": out = Math.exp(v); break;
                default: return;
            }
            display.setText(formatDouble(out));
            appendHistory(fn + "(" + formatDouble(v) + ") = " + formatDouble(out));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void computeEquals() {
        String t = display.getText();
       
        String[] parts = t.split(" ");
        if (parts.length < 3) return;

        Double a = parseNumber(parts[0]);
        Character op = parts[1].charAt(0);
        Double b = parseNumber(parts[2]);
        if (a == null || b == null) return;

        double res;
        try {
            switch (op) {
                case '+': res = a + b; break;
                case '-': res = a - b; break;
                case '*': res = a * b; break;
                case '/':
                    if (b == 0) { JOptionPane.showMessageDialog(this, "Division by zero not allowed"); return; }
                    res = a / b; break;
                case '%': res = a % b; break;
                case '^': res = Math.pow(a, b); break;
                default: return;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            return;
        }
        String line = formatDouble(a) + " " + op + " " + formatDouble(b) + " = " + formatDouble(res);
        display.setText(String.valueOf(formatDouble(res)));
        appendHistory(line);
        num1 = null; num2 = null; operator = null; // reset for next calc
    }

    private void saveHistory() {
        try (FileWriter fw = new FileWriter("history.txt")) {
            fw.write(historyArea.getText());
            JOptionPane.showMessageDialog(this, "History saved to history.txt");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error saving history: " + ex.getMessage());
        }
    }

    private void loadHistory() {
        try (BufferedReader br = new BufferedReader(new FileReader("history.txt"))) {
            historyArea.setText("");
            String line;
            while ((line = br.readLine()) != null) {
                historyArea.append(line + "\n");
            }
            JOptionPane.showMessageDialog(this, "History loaded from history.txt");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error loading history: " + ex.getMessage());
        }
    }

    
    @Override public void keyTyped(KeyEvent e) {}
    @Override public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        char c = e.getKeyChar();

        
        if (Character.isDigit(c) || c == '.') {
            display.setText(display.getText() + c);
            return;
        }
        
        if (k == KeyEvent.VK_ENTER) { computeEquals(); return; }
        
        if (k == KeyEvent.VK_ESCAPE) { resetAll(); return; }
        
        if (k == KeyEvent.VK_DELETE) { backspace(); return; }
        
        if (k == KeyEvent.VK_BACK_SPACE) { backspace(); return; }
        
        if (c == '+' || c == '-' || c == '*' || c == '/' || c == '%' || c == '^') {
            insertOperator(c); return;
        }
    }
    @Override public void keyReleased(KeyEvent e) {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(CalculatorGUI::new);
    }
}