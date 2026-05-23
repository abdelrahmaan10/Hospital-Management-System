package gui;

import database.FileDatabase;
import models.Patient;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/**
 * PatientPanel — full CRUD module for Patient Management.
 *
 * Layout:
 * ┌─────────────────────────────────────────────────┐
 * │  Title + Search bar + Add button  (TOP BAR)     │
 * ├───────────────────────┬─────────────────────────┤
 * │                       │                         │
 * │   TABLE (left)        │   FORM PANEL (right)    │
 * │   lists all patients  │   add / edit patient    │
 * │                       │                         │
 * └───────────────────────┴─────────────────────────┘
 */
public class PatientPanel extends JPanel {

    // ── Table data ──────────────────────────────────
    private DefaultTableModel tableModel;
    private JTable            table;

    // ── Form fields ─────────────────────────────────
    private JTextField  fldName, fldAge, fldPhone, fldAddress;
    private JComboBox<String> cmbGender, cmbBloodType;

    // ── State ────────────────────────────────────────
    private String     editingId   = null; // null = adding new
    private JButton    btnSave;
    private JButton    btnClear;
    private JLabel     formTitle;

    // Search
    private JTextField searchField;

    // ────────────────────────────────────────────────
    // CONSTRUCTOR
    // ────────────────────────────────────────────────
    public PatientPanel() {
        setLayout(new BorderLayout());
        setBackground(MainWindow.CLR_BG);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildCenter(),    BorderLayout.CENTER);

        loadTable(""); // load all patients on start
    }

    // ────────────────────────────────────────────────
    // TOP BAR — title + search + add button
    // ────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(0, 0, 18, 0));

        // Left: title
        JLabel title = new JLabel("👤  Patient Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(MainWindow.CLR_TEXT);

        // Right: search + new button
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        searchField = MainWindow.makeField(20);
        searchField.setToolTipText("Search by name, ID, phone...");

        JButton btnSearch = MainWindow.makeButton("🔍 Search", MainWindow.CLR_ACCENT2);
        JButton btnNew    = MainWindow.makeButton("+ New Patient", MainWindow.CLR_SUCCESS);
        JButton btnRefresh= MainWindow.makeButton("↺ Refresh", MainWindow.CLR_SUBTEXT);

        // Search on button click or Enter key
        btnSearch.addActionListener(e -> loadTable(searchField.getText().trim()));
        searchField.addActionListener(e -> loadTable(searchField.getText().trim()));

        // New patient = clear form, set mode to ADD
        btnNew.addActionListener(e -> clearForm());

        // Refresh = reload all
        btnRefresh.addActionListener(e -> {
            searchField.setText("");
            loadTable("");
        });

        right.add(searchField);
        right.add(btnSearch);
        right.add(btnRefresh);
        right.add(btnNew);

        bar.add(title, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ────────────────────────────────────────────────
    // CENTER — table on left, form on right
    // ────────────────────────────────────────────────
    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setOpaque(false);

        center.add(buildTablePanel(), BorderLayout.CENTER);
        center.add(buildFormPanel(),  BorderLayout.EAST);

        return center;
    }

    // ────────────────────────────────────────────────
    // TABLE PANEL
    // ────────────────────────────────────────────────
    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(MainWindow.CLR_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainWindow.CLR_BORDER),
            new EmptyBorder(0, 0, 0, 0)
        ));

        // Column headers
        String[] columns = {"ID", "Name", "Age", "Gender", "Phone", "Blood Type"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false; // table is read-only — edit via form
            }
        };

        table = new JTable(tableModel);
        MainWindow.styleTable(table);

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(45);
        table.getColumnModel().getColumn(3).setPreferredWidth(70);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);

        // Click a row → load patient into form for editing
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) loadPatientIntoForm(row);
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBackground(MainWindow.CLR_CARD);
        scroll.getViewport().setBackground(MainWindow.CLR_CARD);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        // Bottom bar: record count + delete button
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setBackground(MainWindow.CLR_SIDEBAR);
        bottomBar.setBorder(new EmptyBorder(8, 12, 8, 12));

        JLabel countLabel = new JLabel();
        countLabel.setFont(MainWindow.FONT_SMALL);
        countLabel.setForeground(MainWindow.CLR_SUBTEXT);

        JButton btnDelete = MainWindow.makeButton("🗑 Delete Selected", MainWindow.CLR_DANGER);
        btnDelete.addActionListener(e -> deleteSelected(countLabel));

        bottomBar.add(countLabel,  BorderLayout.WEST);
        bottomBar.add(btnDelete,   BorderLayout.EAST);

        panel.add(scroll,    BorderLayout.CENTER);
        panel.add(bottomBar, BorderLayout.SOUTH);

        // Update count whenever table changes
        tableModel.addTableModelListener(e2 ->
            countLabel.setText("  " + tableModel.getRowCount() + " records"));

        return panel;
    }

    // ────────────────────────────────────────────────
    // FORM PANEL (right side)
    // ────────────────────────────────────────────────
    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(MainWindow.CLR_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainWindow.CLR_BORDER),
            new EmptyBorder(20, 20, 20, 20)
        ));
        panel.setPreferredSize(new Dimension(280, 0));

        // Form title
        formTitle = new JLabel("Add New Patient");
        formTitle.setFont(MainWindow.FONT_HEADER);
        formTitle.setForeground(MainWindow.CLR_ACCENT);
        formTitle.setBorder(new EmptyBorder(0, 0, 16, 0));

        // Fields
        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill      = GridBagConstraints.HORIZONTAL;
        gbc.insets    = new Insets(5, 0, 5, 0);
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx   = 1.0;

        fldName     = MainWindow.makeField(20);
        fldAge      = MainWindow.makeField(20);
        fldPhone    = MainWindow.makeField(20);
        fldAddress  = MainWindow.makeField(20);

        cmbGender    = MainWindow.makeCombo(new String[]{
            "Male", "Female", "Other"});
        cmbBloodType = MainWindow.makeCombo(new String[]{
            "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-", "Unknown"});

        // Add label + field rows
        addFormRow(fields, gbc, "Full Name *",   fldName);
        addFormRow(fields, gbc, "Age *",         fldAge);
        addFormRow(fields, gbc, "Gender",        cmbGender);
        addFormRow(fields, gbc, "Phone *",       fldPhone);
        addFormRow(fields, gbc, "Blood Type",    cmbBloodType);
        addFormRow(fields, gbc, "Address",       fldAddress);

        // Buttons
        btnSave  = MainWindow.makeButton("💾 Save Patient", MainWindow.CLR_SUCCESS);
        btnClear = MainWindow.makeButton("✕ Clear",         MainWindow.CLR_SUBTEXT);

        btnSave.addActionListener(e  -> savePatient());
        btnClear.addActionListener(e -> clearForm());

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setOpaque(false);
        btnRow.setBorder(new EmptyBorder(16, 0, 0, 0));
        btnRow.add(btnSave);
        btnRow.add(btnClear);

        // Required note
        JLabel note = new JLabel("* Required fields");
        note.setFont(MainWindow.FONT_SMALL);
        note.setForeground(MainWindow.CLR_SUBTEXT);
        note.setBorder(new EmptyBorder(10, 0, 0, 0));

        panel.add(formTitle, BorderLayout.NORTH);
        panel.add(fields,    BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(btnRow, BorderLayout.NORTH);
        bottom.add(note,   BorderLayout.SOUTH);
        panel.add(bottom,  BorderLayout.SOUTH);

        return panel;
    }

    /** Helper — adds a label + component row to the form grid */
    private void addFormRow(JPanel panel, GridBagConstraints gbc,
                            String labelText, JComponent field) {
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(MainWindow.FONT_SMALL);
        lbl.setForeground(MainWindow.CLR_TEXT);

        gbc.gridwidth = 1;
        panel.add(lbl, gbc);
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        panel.add(field, gbc);
    }

    // ────────────────────────────────────────────────
    // CRUD METHODS
    // ────────────────────────────────────────────────

    /** Loads patients into the table, optionally filtering by search term */
    private void loadTable(String search) {
        tableModel.setRowCount(0); // clear table

        List<String> lines;
        if (search.trim().isEmpty()) {
            lines = FileDatabase.readAllLines("patients.txt");
        } else {
            lines = FileDatabase.search("patients.txt", search);
        }

        for (String line : lines) {
            String[] parts = line.split("\\|");
            if (parts.length >= 7) {
                tableModel.addRow(new Object[]{
                    parts[0], // ID
                    parts[1], // Name
                    parts[2], // Age
                    parts[3], // Gender
                    parts[4], // Phone
                    parts[5]  // Blood Type
                });
            }
        }
    }

    /** Loads a patient from the selected table row into the form for editing */
    private void loadPatientIntoForm(int row) {
        String id = (String) tableModel.getValueAt(row, 0);
        String line = FileDatabase.findById("patients.txt", id);
        if (line == null) return;

        String[] parts = line.split("\\|");
        if (parts.length < 7) return;

        editingId = id;
        formTitle.setText("Edit Patient: " + parts[1]);

        fldName.setText(parts[1]);
        fldAge.setText(parts[2]);
        cmbGender.setSelectedItem(parts[3]);
        fldPhone.setText(parts[4]);
        cmbBloodType.setSelectedItem(parts[5]);
        fldAddress.setText(parts[6]);
    }

    /** Deletes the selected patient from table and file */
    private void deleteSelected(JLabel countLabel) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a patient to delete.");
            return;
        }

        String id = (String) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete patient '" + name + "' (ID: " + id + ")?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean deleted = FileDatabase.deleteRecord("patients.txt", id);
            if (deleted) {
                tableModel.removeRow(row);
                countLabel.setText("  " + tableModel.getRowCount() + " records");
                JOptionPane.showMessageDialog(this, "Patient deleted successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Error deleting patient.");
            }
        }
    }

    /** Saves the patient (add new or update existing) */
    private void savePatient() {
        // Validate required fields
        String name = fldName.getText().trim();
        String ageStr = fldAge.getText().trim();
        String phone = fldPhone.getText().trim();

        if (name.isEmpty() || ageStr.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields (*).");
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Age must be a valid number.");
            return;
        }

        String gender = (String) cmbGender.getSelectedItem();
        String bloodType = (String) cmbBloodType.getSelectedItem();
        String address = fldAddress.getText().trim();

        Patient patient = new Patient("", name, age, gender, phone, bloodType, address);

        if (editingId == null) {
            // Add new
            String newId = FileDatabase.getNextId("P");
            patient = new Patient(newId, name, age, gender, phone, bloodType, address);
            FileDatabase.addRecord("patients.txt", patient.toFileString());
            JOptionPane.showMessageDialog(this, "Patient added successfully. ID: " + newId);
        } else {
            // Update existing
            patient = new Patient(editingId, name, age, gender, phone, bloodType, address);
            boolean updated = FileDatabase.updateRecord("patients.txt", editingId, patient.toFileString());
            if (updated) {
                JOptionPane.showMessageDialog(this, "Patient updated successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Error updating patient.");
                return;
            }
        }

        loadTable(""); // refresh table
        clearForm();
    }

    /** Clears the form for adding a new patient */
    private void clearForm() {
        editingId = null;
        formTitle.setText("Add New Patient");

        fldName.setText("");
        fldAge.setText("");
        cmbGender.setSelectedIndex(0);
        fldPhone.setText("");
        cmbBloodType.setSelectedIndex(0);
        fldAddress.setText("");
    }
}