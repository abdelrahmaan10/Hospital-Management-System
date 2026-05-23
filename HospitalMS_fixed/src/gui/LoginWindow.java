package gui;

import database.FileDatabase;
import database.SessionManager;
import models.User;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class LoginWindow extends JFrame {

    private JTextField     fldUsername;
    private JPasswordField fldPassword;
    private JLabel         lblError;

    public LoginWindow() {
        setTitle("MediCore HMS — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 560);
        setResizable(false);
        setLocationRelativeTo(null);
        getContentPane().setBackground(MainWindow.CLR_BG);
        setLayout(new GridBagLayout());
        add(buildCard());
    }

    private JPanel buildCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(MainWindow.CLR_CARD);
        card.setBorder(new EmptyBorder(40, 50, 40, 50));

        JLabel icon = new JLabel("🏥", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("MediCore HMS");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(MainWindow.CLR_ACCENT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Sign in to your account");
        sub.setFont(MainWindow.FONT_BODY);
        sub.setForeground(MainWindow.CLR_SUBTEXT);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.insets = new Insets(4, 0, 4, 0);

        fldUsername = MainWindow.makeField(20);
        fldUsername.setPreferredSize(new Dimension(0, 38));

        fldPassword = new JPasswordField();
        fldPassword.setFont(MainWindow.FONT_BODY);
        fldPassword.setBackground(MainWindow.CLR_BG);
        fldPassword.setForeground(MainWindow.CLR_TEXT);
        fldPassword.setCaretColor(MainWindow.CLR_ACCENT);
        fldPassword.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainWindow.CLR_BORDER),
            new EmptyBorder(8, 10, 8, 10)));
        fldPassword.setPreferredSize(new Dimension(0, 38));

        addFormRow(form, gbc, "Username", fldUsername);
        addFormRow(form, gbc, "Password", fldPassword);

        lblError = new JLabel(" ");
        lblError.setFont(MainWindow.FONT_SMALL);
        lblError.setForeground(MainWindow.CLR_DANGER);
        lblError.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnLogin = MainWindow.makeButton("Sign In", MainWindow.CLR_ACCENT);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> doLogin());

        fldPassword.addActionListener(e -> doLogin());
        fldUsername.addActionListener(e -> fldPassword.requestFocus());

        JPanel hint = new JPanel(new GridLayout(4, 1, 0, 2));
        hint.setBackground(MainWindow.CLR_BG);
        hint.setBorder(new EmptyBorder(10, 12, 10, 12));
        addHint(hint, "Default Admin: admin / admin123");
        addHint(hint, "Doctor: username = doctor ID (e.g. D001)");
        addHint(hint, "Patient: username = patient ID (e.g. P001)");
        addHint(hint, "Default password for new accounts: pass123");

        card.add(icon);
        card.add(Box.createVerticalStrut(8));
        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(28));
        card.add(form);
        card.add(Box.createVerticalStrut(6));
        card.add(lblError);
        card.add(Box.createVerticalStrut(10));
        card.add(btnLogin);
        card.add(Box.createVerticalStrut(18));
        card.add(hint);
        return card;
    }

    private void addHint(JPanel p, String text) {
        JLabel l = new JLabel("  " + text);
        l.setFont(MainWindow.FONT_SMALL);
        l.setForeground(MainWindow.CLR_SUBTEXT);
        p.add(l);
    }

    private void addFormRow(JPanel p, GridBagConstraints gbc, String label, JComponent field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(MainWindow.FONT_BODY);
        lbl.setForeground(MainWindow.CLR_SUBTEXT);
        p.add(lbl,   gbc);
        p.add(field, gbc);
        p.add(Box.createVerticalStrut(4), gbc);
    }

    private void doLogin() {
        String username = fldUsername.getText().trim();
        String password = new String(fldPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText("Please enter username and password.");
            return;
        }

        List<String> lines = FileDatabase.readAllLines("users.txt");
        User found = null;
        for (String line : lines) {
            try {
                User u = User.fromFileString(line);
                if (u.getUsername().equals(username) && u.checkPassword(password)) {
                    found = u; break;
                }
            } catch (Exception ignored) {}
        }

        if (found == null) {
            lblError.setText("Invalid username or password.");
            fldPassword.setText("");
            return;
        }

        SessionManager.login(found);
        dispose();
        SwingUtilities.invokeLater(() -> new MainWindow().setVisible(true));
    }
}
