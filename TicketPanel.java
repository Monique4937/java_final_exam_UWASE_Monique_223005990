package com.panels;

import com.form.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import java.awt.*;
import java.sql.*;

/**
 * TicketPanel
 * - Supports Back button using DashboardPanel reference
 * - Constructor: TicketPanel(DashboardPanel dashboard, boolean sidebarCollapsed)
 * - Fully integrated navigation similar to VehiclePanel
 */
public class TicketPanel extends JPanel {

    private final DashboardPanel parent;
    private boolean sidebarCollapsed = false;

    private DefaultTableModel model;
    private JTable table;
    private JTextField txtPrice, txtSeat;
    private JComboBox<String> cbRoute;

    private JButton btnBack;

    // -------- Constructors --------
    public TicketPanel() throws Exception {
        this(null, false);
    }

    public TicketPanel(DashboardPanel parent, boolean sidebarCollapsed) throws Exception {
        this.parent = parent;
        this.sidebarCollapsed = sidebarCollapsed;
        setLayout(new BorderLayout());
        buildTop();
        initUI();
        loadData();
        loadRoutes();
    }
    
    private void buildTop() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnBack = new JButton("← Back");
        btnBack.setFocusPainted(false);
        btnBack.addActionListener(e -> parent.showDashboardHome());
        top.add(btnBack);
        add(top, BorderLayout.NORTH);
    }

    // -------- UI SETUP --------
    private void initUI() {


        // -------- TABLE --------
        model = new DefaultTableModel(
                new String[]{"TicketID", "RouteID", "Price", "SeatNumber", "CreatedAt"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(24);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(200, 238, 230));
        header.setForeground(Color.BLACK);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // -------- FORM --------
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));

        cbRoute = new JComboBox<>();
        txtPrice = new JTextField(7);
        txtSeat = new JTextField(7);

        JButton btnAdd = new JButton("Add Ticket");
        JButton btnMap = new JButton("Map Route–Ticket");
        JButton btnDelete = new JButton("Delete");
        JButton btnRefresh = new JButton("Refresh");

        // Style buttons similar to the system
        btnAdd.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnMap.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnDelete.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnRefresh.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        form.add(new JLabel("Route:"));
        form.add(cbRoute);
        form.add(new JLabel("Price:"));
        form.add(txtPrice);
        form.add(new JLabel("Seat:"));
        form.add(txtSeat);

        form.add(btnAdd);
        form.add(btnMap);
        form.add(btnDelete);
        form.add(btnRefresh);

        add(form, BorderLayout.SOUTH);

        // ---------- ACTIONS ----------
        btnAdd.addActionListener(e -> {
            insertTicket();
            try { loadData(); } catch (Exception ex) { ex.printStackTrace(); }
            clearForm();
        });

        btnMap.addActionListener(e -> {
            try { mapRouteTicket(); }
            catch (Exception ex) { ex.printStackTrace(); }
        });

        btnDelete.addActionListener(e -> {
            try { deleteTicket(); loadData(); }
            catch (Exception ex) { ex.printStackTrace(); }
        });

        btnRefresh.addActionListener(e -> {
            try { loadData(); }
            catch (Exception ex) { ex.printStackTrace(); }
        });
    }

    private void clearForm() {
        txtPrice.setText("");
        txtSeat.setText("");
    }

    private void loadRoutes() throws Exception {
        cbRoute.removeAllItems();
        String sql = "SELECT RouteID, CONCAT(StartPoint,' -> ',EndPoint) AS label FROM Route ORDER BY RouteID";

        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                cbRoute.addItem(rs.getInt("RouteID") + " : " + rs.getString("label"));
            }
        }
    }

    private void loadData() throws Exception {
        model.setRowCount(0);
        String sql = "SELECT TicketID, RouteID, Price, SeatNumber, CreatedAt FROM Ticket ORDER BY TicketID ASC";

        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("TicketID"),
                        rs.getInt("RouteID"),
                        rs.getDouble("Price"),
                        rs.getString("SeatNumber"),
                        rs.getTimestamp("CreatedAt")
                });
            }
        }
    }

    private void insertTicket() {
        String sql = "INSERT INTO Ticket(RouteID, Price, SeatNumber) VALUES(?,?,?)";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            String route = (String) cbRoute.getSelectedItem();
            int routeId = Integer.parseInt(route.split(":")[0].trim());

            ps.setInt(1, routeId);
            ps.setDouble(2, Double.parseDouble(txtPrice.getText().trim()));
            ps.setString(3, txtSeat.getText().trim());

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Ticket added");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void mapRouteTicket() throws Exception {
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Select ticket row");
            return;
        }

        int ticketId = (int) model.getValueAt(r, 0);
        String routeSel = (String) cbRoute.getSelectedItem();

        if (routeSel == null) {
            JOptionPane.showMessageDialog(this, "Select route");
            return;
        }

        int routeId = Integer.parseInt(routeSel.split(":")[0].trim());
        String sql = "INSERT INTO route_ticket(RouteID, TicketID) VALUES(?,?)";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, routeId);
            ps.setInt(2, ticketId);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Mapped route <-> ticket");
        }
    }

    private void deleteTicket() throws Exception {
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Select row");
            return;
        }

        int ticketId = (int) model.getValueAt(r, 0);

        if (JOptionPane.showConfirmDialog(this,
                "Delete ticket?", "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
            return;

        String sql = "DELETE FROM Ticket WHERE TicketID=?";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, ticketId);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Deleted");
        }
    }

    // Allow Dashboard to attach behaviors if needed
    public JButton getBackButton() { return btnBack; }
}
