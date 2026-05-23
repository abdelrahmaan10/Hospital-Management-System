package gui;

import database.FileDatabase;
import models.Doctor;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class DoctorPanel extends JPanel {

    private DefaultTableModel tableModel;
    private JTable            table;

    private JTextField  fldName, fldPhone, fldEmail, fldSchedule;
    private JComboBox<String> cmbSpecialty;

    private String  editingId = null;
    private JButton btnSave;
    private JLabel  formTitle;
    private JTextField searchField;

    public DoctorPanel() {
        setLayout(new BorderLayout());
        setBackground(MainWindow.CLR_BG);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        loadTable("");
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(0, 0, 18, 0));

        JLabel title = new JLabel("👨‍⚕️  Doctor Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(MainWindow.CLR_TEXT);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        searchField = MainWindow.makeField(20);
        JButton btnSearch  = MainWindow.makeButton("🔍 Search", MainWindow.CLR_ACCENT2);
        JButton btnNew     = MainWindow.makeButton("+ New Doctor", MainWindow.CLR_SUCCESS);
        JButton btnRefresh = MainWindow.makeButton("↺ Refresh", MainWindow.CLR_SUBTEXT);

        btnSearch.addActionListener(e -> loadTable(searchField.getText().trim()));
        searchField.addActionListener(e -> loadTable(searchField.getText().trim()));
        btnNew.addActionListener(e -> clearForm());
        btnRefresh.addActionListener(e -> { searchField.setText(""); loadTable(""); });

        right.add(searchField); right.add(btnSearch);
        right.add(btnRefresh);  right.add(btnNew);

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

        String[] cols = {"ID", "Name", "Specialty", "Phone", "Email", "Schedule"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        MainWindow.styleTable(table);

        table.getColumnModel().getColumn(0).setPreferredWidth(55);
        table.getColumnModel().getColumn(1).setPreferredWidth(140);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(150);
        table.getColumnModel().getColumn(5).setPreferredWidth(130);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0)
                loadDoctorIntoForm(table.getSelectedRow());
        });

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
            countLbl.setText("  " + tableModel.getRowCount() + " records"));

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

        formTitle = new JLabel("Add New Doctor");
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

        fldName     = MainWindow.makeField(20);
        fldPhone    = MainWindow.makeField(20);
        fldEmail    = MainWindow.makeField(20);
        fldSchedule = MainWindow.makeField(20);
        cmbSpecialty = MainWindow.makeCombo(new String[]{
            "General Practitioner", "Cardiology", "Neurology",
            "Orthopedics", "Pediatrics", "Gynecology",
            "Dermatology", "Radiology", "Oncology",
            "ENT", "Ophthalmology", "Psychiatry",
            "Emergency Medicine", "Surgery", "Other"});

        addRow(fields, gbc, "Full Name *",   fldName);
        addRow(fields, gbc, "Specialty",     cmbSpecialty);
        addRow(fields, gbc, "Phone *",       fldPhone);
        addRow(fields, gbc, "Email",         fldEmail);
        addRow(fields, gbc, "Schedule",      fldSchedule);

        btnSave = MainWindow.makeButton("💾 Save Doctor", MainWindow.CLR_SUCCESS);
        JButton btnClear = MainWindow.makeButton("✕ Clear", MainWindow.CLR_SUBTEXT);
        btnSave.addActionListener(e -> saveDoctor());
        btnClear.addActionListener(e -> clearForm());

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setOpaque(false);
        btnRow.setBorder(new EmptyBorder(16, 0, 0, 0));
        btnRow.add(btnSave); btnRow.add(btnClear);

        panel.add(formTitle, BorderLayout.NORTH);
        panel.add(fields,    BorderLayout.CENTER);
        panel.add(btnRow,    BorderLayout.SOUTH);
        return panel;
    }

    private void addRow(JPanel p, GridBagConstraints gbc, String lbl, JComponent field) {
        JLabel l = new JLabel(lbl);
        l.setFont(MainWindow.FONT_SMALL);
        l.setForeground(MainWindow.CLR_SUBTEXT);
        p.add(l,     gbc);
        p.add(field, gbc);
        p.add(Box.createVerticalStrut(3), gbc);
    }

    private void loadTable(String kw) {
        tableModel.setRowCount(0);
        List<String> lines = kw.isEmpty()
            ? FileDatabase.readAllLines("doctors.txt")
            : FileDatabase.search("doctors.txt", kw);
        for (String line : lines) {
            try {
                Doctor d = Doctor.fromFileString(line);
                tableModel.addRow(new Object[]{
                    d.getId(), d.getName(), d.getSpecialty(),
                    d.getPhone(), d.getEmail(), d.getSchedule()});
            } catch (Exception ignored) {}
        }
    }

    private void loadDoctorIntoForm(int row) {
        String id   = (String) tableModel.getValueAt(row, 0);
        String line = FileDatabase.findById("doctors.txt", id);
        if (line == null) return;
        Doctor d = Doctor.fromFileString(line);
        editingId = d.getId();
        fldName.setText(d.getName());
        fldPhone.setText(d.getPhone());
        fldEmail.setText(d.getEmail());
        fldSchedule.setText(d.getSchedule());
        cmbSpecialty.setSelectedItem(d.getSpecialty());
        formTitle.setText("✏️  Edit Doctor");
        formTitle.setForeground(MainWindow.CLR_WARNING);
        btnSave.setText("💾 Update Doctor");
        btnSave.setBackground(MainWindow.CLR_WARNING);
    }

    private void saveDoctor() {
        String name  = fldName.getText().trim();
        String phone = fldPhone.getText().trim();
        if (name.isEmpty())  { error("Doctor name is required."); return; }
        if (phone.isEmpty()) { error("Phone is required.");       return; }

        String spec     = (String) cmbSpecialty.getSelectedItem();
        String email    = fldEmail.getText().trim();
        String schedule = fldSchedule.getText().trim();

        if (editingId == null) {
            String id = FileDatabase.getNextId("D");
            Doctor d  = new Doctor(id, name, spec, phone, email, schedule);
            FileDatabase.addRecord("doctors.txt", d.toFileString());
            success("Doctor added! ID: " + id);
        } else {
            Doctor d = new Doctor(editingId, name, spec, phone, email, schedule);
            FileDatabase.updateRecord("doctors.txt", editingId, d.toFileString());
            success("Doctor updated!");
        }
        loadTable(""); clearForm();
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { error("Select a doctor first."); return; }
        String id   = (String) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);
        int ok = JOptionPane.showConfirmDialog(this,
            "Delete Dr. " + name + " (" + id + ")?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            FileDatabase.deleteRecord("doctors.txt", id);
            loadTable(""); clearForm(); success("Doctor deleted.");
        }
    }

    private void clearForm() {
        editingId = null;
        fldName.setText(""); fldPhone.setText("");
        fldEmail.setText(""); fldSchedule.setText("");
        cmbSpecialty.setSelectedIndex(0);
        formTitle.setText("Add New Doctor");
        formTitle.setForeground(MainWindow.CLR_ACCENT);
        btnSave.setText("💾 Save Doctor");
        btnSave.setBackground(MainWindow.CLR_SUCCESS);
        table.clearSelection();
    }

    private void error(String msg)   { JOptionPane.showMessageDialog(this, msg, "Error",   JOptionPane.ERROR_MESSAGE); }
    private void success(String msg) { JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE); }
}