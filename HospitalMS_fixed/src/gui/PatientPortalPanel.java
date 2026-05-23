package gui;

import database.FileDatabase;
import database.SessionManager;
import models.Appointment;
import models.Doctor;
import models.Prescription;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class PatientPortalPanel extends JPanel {

    private final String pid;
    private JPanel center;

    public PatientPortalPanel() {
        pid = SessionManager.linkedId();
        setLayout(new BorderLayout());
        setBackground(MainWindow.CLR_BG);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("🧑‍⚕️  My Health Portal  —  " + pid);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(MainWindow.CLR_TEXT);
        title.setBorder(new EmptyBorder(0, 0, 20, 0));
        add(title, BorderLayout.NORTH);

        center = buildCenter();
        add(center, BorderLayout.CENTER);

        JButton btnRefresh = MainWindow.makeButton("↺ Refresh", MainWindow.CLR_SUBTEXT);
        btnRefresh.addActionListener(e -> refresh());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        footer.add(btnRefresh);
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel buildCenter() {
        JPanel c = new JPanel(new GridLayout(1, 2, 16, 0));
        c.setOpaque(false);
        c.add(buildAppointmentsCard());
        c.add(buildPrescriptionsCard());
        return c;
    }

    private void refresh() {
        remove(center);
        center = buildCenter();
        add(center, BorderLayout.CENTER);
        revalidate(); repaint();
    }

    private JPanel buildAppointmentsCard() {
        JPanel card = makeCard();
        JLabel h = MainWindow.makeHeading("📅  My Appointments");
        h.setForeground(MainWindow.CLR_ACCENT);
        h.setBorder(new EmptyBorder(0, 0, 12, 0));

        String[] cols = {"Date", "Time", "Doctor", "Status", "Notes"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tbl = new JTable(model);
        MainWindow.styleTable(tbl);

        for (String line : FileDatabase.readAllLines("appointments.txt")) {
            try {
                Appointment a = Appointment.fromFileString(line);
                if (!a.getPatientId().equals(pid)) continue;
                model.addRow(new Object[]{
                    a.getDate(), a.getTime(), getDoctorName(a.getDoctorId()),
                    a.getStatus(), a.getNotes()});
            } catch (Exception ignored) {}
        }

        card.add(h, BorderLayout.NORTH);
        card.add(wrapScroll(tbl), BorderLayout.CENTER);
        card.add(countLabel(model.getRowCount() + " appointments"), BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildPrescriptionsCard() {
        JPanel card = makeCard();
        JLabel h = MainWindow.makeHeading("💊  My Prescriptions");
        h.setForeground(MainWindow.CLR_ACCENT2);
        h.setBorder(new EmptyBorder(0, 0, 12, 0));

        String[] cols = {"Date", "Doctor", "Medicine", "Dosage", "Duration"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tbl = new JTable(model);
        MainWindow.styleTable(tbl);

        for (String line : FileDatabase.readAllLines("prescriptions.txt")) {
            try {
                Prescription rx = Prescription.fromFileString(line);
                if (!rx.getPatientId().equals(pid)) continue;
                model.addRow(new Object[]{
                    rx.getDate(), getDoctorName(rx.getDoctorId()),
                    rx.getMedicine(), rx.getDosage(), rx.getDuration()});
            } catch (Exception ignored) {}
        }

        card.add(h, BorderLayout.NORTH);
        card.add(wrapScroll(tbl), BorderLayout.CENTER);
        card.add(countLabel(model.getRowCount() + " prescriptions"), BorderLayout.SOUTH);
        return card;
    }

    // ── Helpers ──────────────────────────────────────

    private JPanel makeCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(MainWindow.CLR_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainWindow.CLR_BORDER),
            new EmptyBorder(16, 16, 16, 16)));
        return card;
    }

    private JScrollPane wrapScroll(JTable tbl) {
        JScrollPane sp = new JScrollPane(tbl);
        sp.getViewport().setBackground(MainWindow.CLR_CARD);
        sp.setBorder(BorderFactory.createEmptyBorder());
        return sp;
    }

    private JLabel countLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(MainWindow.FONT_SMALL);
        l.setForeground(MainWindow.CLR_SUBTEXT);
        l.setBorder(new EmptyBorder(8, 0, 0, 0));
        return l;
    }

    private String getDoctorName(String did) {
        String line = FileDatabase.findById("doctors.txt", did);
        if (line == null) return did;
        try { return "Dr. " + Doctor.fromFileString(line).getName(); }
        catch (Exception e) { return did; }
    }
}
