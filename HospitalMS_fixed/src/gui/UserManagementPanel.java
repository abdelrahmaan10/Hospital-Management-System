package gui;

import database.FileDatabase;
import models.Doctor;
import models.Patient;
import models.User;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * UserManagementPanel — Admin panel to create/delete login accounts.
 * Links users to Doctors or Patients by ID.
 */
public class UserManagementPanel extends JPanel {

    private DefaultTableModel tableModel;
    private JTable            table;

    private JTextField        fldUsername, fldPassword;
    private JComboBox<String> cmbRole, cmbLinked;
    private JLabel            lblLinked;

    public UserManagementPanel() {
        setLayout(new BorderLayout());
        setBackground(MainWindow.CLR_BG);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        add(buildTopBar(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        loadTable();
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(0, 0, 18, 0));

        JLabel title = new JLabel("🔐  User Account Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(MainWindow.CLR_TEXT);

        JButton btnRefresh = MainWindow.makeButton("↺ Refresh", MainWindow.CLR_SUBTEXT);
        btnRefresh.addActionListener(e -> loadTable());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(btnRefresh);

        bar.add(title, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setOpaque(false);
        center.add(buildTablePanel(), BorderLayout.CENTER);
        center.add(buildFormPanel(),  BorderLayout.EAST);
        return center;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(MainWindow.CLR_CARD);
        panel.setBorder(BorderFactory.createLineBorder(MainWindow.CLR_BORDER));

        String[] cols = {"Username", "Role", "Linked ID"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        MainWindow.styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(MainWindow.CLR_CARD);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(MainWindow.CLR_SIDEBAR);
        bottom.setBorder(new EmptyBorder(8, 12, 8, 12));

        JLabel countLbl = new JLabel();
        countLbl.setFont(MainWindow.FONT_SMALL);
        countLbl.setForeground(MainWindow.CLR_SUBTEXT);
        tableModel.addTableModelListener(e ->
            countLbl.setText("  " + tableModel.getRowCount() + " users"));

        JButton btnDel = MainWindow.makeButton("🗑 Delete Selected", MainWindow.CLR_DANGER);
        btnDel.addActionListener(e -> deleteSelected());

        bottom.add(countLbl, BorderLayout.WEST);
        bottom.add(btnDel,   BorderLayout.EAST);

        panel.add(scroll,  BorderLayout.CENTER);
        panel.add(bottom,  BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(MainWindow.CLR_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainWindow.CLR_BORDER),
            new EmptyBorder(20, 20, 20, 20)));
        panel.setPreferredSize(new Dimension(290, 0));

        JLabel formTitle = new JLabel("Create Account");
        formTitle.setFont(MainWindow.FONT_HEADER);
        formTitle.setForeground(MainWindow.CLR_ACCENT);
        formTitle.setBorder(new EmptyBorder(0, 0, 16, 0));

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx = 1.0;

        fldUsername = MainWindow.makeField(20);
        fldPassword = MainWindow.makeField(20);
        fldPassword.setText("pass123");

        cmbRole = MainWindow.makeCombo(new String[]{"ADMIN", "DOCTOR", "PATIENT"});
        cmbLinked = new JComboBox<>();
        cmbLinked.setFont(MainWindow.FONT_BODY);
        cmbLinked.setBackground(MainWindow.CLR_BG);
        cmbLinked.setForeground(MainWindow.CLR_TEXT);

        lblLinked = new JLabel("Linked ID");
        lblLinked.setFont(MainWindow.FONT_SMALL);
        lblLinked.setForeground(MainWindow.CLR_SUBTEXT);

        cmbRole.addActionListener(e -> refreshLinkedCombo());
        refreshLinkedCombo();

        addRow(fields, gbc, "Username *",  fldUsername);
        addRow(fields, gbc, "Password *",  fldPassword);
        addRow(fields, gbc, "Role *",      cmbRole);
        fields.add(lblLinked, gbc);
        fields.add(cmbLinked, gbc);

        JButton btnSave = MainWindow.makeButton("💾 Create User", MainWindow.CLR_SUCCESS);
        JButton btnClear = MainWindow.makeButton("✕ Clear", MainWindow.CLR_SUBTEXT);
        btnSave.addActionListener(e  -> saveUser());
        btnClear.addActionListener(e -> clearForm());

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setOpaque(false);
        btnRow.setBorder(new EmptyBorder(16, 0, 0, 0));
        btnRow.add(btnSave); btnRow.add(btnClear);

        // Info note
        JLabel note = new JLabel("<html><div style='color:#64748B;font-size:11px'>" +
            "Tip: For doctors/patients, the linked ID connects the account " +
            "to their profile so they only see their own data.</div></html>");
        note.setBorder(new EmptyBorder(12, 0, 0, 0));

        panel.add(formTitle, BorderLayout.NORTH);
        panel.add(fields,    BorderLayout.CENTER);
        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(btnRow, BorderLayout.NORTH);
        south.add(note,   BorderLayout.SOUTH);
        panel.add(south,     BorderLayout.SOUTH);
        return panel;
    }

    private void refreshLinkedCombo() {
        cmbLinked.removeAllItems();
        String role = (String) cmbRole.getSelectedItem();
        if ("DOCTOR".equals(role)) {
            lblLinked.setText("Link to Doctor");
            List<String> lines = FileDatabase.readAllLines("doctors.txt");
            cmbLinked.addItem("(none)");
            for (String line : lines) {
                try {
                    Doctor d = Doctor.fromFileString(line);
                    cmbLinked.addItem(d.getId() + " - Dr. " + d.getName());
                } catch (Exception ignored) {}
            }
        } else if ("PATIENT".equals(role)) {
            lblLinked.setText("Link to Patient");
            List<String> lines = FileDatabase.readAllLines("patients.txt");
            cmbLinked.addItem("(none)");
            for (String line : lines) {
                try {
                    Patient p = Patient.fromFileString(line);
                    cmbLinked.addItem(p.getId() + " - " + p.getName());
                } catch (Exception ignored) {}
            }
        } else {
            lblLinked.setText("Linked ID (N/A for Admin)");
            cmbLinked.addItem("N/A");
        }
    }

    private void addRow(JPanel p, GridBagConstraints gbc, String lbl, JComponent field) {
        JLabel l = new JLabel(lbl);
        l.setFont(MainWindow.FONT_SMALL);
        l.setForeground(MainWindow.CLR_SUBTEXT);
        p.add(l,     gbc);
        p.add(field, gbc);
        p.add(Box.createVerticalStrut(3), gbc);
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        List<String> lines = FileDatabase.readAllLines("users.txt");
        for (String line : lines) {
            try {
                User u = User.fromFileString(line);
                tableModel.addRow(new Object[]{u.getUsername(), u.getRole().name(), u.getLinkedId()});
            } catch (Exception ignored) {}
        }
    }

    private void saveUser() {
        String username = fldUsername.getText().trim();
        String password = fldPassword.getText().trim();
        if (username.isEmpty()) { error("Username is required."); return; }
        if (password.isEmpty()) { error("Password is required."); return; }

        // Check duplicate
        List<String> lines = FileDatabase.readAllLines("users.txt");
        for (String line : lines) {
            try {
                User u = User.fromFileString(line);
                if (u.getUsername().equals(username)) {
                    error("Username '" + username + "' already exists.");
                    return;
                }
            } catch (Exception ignored) {}
        }

        String roleStr  = (String) cmbRole.getSelectedItem();
        User.Role role  = User.Role.valueOf(roleStr);
        String linked   = "";
        String sel      = (String) cmbLinked.getSelectedItem();
        if (sel != null && !sel.equals("(none)") && !sel.equals("N/A")) {
            linked = sel.split(" - ")[0].trim();
        }

        User newUser = new User(username, password, role, linked);
        FileDatabase.addRecord("users.txt", newUser.toFileString());
        success("Account created: " + username + " (" + roleStr + ")");
        loadTable();
        clearForm();
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { error("Select a user first."); return; }
        String username = (String) tableModel.getValueAt(row, 0);
        if ("admin".equals(username)) { error("Cannot delete the default admin account."); return; }
        int ok = JOptionPane.showConfirmDialog(this,
            "Delete user '" + username + "'?",
            "Confirm", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            // Delete by username (first field)
            List<String> lines = FileDatabase.readAllLines("users.txt");
            List<String> updated = new java.util.ArrayList<>();
            for (String line : lines) {
                if (!line.startsWith(username + "|")) updated.add(line);
            }
            FileDatabase.writeAllLines("users.txt", updated);
            loadTable();
            success("User deleted.");
        }
    }

    private void clearForm() {
        fldUsername.setText("");
        fldPassword.setText("pass123");
        cmbRole.setSelectedIndex(0);
        refreshLinkedCombo();
    }

    private void error(String msg)   { JOptionPane.showMessageDialog(this, msg, "Error",   JOptionPane.ERROR_MESSAGE); }
    private void success(String msg) { JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE); }
}
