package gui;

import database.FileDatabase;
import database.SessionManager;
import models.User;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * MainWindow — the root window of the entire application.
 *
 * Layout:
 * ┌──────────────────────────────────────────────┐
 * │              TOP HEADER BAR                  │
 * ├────────────┬─────────────────────────────────┤
 * │            │                                 │
 * │  SIDEBAR   │       CONTENT PANEL             │
 * │  (nav      │   (shows the active module)     │
 * │   menu)    │                                 │
 * │            │                                 │
 * └────────────┴─────────────────────────────────┘
 */
public class MainWindow extends JFrame {

    // ── Color Palette ──────────────────────────────
    public static final Color CLR_BG        = new Color(15, 23, 42);    // dark navy
    public static final Color CLR_SIDEBAR   = new Color(20, 30, 55);    // slightly lighter navy
    public static final Color CLR_ACCENT    = new Color(56, 189, 248);  // sky blue
    public static final Color CLR_ACCENT2   = new Color(99, 102, 241);  // indigo
    public static final Color CLR_SUCCESS   = new Color(34, 197, 94);   // green
    public static final Color CLR_WARNING   = new Color(251, 191, 36);  // yellow
    public static final Color CLR_DANGER    = new Color(239, 68, 68);   // red
    public static final Color CLR_TEXT      = new Color(226, 232, 240); // light gray
    public static final Color CLR_SUBTEXT   = new Color(100, 116, 139); // muted gray
    public static final Color CLR_CARD      = new Color(30, 41, 59);    // card background
    public static final Color CLR_BORDER    = new Color(51, 65, 85);    // subtle border

    // ── Fonts ──────────────────────────────────────
    public static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_NAV    = new Font("Segoe UI", Font.BOLD, 13);

    // ── Layout panels ──────────────────────────────
    private JPanel sidebarPanel;
    private JPanel contentPanel;   // the right side — swaps between modules
    private CardLayout cardLayout; // lets us switch panels by name

    // ── Nav button references (to highlight active) ─
    private JButton activeNavButton = null;

    // ─────────────────────────────────────────────────────────
    // CONSTRUCTOR
    // ─────────────────────────────────────────────────────────
    public MainWindow() {
        initFrame();
        buildHeader();
        buildSidebar();
        buildContentArea();
        // Show correct default panel based on role
        if (SessionManager.isPatient()) {
            showPanel("PORTAL");
        } else {
            showPanel("DASHBOARD");
        }
    }

    // ─────────────────────────────────────────────────────────
    // FRAME SETUP
    // ─────────────────────────────────────────────────────────
    private void initFrame() {
        setTitle("Hospital Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 760);
        setMinimumSize(new Dimension(1024, 640));
        setLocationRelativeTo(null); // center on screen
        setLayout(new BorderLayout());
        getContentPane().setBackground(CLR_BG);

        // Try to set a nice look — use system L&F as base
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}
    }

    // ─────────────────────────────────────────────────────────
    // HEADER BAR (top strip)
    // ─────────────────────────────────────────────────────────
    private void buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CLR_SIDEBAR);
        header.setPreferredSize(new Dimension(0, 60));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, CLR_BORDER));

        // Left — logo + title
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        left.setOpaque(false);

        JLabel logo = new JLabel("🏥");
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

        JLabel title = new JLabel("MediCore HMS");
        title.setFont(FONT_TITLE);
        title.setForeground(CLR_ACCENT);

        left.add(logo);
        left.add(title);

        // Right — clock + date
        JLabel clockLabel = new JLabel();
        clockLabel.setFont(FONT_BODY);
        clockLabel.setForeground(CLR_SUBTEXT);
        clockLabel.setBorder(new EmptyBorder(0, 0, 0, 20));

        // Update clock every second
        Timer clockTimer = new Timer(1000, e -> {
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            String formatted = String.format("%02d:%02d:%02d  |  %s %d, %d",
                now.getHour(), now.getMinute(), now.getSecond(),
                now.getMonth().getDisplayName(
                    java.time.format.TextStyle.SHORT, java.util.Locale.ENGLISH),
                now.getDayOfMonth(), now.getYear());
            clockLabel.setText(formatted);
        });
        // Run once immediately
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        String formatted = String.format("%02d:%02d:%02d  |  %s %d, %d",
            now.getHour(), now.getMinute(), now.getSecond(),
            now.getMonth().getDisplayName(
                java.time.format.TextStyle.SHORT, java.util.Locale.ENGLISH),
            now.getDayOfMonth(), now.getYear());
        clockLabel.setText(formatted);
        clockTimer.start();

        header.add(left, BorderLayout.WEST);
        header.add(clockLabel, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    // ─────────────────────────────────────────────────────────
    // SIDEBAR (left navigation)
    // ─────────────────────────────────────────────────────────
    private void buildSidebar() {
        sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(CLR_SIDEBAR);
        sidebarPanel.setPreferredSize(new Dimension(220, 0));
        sidebarPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, CLR_BORDER));

        sidebarPanel.add(Box.createVerticalStrut(16));

        // Role badge
        String roleLabel = "ADMIN";
        Color  roleColor = CLR_DANGER;
        if (SessionManager.isDoctor()) { roleLabel = "DOCTOR"; roleColor = CLR_ACCENT; }
        if (SessionManager.isPatient()) { roleLabel = "PATIENT"; roleColor = CLR_SUCCESS; }

        JLabel roleBadge = new JLabel("  " + SessionManager.getUser().getUsername() + "  [" + roleLabel + "]");
        roleBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        roleBadge.setForeground(roleColor);
        roleBadge.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        roleBadge.setBorder(new EmptyBorder(4, 8, 4, 0));
        sidebarPanel.add(roleBadge);
        sidebarPanel.add(Box.createVerticalStrut(8));

        sidebarPanel.add(sectionLabel("MAIN"));

        // Patient portal only for patients
        if (SessionManager.isPatient()) {
            addNavButton("🧑‍⚕️", "My Health Portal", "PORTAL");
        }

        // Admin & Doctor see most things
        if (!SessionManager.isPatient()) {
            addNavButton("🏠", "Dashboard",       "DASHBOARD");
            addNavButton("👤", "Patients",         "PATIENTS");
            addNavButton("👨‍⚕️", "Doctors",       "DOCTORS");
            addNavButton("📅", "Appointments",     "APPOINTMENTS");
            addNavButton("🗂️", "Medical Records", "RECORDS");
            addNavButton("💊", "Prescriptions",    "PRESCRIPTIONS");
            addNavButton("💳", "Billing",          "BILLING");
            addNavButton("🛏️", "Rooms & Wards",   "ROOMS");
        }

        // Admin-only: User Management
        if (SessionManager.isAdmin()) {
            sidebarPanel.add(Box.createVerticalStrut(16));
            sidebarPanel.add(sectionLabel("ADMIN"));
            addNavButton("🔐", "User Accounts",   "USERS");
        }

        sidebarPanel.add(Box.createVerticalStrut(16));
        sidebarPanel.add(sectionLabel("SYSTEM"));
        addNavButton("ℹ️", "About", "ABOUT");

        // Logout button
        sidebarPanel.add(Box.createVerticalGlue());
        JButton btnLogout = makeButton("🚪 Logout", CLR_DANGER);
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnLogout.setBorder(new EmptyBorder(10, 20, 10, 10));
        btnLogout.setHorizontalAlignment(SwingConstants.LEFT);
        btnLogout.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this, "Logout?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                SessionManager.logout();
                dispose();
                SwingUtilities.invokeLater(() -> {
                    LoginWindow lw = new LoginWindow();
                    lw.setVisible(true);
                });
            }
        });
        sidebarPanel.add(btnLogout);

        JLabel version = new JLabel("  MediCore HMS v2.0");
        version.setFont(FONT_SMALL);
        version.setForeground(CLR_SUBTEXT);
        version.setBorder(new EmptyBorder(8, 12, 12, 0));
        sidebarPanel.add(version);

        add(sidebarPanel, BorderLayout.WEST);
    }

    /** Creates a small section label like "MAIN" or "SYSTEM" */
    private JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel("  " + text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(CLR_SUBTEXT);
        lbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        lbl.setBorder(new EmptyBorder(4, 8, 4, 0));
        return lbl;
    }

    /** Builds one sidebar navigation button */
    private void addNavButton(String icon, String label, String panelName) {
        JButton btn = new JButton(icon + "  " + label);
        btn.setFont(FONT_NAV);
        btn.setForeground(CLR_TEXT);
        btn.setBackground(CLR_SIDEBAR);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(10, 20, 10, 10));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Hover effect
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (btn != activeNavButton)
                    btn.setBackground(CLR_BG);
            }
            @Override public void mouseExited(MouseEvent e) {
                if (btn != activeNavButton)
                    btn.setBackground(CLR_SIDEBAR);
            }
        });

        // Click — switch panel + highlight this button
        btn.addActionListener(e -> {
            setActiveNav(btn);
            showPanel(panelName);
        });

        sidebarPanel.add(btn);
    }

    /** Highlights the active nav button, resets others */
    private void setActiveNav(JButton btn) {
        // Reset previous
        if (activeNavButton != null) {
            activeNavButton.setBackground(CLR_SIDEBAR);
            activeNavButton.setForeground(CLR_TEXT);
        }
        // Highlight new
        activeNavButton = btn;
        btn.setBackground(CLR_ACCENT2);
        btn.setForeground(Color.WHITE);
    }

    // ─────────────────────────────────────────────────────────
    // CONTENT AREA (right side — swappable panels)
    // ─────────────────────────────────────────────────────────
    private void buildContentArea() {
        cardLayout   = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(CLR_BG);

        // Register all module panels
        contentPanel.add(buildDashboard(),       "DASHBOARD");
        contentPanel.add(new PatientPanel(),     "PATIENTS");
        contentPanel.add(new DoctorPanel(),      "DOCTORS");
        contentPanel.add(new AppointmentPanel(), "APPOINTMENTS");
        contentPanel.add(new RecordPanel(),      "RECORDS");
        contentPanel.add(new PrescriptionPanel(),"PRESCRIPTIONS");
        contentPanel.add(new BillingPanel(),     "BILLING");
        contentPanel.add(new RoomPanel(),        "ROOMS");
        contentPanel.add(new UserManagementPanel(), "USERS");
        contentPanel.add(new PatientPortalPanel(),  "PORTAL");
        contentPanel.add(buildAbout(),           "ABOUT");

        add(contentPanel, BorderLayout.CENTER);
    }

    /** Switch the visible panel using CardLayout */
    public void showPanel(String name) {
        cardLayout.show(contentPanel, name);
    }

    // ─────────────────────────────────────────────────────────
    // DASHBOARD PANEL
    // ─────────────────────────────────────────────────────────
    private JPanel buildDashboard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CLR_BG);
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));

        // ── Title ──
        JLabel title = new JLabel("Dashboard Overview");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(CLR_TEXT);
        title.setBorder(new EmptyBorder(0, 0, 24, 0));
        panel.add(title, BorderLayout.NORTH);

        // ── Stats cards row ──
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setOpaque(false);

        statsRow.add(statCard("👤 Patients",
            String.valueOf(FileDatabase.countRecords("patients.txt")),
            CLR_ACCENT, "Total registered"));

        statsRow.add(statCard("👨‍⚕️ Doctors",
            String.valueOf(FileDatabase.countRecords("doctors.txt")),
            CLR_ACCENT2, "Active doctors"));

        statsRow.add(statCard("📅 Appointments",
            String.valueOf(FileDatabase.countRecords("appointments.txt")),
            CLR_SUCCESS, "All time"));

        statsRow.add(statCard("🛏️ Rooms",
            String.valueOf(FileDatabase.countRecords("rooms.txt")),
            CLR_WARNING, "Total rooms"));

        // ── Center section ──
        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(statsRow, BorderLayout.NORTH);
        center.add(Box.createVerticalStrut(24), BorderLayout.CENTER);

        // ── Quick info cards ──
        JPanel infoRow = new JPanel(new GridLayout(1, 3, 16, 0));
        infoRow.setOpaque(false);
        infoRow.setBorder(new EmptyBorder(24, 0, 0, 0));

        infoRow.add(infoCard("📋 Quick Actions", new String[]{
            "→  Go to Patients to register a new patient",
            "→  Use Doctors to add medical staff",
            "→  Schedule visits in Appointments",
            "→  Track payments in Billing"
        }));

        infoRow.add(infoCard("💡 About the System", new String[]{
            "→  All data saved to /data/*.txt files",
            "→  No internet connection required",
            "→  IDs are auto-generated (P001, D001...)",
            "→  Use search in each module to find records"
        }));

        infoRow.add(infoCard("🏥 Hospital Info", new String[]{
            "→  Name:    MediCore Hospital",
            "→  System:  HMS v1.0",
            "→  Modules: 6 active",
            "→  Storage: Text File Database"
        }));

        center.add(infoRow, BorderLayout.SOUTH);
        panel.add(center, BorderLayout.CENTER);

        return panel;
    }

    /** Builds a colored stat card */
    private JPanel statCard(String title, String value, Color accent, String subtitle) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CLR_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent, 1),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(FONT_BODY);
        titleLbl.setForeground(CLR_SUBTEXT);

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valueLbl.setForeground(accent);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(FONT_SMALL);
        subLbl.setForeground(CLR_SUBTEXT);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(titleLbl, BorderLayout.NORTH);
        top.add(valueLbl, BorderLayout.CENTER);
        top.add(subLbl,   BorderLayout.SOUTH);

        card.add(top, BorderLayout.CENTER);
        return card;
    }

    /** Builds a text info card */
    private JPanel infoCard(String title, String[] lines) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CLR_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CLR_BORDER, 1),
            new EmptyBorder(16, 16, 16, 16)
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(FONT_HEADER);
        titleLbl.setForeground(CLR_TEXT);
        titleLbl.setBorder(new EmptyBorder(0, 0, 12, 0));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        for (String line : lines) {
            JLabel lbl = new JLabel(line);
            lbl.setFont(FONT_BODY);
            lbl.setForeground(CLR_SUBTEXT);
            lbl.setBorder(new EmptyBorder(3, 0, 3, 0));
            content.add(lbl);
        }

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(content,  BorderLayout.CENTER);
        return card;
    }

    // ─────────────────────────────────────────────────────────
    // ABOUT PANEL
    // ─────────────────────────────────────────────────────────
    private JPanel buildAbout() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CLR_BG);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CLR_CARD);
        card.setBorder(new EmptyBorder(40, 50, 40, 50));

        JLabel icon  = new JLabel("🏥", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel name  = new JLabel("MediCore Hospital Management System");
        name.setFont(new Font("Segoe UI", Font.BOLD, 20));
        name.setForeground(CLR_ACCENT);
        name.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel ver   = new JLabel("Version 1.0  —  Built with Java + Swing");
        ver.setFont(FONT_BODY);
        ver.setForeground(CLR_SUBTEXT);
        ver.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel desc  = new JLabel("<html><div style='text-align:center;width:400px'>" +
            "A complete hospital management solution with text-file storage.<br>" +
            "Manage patients, doctors, appointments, billing, records & rooms." +
            "</div></html>");
        desc.setFont(FONT_BODY);
        desc.setForeground(CLR_TEXT);
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(icon);
        card.add(Box.createVerticalStrut(12));
        card.add(name);
        card.add(Box.createVerticalStrut(8));
        card.add(ver);
        card.add(Box.createVerticalStrut(16));
        card.add(desc);

        panel.add(card);
        return panel;
    }

    // ─────────────────────────────────────────────────────────
    // SHARED HELPER — used by all module panels
    // ─────────────────────────────────────────────────────────

    /** Creates a styled JButton used throughout the app */
    public static JButton makeButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BODY);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 18, 8, 18));

        // Hover: slightly darker
        btn.addMouseListener(new MouseAdapter() {
            Color original = bg;
            @Override public void mouseEntered(MouseEvent e) {
                btn.setBackground(original.darker());
            }
            @Override public void mouseExited(MouseEvent e) {
                btn.setBackground(original);
            }
        });
        return btn;
    }

    /** Styles a JTextField for dark theme */
    public static JTextField makeField(int columns) {
        JTextField f = new JTextField(columns);
        f.setFont(FONT_BODY);
        f.setBackground(CLR_BG);
        f.setForeground(CLR_TEXT);
        f.setCaretColor(CLR_ACCENT);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CLR_BORDER),
            new EmptyBorder(6, 8, 6, 8)
        ));
        return f;
    }

    /** Styles a JComboBox for dark theme */
    public static <T> JComboBox<T> makeCombo(T[] items) {
        JComboBox<T> combo = new JComboBox<>(items);
        combo.setFont(FONT_BODY);
        combo.setBackground(CLR_BG);
        combo.setForeground(CLR_TEXT);
        return combo;
    }

    /** Creates a section header label */
    public static JLabel makeHeading(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_HEADER);
        lbl.setForeground(CLR_TEXT);
        lbl.setBorder(new EmptyBorder(0, 0, 12, 0));
        return lbl;
    }

    /** Styles a JTable for dark theme */
    public static void styleTable(javax.swing.JTable table) {
        table.setBackground(CLR_CARD);
        table.setForeground(CLR_TEXT);
        table.setFont(FONT_BODY);
        table.setRowHeight(32);
        table.setGridColor(CLR_BORDER);
        table.setSelectionBackground(CLR_ACCENT2);
        table.setSelectionForeground(Color.WHITE);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.getTableHeader().setBackground(CLR_SIDEBAR);
        table.getTableHeader().setForeground(CLR_TEXT);
        table.getTableHeader().setFont(FONT_NAV);
        table.getTableHeader().setBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, CLR_BORDER));
    }
}