package gui;

import database.FileDatabase;
import models.Bill;
import models.Patient;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class BillingPanel extends JPanel {

    private DefaultTableModel tableModel;
    private JTable            table;

    private JComboBox<String> cmbPatient, cmbStatus;
    private JTextField fldDate, fldTotal, fldPaid;

    private String  editingId = null;
    private JButton btnSave;
    private JLabel  formTitle;
    private JLabel  balanceLbl;
    private JTextField searchField;

    public BillingPanel() {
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

        JLabel title = new JLabel("💳  Billing & Invoices");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(MainWindow.CLR_TEXT);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        searchField = MainWindow.makeField(20);
        JButton btnSearch  = MainWindow.makeButton("🔍 Search", MainWindow.CLR_ACCENT2);
        JButton btnNew     = MainWindow.makeButton("+ New Bill", MainWindow.CLR_SUCCESS);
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

        String[] cols = {"ID", "Patient ID", "Date", "Total", "Paid", "Balance", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        MainWindow.styleTable(table);

        // Color rows by payment status
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setBackground(MainWindow.CLR_CARD);
                setForeground(MainWindow.CLR_TEXT);
                if (!sel) {
                    String st = (String) t.getValueAt(row, 6);
                    if ("Paid".equals(st))    setForeground(MainWindow.CLR_SUCCESS);
                    if ("Unpaid".equals(st))  setForeground(MainWindow.CLR_DANGER);
                    if ("Partial".equals(st)) setForeground(MainWindow.CLR_WARNING);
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

        // Summary bar at bottom
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(MainWindow.CLR_SIDEBAR);
        bottom.setBorder(new EmptyBorder(8, 12, 8, 12));

        JLabel countLbl = new JLabel();
        countLbl.setFont(MainWindow.FONT_SMALL);
        countLbl.setForeground(MainWindow.CLR_SUBTEXT);
        tableModel.addTableModelListener(e -> updateSummary(countLbl));

        JButton btnDel = MainWindow.makeButton("🗑 Delete Selected", MainWindow.CLR_DANGER);
        btnDel.addActionListener(e -> deleteSelected());

        bottom.add(countLbl, BorderLayout.WEST);
        bottom.add(btnDel,   BorderLayout.EAST);
        panel.add(scroll,  BorderLayout.CENTER);
        panel.add(bottom,  BorderLayout.SOUTH);
        return panel;
    }

    private void updateSummary(JLabel lbl) {
        double totalRevenue = 0, totalPaid = 0;
        List<String> lines = FileDatabase.readAllLines("bills.txt");
        for (String line : lines) {
            try {
                Bill b = Bill.fromFileString(line);
                totalRevenue += b.getTotalAmount();
                totalPaid    += b.getPaidAmount();
            } catch (Exception ignored) {}
        }
        lbl.setText(String.format(
            "  %d bills  |  Total: $%.2f  |  Collected: $%.2f  |  Outstanding: $%.2f",
            tableModel.getRowCount(), totalRevenue, totalPaid, totalRevenue - totalPaid));
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(MainWindow.CLR_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainWindow.CLR_BORDER),
            new EmptyBorder(20, 20, 20, 20)));
        panel.setPreferredSize(new Dimension(290, 0));

        formTitle = new JLabel("New Bill");
        formTitle.setFont(MainWindow.FONT_HEADER);
        formTitle.setForeground(MainWindow.CLR_ACCENT);
        formTitle.setBorder(new EmptyBorder(0, 0, 16, 0));

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx = 1.0;

        cmbPatient = new JComboBox<>();
        cmbPatient.setFont(MainWindow.FONT_BODY);
        cmbPatient.setBackground(MainWindow.CLR_BG);
        cmbPatient.setForeground(MainWindow.CLR_TEXT);

        fldDate  = MainWindow.makeField(20);
        fldDate.setToolTipText("YYYY-MM-DD");
        fldTotal = MainWindow.makeField(20);
        fldTotal.setToolTipText("e.g. 500.00");
        fldPaid  = MainWindow.makeField(20);
        fldPaid.setToolTipText("Amount paid so far");

        cmbStatus = MainWindow.makeCombo(new String[]{"Unpaid", "Partial", "Paid"});

        // Auto-calculate balance when total/paid change
        balanceLbl = new JLabel("Balance: $0.00");
        balanceLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        balanceLbl.setForeground(MainWindow.CLR_WARNING);

        javax.swing.event.DocumentListener balanceUpdater = new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { updateBalance(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { updateBalance(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateBalance(); }
        };
        fldTotal.getDocument().addDocumentListener(balanceUpdater);
        fldPaid.getDocument().addDocumentListener(balanceUpdater);

        addRow(fields, gbc, "Patient *",          cmbPatient);
        addRow(fields, gbc, "Date * (YYYY-MM-DD)", fldDate);
        addRow(fields, gbc, "Total Amount ($) *",  fldTotal);
        addRow(fields, gbc, "Amount Paid ($)",     fldPaid);
        addRow(fields, gbc, "Status",              cmbStatus);
        fields.add(balanceLbl, gbc);

        btnSave = MainWindow.makeButton("💾 Save Bill", MainWindow.CLR_SUCCESS);
        JButton btnClear = MainWindow.makeButton("✕ Clear", MainWindow.CLR_SUBTEXT);
        btnSave.addActionListener(e -> saveBill());
        btnClear.addActionListener(e -> clearForm());

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setOpaque(false);
        btnRow.setBorder(new EmptyBorder(16, 0, 0, 0));
        btnRow.add(btnSave); btnRow.add(btnClear);

        panel.add(formTitle, BorderLayout.NORTH);
        panel.add(fields,    BorderLayout.CENTER);
        panel.add(btnRow,    BorderLayout.SOUTH);

        populateCombos();
        return panel;
    }

    private void updateBalance() {
        try {
            double total = Double.parseDouble(fldTotal.getText().trim());
            double paid  = fldPaid.getText().trim().isEmpty() ? 0
                         : Double.parseDouble(fldPaid.getText().trim());
            double bal = total - paid;
            balanceLbl.setText(String.format("Balance: $%.2f", bal));
            balanceLbl.setForeground(bal <= 0 ? MainWindow.CLR_SUCCESS : MainWindow.CLR_WARNING);
        } catch (NumberFormatException ignored) {
            balanceLbl.setText("Balance: —");
        }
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
        for (String line : FileDatabase.readAllLines("patients.txt")) {
            try { Patient p = Patient.fromFileString(line);
                  cmbPatient.addItem(p.getId() + " - " + p.getName()); }
            catch (Exception ignored) {}
        }
    }

    private void loadTable(String kw) {
        tableModel.setRowCount(0);
        List<String> lines = kw.isEmpty()
            ? FileDatabase.readAllLines("bills.txt")
            : FileDatabase.search("bills.txt", kw);
        for (String line : lines) {
            try {
                Bill b = Bill.fromFileString(line);
                tableModel.addRow(new Object[]{
                    b.getId(), b.getPatientId(), b.getDate(),
                    String.format("$%.2f", b.getTotalAmount()),
                    String.format("$%.2f", b.getPaidAmount()),
                    String.format("$%.2f", b.getBalance()),
                    b.getStatus()});
            } catch (Exception ignored) {}
        }
    }

    private void loadIntoForm(int row) {
        String id   = (String) tableModel.getValueAt(row, 0);
        String line = FileDatabase.findById("bills.txt", id);
        if (line == null) return;
        Bill b = Bill.fromFileString(line);
        editingId = b.getId();
        selectCombo(cmbPatient, b.getPatientId());
        fldDate.setText(b.getDate());
        fldTotal.setText(String.valueOf(b.getTotalAmount()));
        fldPaid.setText(String.valueOf(b.getPaidAmount()));
        cmbStatus.setSelectedItem(b.getStatus());
        formTitle.setText("✏️  Edit Bill");
        formTitle.setForeground(MainWindow.CLR_WARNING);
        btnSave.setText("💾 Update Bill");
        btnSave.setBackground(MainWindow.CLR_WARNING);
    }

    private void selectCombo(JComboBox<String> combo, String id) {
        for (int i = 0; i < combo.getItemCount(); i++)
            if (combo.getItemAt(i).startsWith(id)) { combo.setSelectedIndex(i); return; }
    }

    private void saveBill() {
        String date  = fldDate.getText().trim();
        String totStr= fldTotal.getText().trim();
        String paidStr= fldPaid.getText().trim().isEmpty() ? "0" : fldPaid.getText().trim();

        if (cmbPatient.getItemCount() == 0) { error("No patients registered."); return; }
        if (date.isEmpty())   { error("Date is required.");         return; }
        if (totStr.isEmpty()) { error("Total amount is required."); return; }
        if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) { error("Date: YYYY-MM-DD"); return; }

        double total, paid;
        try { total = Double.parseDouble(totStr); }
        catch (NumberFormatException e) { error("Total must be a number."); return; }
        try { paid = Double.parseDouble(paidStr); }
        catch (NumberFormatException e) { error("Paid amount must be a number."); return; }
        if (paid > total) { error("Paid amount cannot exceed total."); return; }

        String pid    = ((String) cmbPatient.getSelectedItem()).split(" - ")[0];
        String status = paid >= total ? "Paid" : paid > 0 ? "Partial" : "Unpaid";

        if (editingId == null) {
            String id = FileDatabase.getNextId("B");
            Bill b = new Bill(id, pid, date, total, paid, status);
            FileDatabase.addRecord("bills.txt", b.toFileString());
            success("Bill created! ID: " + id);
        } else {
            Bill b = new Bill(editingId, pid, date, total, paid, status);
            FileDatabase.updateRecord("bills.txt", editingId, b.toFileString());
            success("Bill updated!");
        }
        loadTable(""); clearForm();
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { error("Select a bill first."); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        int ok = JOptionPane.showConfirmDialog(this,
            "Delete bill " + id + "?", "Confirm",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            FileDatabase.deleteRecord("bills.txt", id);
            loadTable(""); clearForm();
        }
    }

    private void clearForm() {
        editingId = null;
        fldDate.setText(""); fldTotal.setText(""); fldPaid.setText("");
        cmbStatus.setSelectedIndex(0);
        populateCombos();
        balanceLbl.setText("Balance: $0.00");
        balanceLbl.setForeground(MainWindow.CLR_WARNING);
        formTitle.setText("New Bill");
        formTitle.setForeground(MainWindow.CLR_ACCENT);
        btnSave.setText("💾 Save Bill");
        btnSave.setBackground(MainWindow.CLR_SUCCESS);
        table.clearSelection();
    }

    private void error(String m)   { JOptionPane.showMessageDialog(this, m, "Error",   JOptionPane.ERROR_MESSAGE); }
    private void success(String m) { JOptionPane.showMessageDialog(this, m, "Success", JOptionPane.INFORMATION_MESSAGE); }
}