package gui;

import database.FileDatabase;
import models.Doctor;
import models.MedicalRecord;
import models.Patient;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class RecordPanel extends JPanel {

    private DefaultTableModel tableModel;
    private JTable            table;

    private JComboBox<String> cmbPatient, cmbDoctor;
    private JTextField  fldDate;
    private JTextArea   areaDiagnosis, areaTreatment, areaPrescription;

    private String  editingId = null;
    private JButton btnSave;
    private JLabel  formTitle;
    private JTextField searchField;

    public RecordPanel() {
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

        JLabel title = new JLabel("🗂️  Medical Records");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(MainWindow.CLR_TEXT);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        searchField = MainWindow.makeField(20);
        JButton btnSearch  = MainWindow.makeButton("🔍 Search", MainWindow.CLR_ACCENT2);
        JButton btnNew     = MainWindow.makeButton("+ New Record", MainWindow.CLR_SUCCESS);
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

        String[] cols = {"ID", "Patient ID", "Doctor ID", "Date", "Diagnosis"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        MainWindow.styleTable(table);

        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(90);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(250);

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

    private JTextArea makeArea() {
        JTextArea a = new JTextArea(3, 20);
        a.setFont(MainWindow.FONT_BODY);
        a.setBackground(MainWindow.CLR_BG);
        a.setForeground(MainWindow.CLR_TEXT);
        a.setCaretColor(MainWindow.CLR_ACCENT);
        a.setBorder(new EmptyBorder(6, 8, 6, 8));
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        return a;
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(MainWindow.CLR_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainWindow.CLR_BORDER),
            new EmptyBorder(20, 20, 20, 20)));
        panel.setPreferredSize(new Dimension(310, 0));

        formTitle = new JLabel("New Medical Record");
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
        cmbDoctor.setFont(MainWindow.FONT_BODY);
        cmbPatient.setBackground(MainWindow.CLR_BG);
        cmbDoctor.setBackground(MainWindow.CLR_BG);
        cmbPatient.setForeground(MainWindow.CLR_TEXT);
        cmbDoctor.setForeground(MainWindow.CLR_TEXT);

        fldDate         = MainWindow.makeField(20);
        fldDate.setToolTipText("YYYY-MM-DD");
        areaDiagnosis   = makeArea();
        areaTreatment   = makeArea();
        areaPrescription= makeArea();

        addRow(fields, gbc, "Patient *",     cmbPatient);
        addRow(fields, gbc, "Doctor *",      cmbDoctor);
        addRow(fields, gbc, "Date * (YYYY-MM-DD)", fldDate);
        addRow(fields, gbc, "Diagnosis *",
            new JScrollPane(areaDiagnosis));
        addRow(fields, gbc, "Treatment",
            new JScrollPane(areaTreatment));
        addRow(fields, gbc, "Prescription",
            new JScrollPane(areaPrescription));

        btnSave = MainWindow.makeButton("💾 Save Record", MainWindow.CLR_SUCCESS);
        JButton btnClear = MainWindow.makeButton("✕ Clear", MainWindow.CLR_SUBTEXT);
        btnSave.addActionListener(e -> saveRecord());
        btnClear.addActionListener(e -> clearForm());

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setOpaque(false);
        btnRow.setBorder(new EmptyBorder(12, 0, 0, 0));
        btnRow.add(btnSave); btnRow.add(btnClear);

        JScrollPane fieldsScroll = new JScrollPane(fields);
        fieldsScroll.setBorder(BorderFactory.createEmptyBorder());
        fieldsScroll.getViewport().setBackground(MainWindow.CLR_CARD);

        panel.add(formTitle,    BorderLayout.NORTH);
        panel.add(fieldsScroll, BorderLayout.CENTER);
        panel.add(btnRow,       BorderLayout.SOUTH);

        populateCombos();
        return panel;
    }

    private void addRow(JPanel p, GridBagConstraints gbc, String lbl, JComponent f) {
        JLabel l = new JLabel(lbl);
        l.setFont(MainWindow.FONT_SMALL);
        l.setForeground(MainWindow.CLR_SUBTEXT);
        p.add(l, gbc); p.add(f, gbc);
        p.add(Box.createVerticalStrut(2), gbc);
    }

    private void populateCombos() {
        cmbPatient.removeAllItems();
        cmbDoctor.removeAllItems();
        for (String line : FileDatabase.readAllLines("patients.txt")) {
            try { Patient p = Patient.fromFileString(line);
                  cmbPatient.addItem(p.getId() + " - " + p.getName()); }
            catch (Exception ignored) {}
        }
        for (String line : FileDatabase.readAllLines("doctors.txt")) {
            try { Doctor d = Doctor.fromFileString(line);
                  cmbDoctor.addItem(d.getId() + " - Dr. " + d.getName()); }
            catch (Exception ignored) {}
        }
    }

    private void loadTable(String kw) {
        tableModel.setRowCount(0);
        List<String> lines = kw.isEmpty()
            ? FileDatabase.readAllLines("medical_records.txt")
            : FileDatabase.search("medical_records.txt", kw);
        for (String line : lines) {
            try {
                MedicalRecord r = MedicalRecord.fromFileString(line);
                tableModel.addRow(new Object[]{
                    r.getId(), r.getPatientId(), r.getDoctorId(),
                    r.getDate(), r.getDiagnosis()});
            } catch (Exception ignored) {}
        }
    }

    private void loadIntoForm(int row) {
        String id   = (String) tableModel.getValueAt(row, 0);
        String line = FileDatabase.findById("medical_records.txt", id);
        if (line == null) return;
        MedicalRecord r = MedicalRecord.fromFileString(line);
        editingId = r.getId();
        selectCombo(cmbPatient, r.getPatientId());
        selectCombo(cmbDoctor,  r.getDoctorId());
        fldDate.setText(r.getDate());
        areaDiagnosis.setText(r.getDiagnosis());
        areaTreatment.setText(r.getTreatment());
        areaPrescription.setText(r.getPrescription());
        formTitle.setText("✏️  Edit Record");
        formTitle.setForeground(MainWindow.CLR_WARNING);
        btnSave.setText("💾 Update Record");
        btnSave.setBackground(MainWindow.CLR_WARNING);
    }

    private void selectCombo(JComboBox<String> combo, String id) {
        for (int i = 0; i < combo.getItemCount(); i++)
            if (combo.getItemAt(i).startsWith(id)) { combo.setSelectedIndex(i); return; }
    }

    private void saveRecord() {
        String date      = fldDate.getText().trim();
        String diagnosis = areaDiagnosis.getText().trim();

        if (cmbPatient.getItemCount() == 0) { error("No patients registered."); return; }
        if (cmbDoctor.getItemCount()  == 0) { error("No doctors registered.");  return; }
        if (date.isEmpty())      { error("Date is required.");      return; }
        if (diagnosis.isEmpty()) { error("Diagnosis is required."); return; }
        if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) { error("Date: YYYY-MM-DD"); return; }

        String pid  = ((String) cmbPatient.getSelectedItem()).split(" - ")[0];
        String did  = ((String) cmbDoctor.getSelectedItem()).split(" - ")[0];
        String trt  = areaTreatment.getText().trim();
        String pres = areaPrescription.getText().trim();

        // Replace newlines with a space so the file line stays single-line
        diagnosis = diagnosis.replace("|", " ").replace("\n", " ");
        trt       = trt.replace("|", " ").replace("\n", " ");
        pres      = pres.replace("|", " ").replace("\n", " ");

        if (editingId == null) {
            String id = FileDatabase.getNextId("R");
            MedicalRecord r = new MedicalRecord(id, pid, did, date, diagnosis, trt, pres);
            FileDatabase.addRecord("medical_records.txt", r.toFileString());
            success("Record saved! ID: " + id);
        } else {
            MedicalRecord r = new MedicalRecord(editingId, pid, did, date, diagnosis, trt, pres);
            FileDatabase.updateRecord("medical_records.txt", editingId, r.toFileString());
            success("Record updated!");
        }
        loadTable(""); clearForm();
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { error("Select a record first."); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        int ok = JOptionPane.showConfirmDialog(this,
            "Delete record " + id + "?", "Confirm",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            FileDatabase.deleteRecord("medical_records.txt", id);
            loadTable(""); clearForm();
        }
    }

    private void clearForm() {
        editingId = null;
        fldDate.setText("");
        areaDiagnosis.setText(""); areaTreatment.setText(""); areaPrescription.setText("");
        populateCombos();
        formTitle.setText("New Medical Record");
        formTitle.setForeground(MainWindow.CLR_ACCENT);
        btnSave.setText("💾 Save Record");
        btnSave.setBackground(MainWindow.CLR_SUCCESS);
        table.clearSelection();
    }

    private void error(String m)   { JOptionPane.showMessageDialog(this, m, "Error",   JOptionPane.ERROR_MESSAGE); }
    private void success(String m) { JOptionPane.showMessageDialog(this, m, "Success", JOptionPane.INFORMATION_MESSAGE); }
}