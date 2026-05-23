package gui;

import database.FileDatabase;
import models.Room;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class RoomPanel extends JPanel {

    private DefaultTableModel tableModel;
    private JTable            table;

    private JTextField        fldRoomNumber, fldPrice;
    private JComboBox<String> cmbType, cmbStatus;
    private JTextField        fldPatientId;

    private boolean editMode = false;
    private JButton btnSave;
    private JLabel  formTitle;
    private JTextField searchField;

    public RoomPanel() {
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

        JLabel title = new JLabel("🛏️  Rooms & Wards");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(MainWindow.CLR_TEXT);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        searchField = MainWindow.makeField(20);
        JButton btnSearch  = MainWindow.makeButton("🔍 Search", MainWindow.CLR_ACCENT2);
        JButton btnNew     = MainWindow.makeButton("+ New Room", MainWindow.CLR_SUCCESS);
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

        String[] cols = {"Room No.", "Type", "Status", "Patient ID", "Price/Day"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        MainWindow.styleTable(table);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setBackground(MainWindow.CLR_CARD);
                setForeground(MainWindow.CLR_TEXT);
                if (!sel) {
                    String status = (String) t.getValueAt(row, 2);
                    if ("Available".equals(status)) setForeground(MainWindow.CLR_SUCCESS);
                    if ("Occupied".equals(status))  setForeground(MainWindow.CLR_DANGER);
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
            countLbl.setText("  " + tableModel.getRowCount() + " rooms"));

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
        panel.setPreferredSize(new Dimension(270, 0));

        formTitle = new JLabel("New Room");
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

        fldRoomNumber = MainWindow.makeField(20);
        fldPrice      = MainWindow.makeField(20);
        fldPatientId  = MainWindow.makeField(20);
        fldPatientId.setToolTipText("Leave blank if Available");
        cmbType   = MainWindow.makeCombo(new String[]{"General", "Private", "ICU", "Emergency"});
        cmbStatus = MainWindow.makeCombo(new String[]{"Available", "Occupied"});

        addRow(fields, gbc, "Room Number *", fldRoomNumber);
        addRow(fields, gbc, "Type",          cmbType);
        addRow(fields, gbc, "Status",        cmbStatus);
        addRow(fields, gbc, "Patient ID",    fldPatientId);
        addRow(fields, gbc, "Price/Day ($)", fldPrice);

        btnSave = MainWindow.makeButton("💾 Save", MainWindow.CLR_SUCCESS);
        JButton btnClear = MainWindow.makeButton("✕ Clear", MainWindow.CLR_SUBTEXT);
        btnSave.addActionListener(e -> saveRoom());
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
            ? FileDatabase.readAllLines("rooms.txt")
            : FileDatabase.search("rooms.txt", kw);
        for (String line : lines) {
            try {
                Room r = Room.fromFileString(line);
                tableModel.addRow(new Object[]{
                    r.getRoomNumber(), r.getType(), r.getStatus(),
                    r.getPatientId(), "$" + r.getPricePerDay()});
            } catch (Exception ignored) {}
        }
    }

    private void loadIntoForm(int row) {
        String num  = (String) tableModel.getValueAt(row, 0);
        String line = FileDatabase.findById("rooms.txt", num);
        if (line == null) return;
        Room r = Room.fromFileString(line);
        editMode = true;
        fldRoomNumber.setText(r.getRoomNumber());
        fldRoomNumber.setEditable(false);
        fldPrice.setText(String.valueOf(r.getPricePerDay()));
        fldPatientId.setText(r.getPatientId());
        cmbType.setSelectedItem(r.getType());
        cmbStatus.setSelectedItem(r.getStatus());
        formTitle.setText("✏️  Edit Room");
        formTitle.setForeground(MainWindow.CLR_WARNING);
        btnSave.setText("💾 Update");
        btnSave.setBackground(MainWindow.CLR_WARNING);
    }

    private void saveRoom() {
        String num    = fldRoomNumber.getText().trim();
        String priceS = fldPrice.getText().trim();
        if (num.isEmpty())    { error("Room number is required."); return; }
        if (priceS.isEmpty()) { error("Price is required.");       return; }

        int price;
        try { price = Integer.parseInt(priceS); }
        catch (NumberFormatException e) { error("Price must be a whole number."); return; }

        String type   = (String) cmbType.getSelectedItem();
        String status = (String) cmbStatus.getSelectedItem();
        String pid    = fldPatientId.getText().trim();
        Room r = new Room(num, type, status, pid, price);

        if (!editMode) {
            if (FileDatabase.findById("rooms.txt", num) != null) {
                error("Room " + num + " already exists."); return;
            }
            FileDatabase.addRecord("rooms.txt", r.toFileString());
            success("Room " + num + " added!");
        } else {
            FileDatabase.updateRecord("rooms.txt", num, r.toFileString());
            success("Room " + num + " updated!");
        }
        loadTable(""); clearForm();
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { error("Select a room first."); return; }
        String num = (String) tableModel.getValueAt(row, 0);
        int ok = JOptionPane.showConfirmDialog(this,
            "Delete room " + num + "?", "Confirm",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            FileDatabase.deleteRecord("rooms.txt", num);
            loadTable(""); clearForm();
        }
    }

    private void clearForm() {
        editMode = false;
        fldRoomNumber.setText(""); fldRoomNumber.setEditable(true);
        fldPrice.setText(""); fldPatientId.setText("");
        cmbType.setSelectedIndex(0); cmbStatus.setSelectedIndex(0);
        formTitle.setText("New Room");
        formTitle.setForeground(MainWindow.CLR_ACCENT);
        btnSave.setText("💾 Save");
        btnSave.setBackground(MainWindow.CLR_SUCCESS);
        table.clearSelection();
    }

    private void error(String m)   { JOptionPane.showMessageDialog(this, m, "Error",   JOptionPane.ERROR_MESSAGE); }
    private void success(String m) { JOptionPane.showMessageDialog(this, m, "Success", JOptionPane.INFORMATION_MESSAGE); }
}
