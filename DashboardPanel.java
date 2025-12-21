package com.panels;

import com.form.DBConnection;
import com.form.LoginForm;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Animated, role-aware DashboardPanel
 *
 * - Ensures panels that accept a DashboardPanel reference are constructed with 'this'
 *   so their Back buttons can call dashboard.showDashboardHome()
 */
public class DashboardPanel extends JFrame {
    private final int userId;
    private final String role;
    private final String username; // from users table (may be null)
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);

    
    private final JPanel sidebar = new JPanel();
    private boolean sidebarCollapsed = true;
    private final int SIDEBAR_EXPANDED_WIDTH = 220;
    private final int SIDEBAR_COLLAPSED_WIDTH = 0;

    private final Map<String, JButton> sidebarButtons = new LinkedHashMap<>();
    private final Map<String, Component> panelsMap = new LinkedHashMap<>();
    private final Map<String, SummaryCard> summaryCards = new LinkedHashMap<>();

    // DB table name constants — adjust if your DB uses different names
    private static final String T_DRIVER = "driver";
    private static final String T_VEHICLE = "vehicle";
    private static final String T_TRIP = "trip";
    private static final String T_TICKET = "ticket";
    private static final String T_ROUTE = "route";
    private static final String T_MAINT = "maintenance";

    public DashboardPanel(int userId, String role) throws Exception {
        this.userId = userId;
        this.role = (role == null ? "guest" : role.toLowerCase());
        this.username = fetchUsernameForUserId(userId);
        setTitle("Transport Assistant — Dashboard (" + (username == null ? role : username + " - " + role) + ")");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // table header defaults
        UIManager.put("TableHeader.font", new FontUIResource("Segoe UI", Font.BOLD, 14));
        UIManager.put("TableHeader.background", new Color(200, 238, 230));
        UIManager.put("TableHeader.foreground", Color.BLACK);

        initUI();

        // driver popup if driver
        if ("driver".equalsIgnoreCase(this.role)) {
            SwingUtilities.invokeLater(() -> {
                try { showLoggedInDriverProfilePopup(); } catch (Exception ex) { ex.printStackTrace(); }
            });
        }
    }

    public String getRole() { return role; }
    public int getUserId() { return userId; }
    public String getUsername() { return username; }

    private String fetchUsernameForUserId(int userId) {
        if (userId <= 0) return null;
        String u = null;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT username FROM users WHERE id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) u = rs.getString("username");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return u;
    }

    private void initUI() throws Exception {
        getContentPane().setLayout(new BorderLayout());

        // -------- TOP BAR --------
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(37, 116, 169));
        top.setPreferredSize(new Dimension(0, 56));

        JLabel title = new JLabel("Transport Assistant System", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        JButton btnMenu = createMenuIconButton();
        btnMenu.addActionListener(e -> animateToggleSidebar());


        JButton btnLogout = new JButton("Logout");
        styleTopButton(btnLogout);
        btnLogout.setBackground(new Color(231, 76, 60));
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginForm().setVisible(true);
        });

        top.add(btnMenu, BorderLayout.WEST);
        top.add(title, BorderLayout.CENTER);
        top.add(btnLogout, BorderLayout.EAST);
        getContentPane().add(top, BorderLayout.NORTH);
        
        

        // -------- SIDEBAR --------
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(SIDEBAR_COLLAPSED_WIDTH, 0)); // start hidden
        sidebar.setBackground(new Color(245, 247, 250));
        sidebar.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));

        // Always have Dashboard visible
        addSidebarButton(sidebar, "Dashboard", "dashboard");

        // Role-based items (My Profile only for drivers)
        if ("admin".equals(role)) {
            addSidebarButton(sidebar, "Drivers", "drivers");
            addSidebarButton(sidebar, "Vehicles", "vehicles");
            addSidebarButton(sidebar, "Trips", "trips");
            addSidebarButton(sidebar, "Routes", "routes");
            addSidebarButton(sidebar, "Tickets", "tickets");
            addSidebarButton(sidebar, "Maintenance", "maintenance");
        } else if ("dispatcher".equals(role)) {
            addSidebarButton(sidebar, "Vehicles", "vehicles");
            addSidebarButton(sidebar, "Trips", "trips");
            addSidebarButton(sidebar, "Routes", "routes");
            addSidebarButton(sidebar, "Tickets", "tickets");
            addSidebarButton(sidebar, "Maintenance", "maintenance");
        } else if ("driver".equals(role)) {
            addSidebarButton(sidebar, "Drivers", "drivers");
            addSidebarButton(sidebar, "Vehicles", "vehicles");
            addSidebarButton(sidebar, "Trips", "trips");
            addSidebarButton(sidebar, "Maintenance", "maintenance");
            addSidebarButton(sidebar, "My Profile", "myprofile");
        } else {
            addSidebarButton(sidebar, "Drivers", "drivers");
            addSidebarButton(sidebar, "Vehicles", "vehicles");
        }

        sidebar.add(Box.createVerticalGlue());
        JLabel lblRole = new JLabel("Role: " + role.toUpperCase());
        lblRole.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblRole.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        sidebar.add(lblRole);

        getContentPane().add(sidebar, BorderLayout.WEST);

        // -------- CONTENT --------
        content.setBackground(new Color(250, 252, 253));
        content.add(createSummaryPanel(), "dashboard");

       
        DriverPanel driverPanel = createPanelInstance(DriverPanel.class, "drivers", true);
        VehiclePanel vehiclePanel = createPanelInstance(VehiclePanel.class, "vehicles", false);
        Component tripPanel = createPanelInstance(TripPanel.class, "trips", false);
        Component routePanel = createPanelInstance(RoutePanel.class, "routes", false);
        Component ticketPanel = createPanelInstance(TicketPanel.class, "tickets", false);
        Component maintenancePanel = createPanelInstance(MaintenancePanel.class, "maintenance", false);

        addPanelToContent("drivers", driverPanel != null ? driverPanel : placeholder("Drivers panel missing"));
        addPanelToContent("vehicles", vehiclePanel != null ? vehiclePanel : placeholder("Vehicles panel missing"));
        addPanelToContent("trips", tripPanel != null ? tripPanel : placeholder("Trips panel missing"));
        addPanelToContent("routes", routePanel != null ? routePanel : placeholder("Routes panel missing"));
        addPanelToContent("tickets", ticketPanel != null ? ticketPanel : placeholder("Tickets panel missing"));
        addPanelToContent("maintenance", maintenancePanel != null ? maintenancePanel : placeholder("Maintenance panel missing"));

        content.add(createProfilePanel(), "myprofile");

        getContentPane().add(content, BorderLayout.CENTER);

        // Refresh counts on start
        SwingUtilities.invokeLater(() -> {
            refreshSummaryCounts();
            refreshPanel("dashboard");
        });

        cardLayout.show(content, "dashboard");
    }
    private JButton createMenuIconButton() {
        try {
            ImageIcon raw = new ImageIcon("icons/men.png"); // relative path to project root

            Image scaled = raw.getImage().getScaledInstance(28, 28, Image.SCALE_SMOOTH);
            ImageIcon icon = new ImageIcon(scaled);

            JButton b = new JButton(icon);
            b.setBackground(new Color(37, 116, 169));
            b.setBorderPainted(false);
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            b.setCursor(new Cursor(Cursor.HAND_CURSOR));
            return b;

        } catch (Exception ex) {
            ex.printStackTrace();
            return new JButton("☰");
        }
    }


       
    


    private void styleTopButton(AbstractButton b) {
        b.setBackground(new Color(37, 116, 169));
        b.setForeground(Color.WHITE);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setFont(new Font("Segoe UI", Font.BOLD, 16));
    }

   
    private void addSidebarButton(JPanel sidebarPanel, String label, String cardName) {
        JButton b = new JButton(label);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setBackground(new Color(209, 227, 242));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        b.setMargin(new Insets(8, 12, 8, 12));

        b.addActionListener(e -> {
            if ("dashboard".equals(cardName)) refreshSummaryCounts();

            // Create (or recreate) the panel when requested so it has fresh state
            switch (cardName) {
                case "drivers":
                    DriverPanel dp = createPanelInstance(DriverPanel.class, "drivers", true);
                    if (dp != null) addPanelToContent("drivers", dp);
                    break;
                case "vehicles":
                    VehiclePanel vp = createPanelInstance(VehiclePanel.class, "vehicles", false);
                    if (vp != null) addPanelToContent("vehicles", vp);
                    break;
                case "trips":
                    Component tp = createPanelInstance(TripPanel.class, "trips", false);
                    if (tp != null) addPanelToContent("trips", tp);
                    break;
                case "routes":
                    Component rp = createPanelInstance(RoutePanel.class, "routes", false);
                    if (rp != null) addPanelToContent("routes", rp);
                    break;
                case "tickets":
                    Component tk = createPanelInstance(TicketPanel.class, "tickets", false);
                    if (tk != null) addPanelToContent("tickets", tk);
                    break;
                case "maintenance":
                    Component mp = createPanelInstance(MaintenancePanel.class, "maintenance", false);
                    if (mp != null) addPanelToContent("maintenance", mp);
                    break;
                default:
                    // other cards will use whatever was preloaded
                    break;
            }

            cardLayout.show(content, cardName);
            refreshPanel(cardName);
        });

        sidebarPanel.add(b);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebarButtons.put(cardName, b);
    }

    
    @SuppressWarnings("unchecked")
    private <T> T createPanelInstance(Class<T> cls, String key, boolean passAdminFlag) {
        try {
            // 1) try (DashboardPanel, boolean)
            try {
                Constructor<T> c = cls.getConstructor(DashboardPanel.class, boolean.class);
                return c.newInstance(this, "admin".equals(role));
            } catch (NoSuchMethodException ignore) {}

            // 2) try (DashboardPanel)
            try {
                Constructor<T> c = cls.getConstructor(DashboardPanel.class);
                return c.newInstance(this);
            } catch (NoSuchMethodException ignore) {}

            // 3) try (DashboardPanel, int/boolean alternative) - sometimes panels used (DashboardPanel, sidebarCollapsed)
            try {
                Constructor<T> c = cls.getConstructor(DashboardPanel.class, Boolean.class);
                return c.newInstance(this, sidebarCollapsed);
            } catch (NoSuchMethodException ignore) {}

            // 4) fallback to no-arg
            try {
                return cls.getConstructor().newInstance();
            } catch (NoSuchMethodException ignore) {}

            // no suitable constructor found
            System.err.println("Warning: no suitable constructor for " + cls.getSimpleName());
            return null;
        } catch (NoClassDefFoundError | Exception ex) {
            System.err.println("Warning: could not create panel: " + cls.getSimpleName() + " -> " + ex.getMessage());
            return null;
        }
    }

    private void addPanelToContent(String key, Component panel) {
        // Remove previous reference (cardLayout will keep components but we replace mapping)
        panelsMap.remove(key);
        content.add(panel, key);
        panelsMap.put(key, panel);
    }

    // Animated toggle: slide sidebar width from expanded -> collapsed and back
    private void animateToggleSidebar() {
        final int durationMs = 200; // total animation time
        final int frames = 15;
        final int delay = Math.max(1, durationMs / frames);
        final int startWidth = sidebarCollapsed ? SIDEBAR_COLLAPSED_WIDTH : SIDEBAR_EXPANDED_WIDTH;
        final int targetWidth = sidebarCollapsed ? SIDEBAR_EXPANDED_WIDTH : SIDEBAR_COLLAPSED_WIDTH;
        final int delta = targetWidth - startWidth;

        Timer timer = new Timer(delay, null);
        final long start = System.currentTimeMillis();

        timer.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ev) {
                float t = (System.currentTimeMillis() - start) / (float) durationMs;
                if (t >= 1f) t = 1f;
                float ease = (float) (1 - Math.pow(1 - t, 3));
                int currentWidth = startWidth + Math.round(delta * ease);
                sidebar.setPreferredSize(new Dimension(Math.max(0, currentWidth), 0));
                sidebar.revalidate();
                if (t >= 1f) {
                    sidebarCollapsed = !sidebarCollapsed;
                    sidebar.setPreferredSize(new Dimension(targetWidth, 0));
                    sidebar.revalidate();
                    timer.stop();
                }
            }
        });
        timer.start();
    }

    // ---------- SUMMARY PANEL ----------
    private JPanel createSummaryPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(250, 252, 253));

        JLabel header = new JLabel("Summary", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        p.add(header, BorderLayout.NORTH);

        int cols = "driver".equals(role) ? 2 : 3;
        JPanel grid = new JPanel(new GridLayout(0, cols, 18, 18));
        grid.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        grid.setBackground(p.getBackground());

        summaryCards.clear();

        if ("driver".equals(role)) {
            SummaryCard scDrivers = new SummaryCard("drivers", "Drivers", T_DRIVER, new Color(178, 223, 219));
            SummaryCard scVehicles = new SummaryCard("vehicles", "Vehicles", T_VEHICLE, new Color(200, 238, 230));
            SummaryCard scMaint = new SummaryCard("maintenance", "Maintenance", T_MAINT, new Color(255, 205, 210));
            SummaryCard scTrips = new SummaryCard("trips", "Trips", T_TRIP, new Color(178, 235, 242));
            summaryCards.put("drivers", scDrivers);
            summaryCards.put("vehicles", scVehicles);
            summaryCards.put("maintenance", scMaint);
            summaryCards.put("trips", scTrips);
            grid.add(scDrivers); grid.add(scVehicles); grid.add(scMaint); grid.add(scTrips);
        } else if ("dispatcher".equals(role)) {
            SummaryCard scVehicles = new SummaryCard("vehicles", "Vehicles", T_VEHICLE, new Color(200, 238, 230));
            SummaryCard scTrips = new SummaryCard("trips", "Trips", T_TRIP, new Color(178, 235, 242));
            SummaryCard scRoutes = new SummaryCard("routes", "Routes", T_ROUTE, new Color(225, 245, 254));
            SummaryCard scTickets = new SummaryCard("tickets", "Tickets", T_TICKET, new Color(255, 224, 178));
            SummaryCard scMaint = new SummaryCard("maintenance", "Maintenance", T_MAINT, new Color(255, 205, 210));
            summaryCards.put("vehicles", scVehicles);
            summaryCards.put("trips", scTrips);
            summaryCards.put("routes", scRoutes);
            summaryCards.put("tickets", scTickets);
            summaryCards.put("maintenance", scMaint);
            grid.add(scVehicles); grid.add(scTrips); grid.add(scRoutes); grid.add(scTickets); grid.add(scMaint);
        } else {
            SummaryCard scDrivers = new SummaryCard("drivers", "Drivers", T_DRIVER, new Color(178, 223, 219));
            SummaryCard scVehicles = new SummaryCard("vehicles", "Vehicles", T_VEHICLE, new Color(200, 238, 230));
            SummaryCard scTrips = new SummaryCard("trips", "Trips", T_TRIP, new Color(178, 235, 242));
            SummaryCard scTickets = new SummaryCard("tickets", "Tickets", T_TICKET, new Color(255, 224, 178));
            SummaryCard scRoutes = new SummaryCard("routes", "Routes", T_ROUTE, new Color(225, 245, 254));
            SummaryCard scMaint = new SummaryCard("maintenance", "Maintenance", T_MAINT, new Color(255, 205, 210));
            summaryCards.put("drivers", scDrivers);
            summaryCards.put("vehicles", scVehicles);
            summaryCards.put("trips", scTrips);
            summaryCards.put("tickets", scTickets);
            summaryCards.put("routes", scRoutes);
            summaryCards.put("maintenance", scMaint);
            grid.add(scDrivers); grid.add(scVehicles); grid.add(scTrips);
            grid.add(scTickets); grid.add(scRoutes); grid.add(scMaint);
        }

        JPanel centerWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerWrap.setOpaque(false);
        centerWrap.add(grid);
        p.add(centerWrap, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.setOpaque(false);
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> refreshSummaryCounts());
        south.add(refresh);
        p.add(south, BorderLayout.SOUTH);

        return p;
    }

    // SummaryCard component (clickable)
    private class SummaryCard extends JPanel {
        private final JLabel lblNumber = new JLabel("0", SwingConstants.CENTER);
        private final String linkedPanelKey;
        private final String dbTable;

        SummaryCard(String key, String title, String dbTable, Color baseColor) {
            this.dbTable = dbTable;
            this.linkedPanelKey = key;

            setLayout(new BorderLayout());
            setBackground(baseColor);
            setPreferredSize(new Dimension(220, 120));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200)),
                    BorderFactory.createEmptyBorder(12, 12, 12, 12)
            ));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            JLabel lblTitle = new JLabel(title, SwingConstants.LEFT);
            lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lblTitle.setForeground(Color.DARK_GRAY);

            lblNumber.setFont(new Font("Segoe UI", Font.BOLD, 28));
            lblNumber.setForeground(Color.BLACK);

            add(lblTitle, BorderLayout.NORTH);
            add(lblNumber, BorderLayout.CENTER);

            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { setBackground(baseColor.brighter()); }
                public void mouseExited(MouseEvent e) { setBackground(baseColor); }
                public void mouseClicked(MouseEvent e) {
                    // create/refresh target panel so Back works
                    Component panel = null;
                    switch (linkedPanelKey) {
                        case "drivers":
                            panel = createPanelInstance(DriverPanel.class, "drivers", true);
                            break;
                        case "vehicles":
                            panel = createPanelInstance(VehiclePanel.class, "vehicles", false);
                            break;
                        case "trips":
                            panel = createPanelInstance(TripPanel.class, "trips", false);
                            break;
                        case "routes":
                            panel = createPanelInstance(RoutePanel.class, "routes", false);
                            break;
                        case "tickets":
                            panel = createPanelInstance(TicketPanel.class, "tickets", false);
                            break;
                        case "maintenance":
                            panel = createPanelInstance(MaintenancePanel.class, "maintenance", false);
                            break;
                        default:
                            break;
                    }
                    if (panel != null) addPanelToContent(linkedPanelKey, panel);
                    cardLayout.show(content, linkedPanelKey);
                    refreshPanel(linkedPanelKey);
                }
            });
        }

        void setCount(int n) { lblNumber.setText(String.valueOf(n)); }
        String getDbTable() { return dbTable; }
    }

    private JPanel createProfilePanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JLabel("Profile", SwingConstants.CENTER), BorderLayout.NORTH);
        JTextArea ta = new JTextArea();
        ta.setEditable(false);
        if ("driver".equalsIgnoreCase(role) && username != null) {
            try (Connection c = DBConnection.getConnection();
                 PreparedStatement ps = c.prepareStatement("SELECT DriverID, Name, Phone, LicenseNumber FROM driver WHERE username = ?")) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        ta.setText("DriverID: " + rs.getInt("DriverID") + "\n" +
                                   "Name: " + rs.getString("Name") + "\n" +
                                   "Phone: " + rs.getString("Phone") + "\n" +
                                   "License: " + rs.getString("LicenseNumber") + "\n" +
                                   "Username: " + username + "\n" +
                                   "Role: Driver");
                    } else {
                        ta.setText("Driver profile not found for username: " + username);
                    }
                }
            } catch (Exception ex) {
                ta.setText("Error loading profile: " + ex.getMessage());
            }
        } else {
            ta.setText("Profile area.");
        }
        ta.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        p.add(new JScrollPane(ta), BorderLayout.CENTER);
        return p;
    }

    // refresh counts
    private void refreshSummaryCounts() {
        SwingUtilities.invokeLater(() -> {
            try (Connection conn = DBConnection.getConnection(); Statement st = conn.createStatement()) {
                for (Map.Entry<String, SummaryCard> e : summaryCards.entrySet()) {
                    SummaryCard sc = e.getValue();
                    int count = 0;
                    String tbl = sc.getDbTable();
                    if (tbl == null) { sc.setCount(0); continue; }
                    try (ResultSet rs = st.executeQuery("SELECT COUNT(*) AS c FROM " + tbl)) {
                        if (rs.next()) count = rs.getInt("c");
                    } catch (Exception ignore) { count = 0; }
                    sc.setCount(count);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    // attempt to call common refresh methods on panels
    private void refreshPanel(String panelKey) {
        Component comp = panelsMap.get(panelKey);
        if (comp == null) return;
        String[] methodNames = {"refresh", "refreshData", "refreshTable", "loadData", "loadAssignedTrips", "loadTrips", "load"};
        for (String mname : methodNames) {
            try {
                Method m = comp.getClass().getMethod(mname);
                if (m != null) { m.invoke(comp); return; }
            } catch (NoSuchMethodException ignore) {}
            catch (Exception ex) { ex.printStackTrace(); }
        }
    }

    private Component placeholder(String msg) {
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JLabel(msg, SwingConstants.CENTER), BorderLayout.CENTER);
        return p;
    }

    // show small popup for the logged-in driver
    private void showLoggedInDriverProfilePopup() throws Exception {
        if (!"driver".equalsIgnoreCase(role) || username == null) return;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT DriverID, Name, Phone, LicenseNumber FROM driver WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String info = "DriverID: " + rs.getInt("DriverID") + "\n"
                            + "Name: " + rs.getString("Name") + "\n"
                            + "Phone: " + rs.getString("Phone") + "\n"
                            + "License: " + rs.getString("LicenseNumber") + "\n";
                    JOptionPane.showMessageDialog(this, info, "Welcome " + username, JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (SQLException ex) {
            // ignore popup if DB issue
        }
    }

    // Public helper for panels to go back to dashboard
    public void showDashboardHome() {
        cardLayout.show(content, "dashboard");
    }
}
