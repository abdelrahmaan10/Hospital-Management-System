package gui;

import database.FileDatabase;
import models.Appointment;
import models.Doctor;
import models.Patient;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class AppointmentPanel extends JPanel {

    private DefaultTableModel tableModel;
    private JTable            table;

    private JComboBox<String> cmbPatient, cmbDoctor, cmbStatus;
    private JTextField fldDate, fldTime, fldNotes;

    private String  editingId = null;
    private JButton btnSave;
    private JLabel  formTitle;
    private JTextField searchField;

    public AppointmentPanel() {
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

        JLabel title = new JLabel("📅  Appointments");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(MainWindow.CLR_TEXT);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        searchField = MainWindow.makeField(20);
        JButton btnSearch  = MainWindow.makeButton("🔍 Search", MainWindow.CLR_ACCENT2);
        JButton btnNew     = MainWindow.makeButton("+ New Appointment", MainWindow.CLR_SUCCESS);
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
        JPanel c = new JPanel(new BorderLayout(16, 0));
        c.setOpaque(false);
        c.add(buildTablePanel(), BorderLayout.CENTER);
        c.add(buildFormPanel(),  BorderLayout.EAST);
        return c;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(MainWindow.CLR_CARD);
        panel.setBorder(BorderFactory.createLineBorder(MainWindow.CLR_BORDER));

        String[] cols = {"ID", "Patient ID", "Doctor ID", "Date", "Time", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        MainWindow.styleTable(table);

        // Color rows by status
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setBackground(MainWindow.CLR_CARD);
                setForeground(MainWindow.CLR_TEXT);
                if (!sel) {
                    String status = (String) t.getValueAt(row, 5);
                    if ("Completed".equals(status))  setForeground(MainWindow.CLR_SUCCESS);
                    if ("Cancelled".equals(status))  setForeground(MainWindow.CLR_DANGER);
                    if ("Scheduled".equals(status))  setForeground(MainWindow.CLR_ACCENT);
                }
                return this;
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0)
                loadIntoForm(table.getSelectedRow());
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

        formTitle = new JLabel("New Appointment");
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

        cmbPatient = new JComboBox<>();
        cmbDoctor  = new JComboBox<>();
        cmbPatient.setFont(MainWindow.FONT_BODY);
        cmbPatient.setBackground(MainWindow.CLR_BG);
        cmbPatient.setForeground(MainWindow.CLR_TEXT);
        cmbDoctor.setFont(MainWindow.FONT_BODY);
        cmbDoctor.setBackground(MainWindow.CLR_BG);
        cmbDoctor.setForeground(MainWindow.CLR_TEXT);

        fldDate  = MainWindow.makeField(20);
        fldTime  = MainWindow.makeField(20);
        fldNotes = MainWindow.makeField(20);
        fldDate.setToolTipText("Format: YYYY-MM-DD");
        fldTime.setToolTipText("Format: HH:MM");

        cmbStatus = MainWindow.makeCombo(new String[]{
            "Scheduled", "Completed", "Cancelled"});

        addRow(fields, gbc, "Patient *",  cmbPatient);
        addRow(fields, gbc, "Doctor *",   cmbDoctor);
        addRow(fields, gbc, "Date * (YYYY-MM-DD)", fldDate);
        addRow(fields, gbc, "Time * (HH:MM)",      fldTime);
        addRow(fields, gbc, "Status",     cmbStatus);
        addRow(fields, gbc, "Notes",      fldNotes);

        btnSave = MainWindow.makeButton("💾 Save", MainWindow.CLR_SUCCESS);
        JButton btnClear = MainWindow.makeButton("✕ Clear", MainWindow.CLR_SUBTEXT);
        btnSave.addActionListener(e -> saveAppointment());
        btnClear.addActionListener(e -> clearForm());

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setOpaque(false);
        btnRow.setBorder(new EmptyBorder(16, 0, 0, 0));
        btnRow.add(btnSave); btnRow.add(btnClear);

        panel.add(formTitle, BorderLayout.NORTH);
        panel.add(fields,    BorderLayout.CENTER);
        panel.add(btnRow,    BorderLayout.SOUTH);

        populateCombos(); // fill patient/doctor dropdowns
        return panel;
    }

    /** Fills patient and doctor combo boxes from their files */
    private void populateCombos() {
        cmbPatient.removeAllItems();
        cmbDoctor.removeAllItems();

        for (String line : FileDatabase.readAllLines("patients.txt")) {
            try {
                Patient p = Patient.fromFileString(line);
                cmbPatient.addItem(p.getId() + " - " + p.getName());
            } catch (Exception ignored) {}
        }
        for (String line : FileDatabase.readAllLines("doctors.txt")) {
            try {
                Doctor d = Doctor.fromFileString(line);
                cmbDoctor.addItem(d.getId() + " - Dr. " + d.getName());
            } catch (Exception ignored) {}
        }
    }

    private void addRow(JPanel p, GridBagConstraints gbc, String lbl, JComponent f) {
        JLabel l = new JLabel(lbl);
        l.setFont(MainWindow.FONT_SMALL);
        l.setForeground(MainWindow.CLR_SUBTEXT);
        p.add(l, gbc); p.add(f, gbc);
        p.add(Box.createVerticalStrut(3), gbc);
    }

    private void loadTable(String kw) {
        tableModel.setRowCount(0);
        List<String> lines = kw.isEmpty()
            ? FileDatabase.readAllLines("appointments.txt")
            : FileDatabase.search("appointments.txt", kw);
        for (String line : lines) {
            try {
                Appointment a = Appointment.fromFileString(line);
                tableModel.addRow(new Object[]{
                    a.getId(), a.getPatientId(), a.getDoctorId(),
                    a.getDate(), a.getTime(), a.getStatus()});
            } catch (Exception ignored) {}
        }
    }

    private void loadIntoForm(int row) {
        String id   = (String) tableModel.getValueAt(row, 0);
        String line = FileDatabase.findById("appointments.txt", id);
        if (line == null) return;
        Appointment a = Appointment.fromFileString(line);
        editingId = a.getId();
        selectCombo(cmbPatient, a.getPatientId());
        selectCombo(cmbDoctor,  a.getDoctorId());
        fldDate.setText(a.getDate());
        fldTime.setText(a.getTime());
        fldNotes.setText(a.getNotes());
        cmbStatus.setSelectedItem(a.getStatus());
        formTitle.setText("✏️  Edit Appointment");
        formTitle.setForeground(MainWindow.CLR_WARNING);
        btnSave.setText("💾 Update");
        btnSave.setBackground(MainWindow.CLR_WARNING);
    }

    /** Select combo item that starts with the given ID */
    private void selectCombo(JComboBox<String> combo, String id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).startsWith(id)) {
                combo.setSelectedIndex(i); return;
            }
        }
    }

    private void saveAppointment() {
        String date  = fldDate.getText().trim();
        String time  = fldTime.getText().trim();

        if (cmbPatient.getItemCount() == 0) { error("No patients registered yet."); return; }
        if (cmbDoctor.getItemCount()  == 0) { error("No doctors registered yet.");  return; }
        if (date.isEmpty()) { error("Date is required (YYYY-MM-DD)."); return; }
        if (time.isEmpty()) { error("Time is required (HH:MM).");      return; }
        if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) { error("Date must be YYYY-MM-DD."); return; }
        if (!time.matches("\\d{2}:\\d{2}"))         { error("Time must be HH:MM.");      return; }

        String patientEntry = (String) cmbPatient.getSelectedItem();
        String doctorEntry  = (String) cmbDoctor.getSelectedItem();
        String patientId    = patientEntry.split(" - ")[0];
        String doctorId     = doctorEntry.split(" - ")[0];
        String status       = (String) cmbStatus.getSelectedItem();
        String notes        = fldNotes.getText().trim();

        if (editingId == null) {
            String id = FileDatabase.getNextId("A");
            Appointment a = new Appointment(id, patientId, doctorId,
                                            date, time, status, notes);
            FileDatabase.addRecord("appointments.txt", a.toFileString());
            success("Appointment booked! ID: " + id);
        } else {
            Appointment a = new Appointment(editingId, patientId, doctorId,
                                            date, time, status, notes);
            FileDatabase.updateRecord("appointments.txt", editingId, a.toFileString());
            success("Appointment updated!");
        }
        loadTable(""); clearForm();
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { error("Select an appointment first."); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        int ok = JOptionPane.showConfirmDialog(this,
            "Delete appointment " + id + "?", "Confirm",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            FileDatabase.deleteRecord("appointments.txt", id);
            loadTable(""); clearForm();
        }
    }

    private void clearForm() {
        editingId = null;
        fldDate.setText(""); fldTime.setText(""); fldNotes.setText("");
        cmbStatus.setSelectedIndex(0);
        populateCombos();
        formTitle.setText("New Appointment");
        formTitle.setForeground(MainWindow.CLR_ACCENT);
        btnSave.setText("💾 Save");
        btnSave.setBackground(MainWindow.CLR_SUCCESS);
        table.clearSelection();
    }

    private void error(String m)   { JOptionPane.showMessageDialog(this, m, "Error",   JOptionPane.ERROR_MESSAGE); }
    private void success(String m) { JOptionPane.showMessageDialog(this, m, "Success", JOptionPane.INFORMATION_MESSAGE); }
}