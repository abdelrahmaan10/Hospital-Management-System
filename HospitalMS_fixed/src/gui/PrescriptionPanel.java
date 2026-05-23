package gui;

import database.FileDatabase;
import database.SessionManager;
import models.Doctor;
import models.Patient;
import models.Prescription;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * PrescriptionPanel — Doctors write prescriptions, Patients view theirs.
 * Admins see everything.
 */
public class PrescriptionPanel extends JPanel {

    private DefaultTableModel tableModel;
    private JTable            table;

    private JComboBox<String> cmbPatient, cmbDoctor;
    private JTextField  fldDate, fldMedicine, fldDosage, fldDuration;
    private JTextArea   areaInstructions;

    private String  editingId = null;
    private JButton btnSave;
    private JLabel  formTitle;
    private JTextField searchField;

    public PrescriptionPanel() {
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

        JLabel title = new JLabel("💊  Prescription Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(MainWindow.CLR_TEXT);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        searchField = MainWindow.makeField(20);
        JButton btnSearch  = MainWindow.makeButton("🔍 Search", MainWindow.CLR_ACCENT2);
        JButton btnNew     = MainWindow.makeButton("+ New Rx", MainWindow.CLR_SUCCESS);
        JButton btnRefresh = MainWindow.makeButton("↺ Refresh", MainWindow.CLR_SUBTEXT);

        btnSearch.addActionListener(e  -> loadTable(searchField.getText().trim()));
        searchField.addActionListener(e -> loadTable(searchField.getText().trim()));
        btnNew.addActionListener(e     -> clearForm());
        btnRefresh.addActionListener(e -> { searchField.setText(""); loadTable(""); });

        right.add(searchField); right.add(btnSearch);
        right.add(btnRefresh);

        // Only doctors and admins can add prescriptions
        if (!SessionManager.isPatient()) right.add(btnNew);

        bar.add(title, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setOpaque(false);
        center.add(buildTablePanel(), BorderLayout.CENTER);
        if (!SessionManager.isPatient()) {
            center.add(buildFormPanel(), BorderLayout.EAST);
        }
        return center;
    }

    // ── TABLE ───────────────────────────────────────
    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(MainWindow.CLR_CARD);
        panel.setBorder(BorderFactory.createLineBorder(MainWindow.CLR_BORDER));

        String[] cols = {"ID", "Patient", "Doctor", "Date", "Medicine", "Dosage", "Duration"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        MainWindow.styleTable(table);

        table.getColumnModel().getColumn(0).setPreferredWidth(55);
        table.getColumnModel().getColumn(1).setPreferredWidth(130);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(140);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);
        table.getColumnModel().getColumn(6).setPreferredWidth(90);

        if (!SessionManager.isPatient()) {
            table.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0)
                    loadRxIntoForm(table.getSelectedRow());
            });
        }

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
            countLbl.setText("  " + tableModel.getRowCount() + " prescriptions"));

        bottom.add(countLbl, BorderLayout.WEST);

        if (!SessionManager.isPatient()) {
            JButton btnDel = MainWindow.makeButton("🗑 Delete", MainWindow.CLR_DANGER);
            btnDel.addActionListener(e -> deleteSelected());
            bottom.add(btnDel, BorderLayout.EAST);
        }

        panel.add(scroll,  BorderLayout.CENTER);
        panel.add(bottom,  BorderLayout.SOUTH);
        return panel;
    }

    // ── FORM ────────────────────────────────────────
    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(MainWindow.CLR_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainWindow.CLR_BORDER),
            new EmptyBorder(20, 20, 20, 20)));
        panel.setPreferredSize(new Dimension(300, 0));

        formTitle = new JLabel("New Prescription");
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

        // Patient combo
        cmbPatient = buildPatientCombo();

        // Doctor combo — doctors only see themselves
        cmbDoctor = buildDoctorCombo();

        fldDate         = MainWindow.makeField(20);
        fldDate.setText(LocalDate.now().toString());
        fldMedicine     = MainWindow.makeField(20);
        fldDosage       = MainWindow.makeField(20);
        fldDuration     = MainWindow.makeField(20);
        areaInstructions = new JTextArea(3, 20);
        areaInstructions.setBackground(MainWindow.CLR_BG);
        areaInstructions.setForeground(MainWindow.CLR_TEXT);
        areaInstructions.setCaretColor(MainWindow.CLR_ACCENT);
        areaInstructions.setFont(MainWindow.FONT_BODY);
        areaInstructions.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainWindow.CLR_BORDER),
            new EmptyBorder(6, 8, 6, 8)));
        areaInstructions.setLineWrap(true);

        addRow(fields, gbc, "Patient *",      cmbPatient);
        addRow(fields, gbc, "Doctor *",       cmbDoctor);
        addRow(fields, gbc, "Date *",         fldDate);
        addRow(fields, gbc, "Medicine *",     fldMedicine);
        addRow(fields, gbc, "Dosage *",       fldDosage);
        addRow(fields, gbc, "Duration",       fldDuration);
        addRow(fields, gbc, "Instructions",   new JScrollPane(areaInstructions));

        btnSave = MainWindow.makeButton("💊 Save Prescription", MainWindow.CLR_SUCCESS);
        JButton btnClear = MainWindow.makeButton("✕ Clear", MainWindow.CLR_SUBTEXT);
        btnSave.addActionListener(e  -> saveRx());
        btnClear.addActionListener(e -> clearForm());

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setOpaque(false);
        btnRow.setBorder(new EmptyBorder(16, 0, 0, 0));
        btnRow.add(btnSave); btnRow.add(btnClear);

        JScrollPane scroll = new JScrollPane(fields);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);

        panel.add(formTitle, BorderLayout.NORTH);
        panel.add(fields,    BorderLayout.CENTER);
        panel.add(btnRow,    BorderLayout.SOUTH);
        return panel;
    }

    private JComboBox<String> buildPatientCombo() {
        JComboBox<String> cmb = new JComboBox<>();
        cmb.setFont(MainWindow.FONT_BODY);
        cmb.setBackground(MainWindow.CLR_BG);
        cmb.setForeground(MainWindow.CLR_TEXT);
        List<String> lines = FileDatabase.readAllLines("patients.txt");
        for (String line : lines) {
            try {
                Patient p = Patient.fromFileString(line);
                cmb.addItem(p.getId() + " - " + p.getName());
            } catch (Exception ignored) {}
        }
        return cmb;
    }

    private JComboBox<String> buildDoctorCombo() {
        JComboBox<String> cmb = new JComboBox<>();
        cmb.setFont(MainWindow.FONT_BODY);
        cmb.setBackground(MainWindow.CLR_BG);
        cmb.setForeground(MainWindow.CLR_TEXT);
        List<String> lines = FileDatabase.readAllLines("doctors.txt");
        for (String line : lines) {
            try {
                Doctor d = Doctor.fromFileString(line);
                // Doctors only see themselves
                if (SessionManager.isDoctor() && !d.getId().equals(SessionManager.linkedId())) continue;
                cmb.addItem(d.getId() + " - Dr. " + d.getName());
            } catch (Exception ignored) {}
        }
        return cmb;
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
            ? FileDatabase.readAllLines("prescriptions.txt")
            : FileDatabase.search("prescriptions.txt", kw);
        for (String line : lines) {
            try {
                Prescription rx = Prescription.fromFileString(line);
                // Patient sees only their own
                if (SessionManager.isPatient() && !rx.getPatientId().equals(SessionManager.linkedId())) continue;
                // Doctor sees only their own patients
                if (SessionManager.isDoctor() && !rx.getDoctorId().equals(SessionManager.linkedId())) continue;

                String patientName = getPatientName(rx.getPatientId());
                String doctorName  = getDoctorName(rx.getDoctorId());
                tableModel.addRow(new Object[]{
                    rx.getId(), patientName, doctorName, rx.getDate(),
                    rx.getMedicine(), rx.getDosage(), rx.getDuration()
                });
            } catch (Exception ignored) {}
        }
    }

    private String getPatientName(String pid) {
        String line = FileDatabase.findById("patients.txt", pid);
        if (line == null) return pid;
        try { return Patient.fromFileString(line).getName(); } catch (Exception e) { return pid; }
    }

    private String getDoctorName(String did) {
        String line = FileDatabase.findById("doctors.txt", did);
        if (line == null) return did;
        try { return "Dr. " + Doctor.fromFileString(line).getName(); } catch (Exception e) { return did; }
    }

    private String extractId(JComboBox<String> cmb) {
        String s = (String) cmb.getSelectedItem();
        if (s == null) return "";
        return s.split(" - ")[0].trim();
    }

    private void saveRx() {
        String medicine = fldMedicine.getText().trim();
        String dosage   = fldDosage.getText().trim();
        String date     = fldDate.getText().trim();
        if (medicine.isEmpty()) { error("Medicine name is required."); return; }
        if (dosage.isEmpty())   { error("Dosage is required."); return; }
        if (date.isEmpty())     { error("Date is required."); return; }

        String patientId = extractId(cmbPatient);
        String doctorId  = extractId(cmbDoctor);
        if (patientId.isEmpty()) { error("Select a patient."); return; }
        if (doctorId.isEmpty())  { error("Select a doctor."); return; }

        String duration     = fldDuration.getText().trim();
        String instructions = areaInstructions.getText().trim().replace("|", ";");

        if (editingId == null) {
            String id = FileDatabase.getNextId("RX");
            Prescription rx = new Prescription(id, patientId, doctorId, date,
                medicine, dosage, duration, instructions);
            FileDatabase.addRecord("prescriptions.txt", rx.toFileString());
            success("Prescription saved! ID: " + id);
        } else {
            Prescription rx = new Prescription(editingId, patientId, doctorId, date,
                medicine, dosage, duration, instructions);
            FileDatabase.updateRecord("prescriptions.txt", editingId, rx.toFileString());
            success("Prescription updated!");
        }
        loadTable(""); clearForm();
    }

    private void loadRxIntoForm(int row) {
        String id   = (String) tableModel.getValueAt(row, 0);
        String line = FileDatabase.findById("prescriptions.txt", id);
        if (line == null) return;
        Prescription rx = Prescription.fromFileString(line);

        editingId = rx.getId();
        fldDate.setText(rx.getDate());
        fldMedicine.setText(rx.getMedicine());
        fldDosage.setText(rx.getDosage());
        fldDuration.setText(rx.getDuration());
        areaInstructions.setText(rx.getInstructions());

        selectComboById(cmbPatient, rx.getPatientId());
        selectComboById(cmbDoctor, rx.getDoctorId());

        formTitle.setText("✏️  Edit Prescription");
        formTitle.setForeground(MainWindow.CLR_WARNING);
        btnSave.setText("💾 Update Rx");
        btnSave.setBackground(MainWindow.CLR_WARNING);
    }

    private void selectComboById(JComboBox<String> cmb, String id) {
        for (int i = 0; i < cmb.getItemCount(); i++) {
            String item = (String) cmb.getItemAt(i);
            if (item.startsWith(id + " - ") || item.equals(id)) {
                cmb.setSelectedIndex(i);
                return;
            }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { error("Select a prescription first."); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        int ok = JOptionPane.showConfirmDialog(this,
            "Delete prescription " + id + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            FileDatabase.deleteRecord("prescriptions.txt", id);
            loadTable(""); clearForm(); success("Deleted.");
        }
    }

    private void clearForm() {
        editingId = null;
        fldDate.setText(LocalDate.now().toString());
        fldMedicine.setText(""); fldDosage.setText("");
        fldDuration.setText(""); areaInstructions.setText("");
        if (cmbPatient.getItemCount() > 0) cmbPatient.setSelectedIndex(0);
        if (cmbDoctor.getItemCount()  > 0) cmbDoctor.setSelectedIndex(0);
        if (formTitle != null) {
            formTitle.setText("New Prescription");
            formTitle.setForeground(MainWindow.CLR_ACCENT);
        }
        if (btnSave != null) {
            btnSave.setText("💊 Save Prescription");
            btnSave.setBackground(MainWindow.CLR_SUCCESS);
        }
        table.clearSelection();
    }

    private void error(String msg)   { JOptionPane.showMessageDialog(this, msg, "Error",   JOptionPane.ERROR_MESSAGE); }
    private void success(String msg) { JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE); }
}
