package com.panels;

import com.form.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

public class TripPanel extends JPanel {

    private DefaultTableModel model;
    private JTable table;

    private JTextField txtOrder, txtDate, txtStatus, txtTotal, txtPayment, txtNotes;
    private JComboBox<String> cbRoute, cbVehicle;

    private JButton btnBack;

    private DashboardPanel parent;
    private boolean sidebarCollapsed = false;

    // --------- SAFE no-arg constructor (reflection, fallback) ---------
    public TripPanel(DashboardPanel parent) throws Exception {
        this(null, false);
    }

    // --------- Preferred constructor (enables BACK button) ----------
    public TripPanel(DashboardPanel parent, boolean sidebarCollapsed) throws Exception {
        this.parent = parent;
        this.sidebarCollapsed = sidebarCollapsed;
        setLayout(new BorderLayout());
        buildTop();
        initUI();
        loadData();
        loadRoutes();
        loadVehicles();
    }

    private void buildTop() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnBack = new JButton("← Back");
        btnBack.setFocusPainted(false);
        btnBack.addActionListener(e -> parent.showDashboardHome());
        top.add(btnBack);
        add(top, BorderLayout.NORTH);
    }
    
    private void initUI() {

        // ---------- TABLE ----------
        model = new DefaultTableModel(
                new String[]{"TripID", "OrderNumber", "Date", "Status", "TotalAmount", "PaymentMethod", "Notes", "RouteID"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(24);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(200, 238, 230));
        header.setForeground(Color.BLACK);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // ---------- FORM AREA ----------
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));

        txtOrder = new JTextField(8);
        txtDate = new JTextField(8);
        txtStatus = new JTextField(8);
        txtTotal = new JTextField(7);
        txtPayment = new JTextField(8);
        txtNotes = new JTextField(12);

        cbRoute = new JComboBox<>();
        cbVehicle = new JComboBox<>();

        JButton btnAdd = styled("Add Trip");
        JButton btnEdit = styled("Edit");
        JButton btnDelete = styled("Delete");
        JButton btnRefresh = styled("Refresh");
        JButton btnAssign = styled("Assign Vehicle");

        form.add(new JLabel("Order#:")); form.add(txtOrder);
        form.add(new JLabel("Date:")); form.add(txtDate);
        form.add(new JLabel("Status:")); form.add(txtStatus);
        form.add(new JLabel("Total:")); form.add(txtTotal);
        form.add(new JLabel("Payment:")); form.add(txtPayment);
        form.add(new JLabel("Notes:")); form.add(txtNotes);

        form.add(new JLabel("Route:")); form.add(cbRoute);
        form.add(btnAdd); form.add(btnEdit); form.add(btnDelete); form.add(btnRefresh);

        form.add(new JLabel("Vehicle:")); form.add(cbVehicle); 
        form.add(btnAssign);


        form.setPreferredSize(new Dimension(100, 160));
        add(form, BorderLayout.SOUTH);



        // ---------- BUTTON ACTIONS ----------
        btnAdd.addActionListener(e -> { insertTrip(); try{loadData();}catch(Exception ex){ex.printStackTrace();} clearForm(); });
        btnEdit.addActionListener(e -> { updateTrip(); try{loadData();}catch(Exception ex){ex.printStackTrace();} clearForm(); });
        btnDelete.addActionListener(e -> { try{deleteTrip(); loadData();}catch(Exception ex){ex.printStackTrace();} clearForm(); });
        btnRefresh.addActionListener(e -> { try{loadData();}catch(Exception ex){ex.printStackTrace();} });

        btnAssign.addActionListener(e -> {
            try { assignVehicleToTrip(); }
            catch (Exception ex){ ex.printStackTrace(); }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0) {
                txtOrder.setText(String.valueOf(model.getValueAt(r,1)));
                txtDate.setText(String.valueOf(model.getValueAt(r,2)));
                txtStatus.setText(String.valueOf(model.getValueAt(r,3)));
                txtTotal.setText(String.valueOf(model.getValueAt(r,4)));
                txtPayment.setText(String.valueOf(model.getValueAt(r,5)));
                txtNotes.setText(String.valueOf(model.getValueAt(r,6)));
            }
        });
    }

    // Uniform button styling
    private JButton styled(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setFocusPainted(false);
        return b;
    }

    // ------------------------------------------------------------
    // DB + LOGIC
    // ------------------------------------------------------------
    private void clearForm() {
        txtOrder.setText(""); txtDate.setText("");
        txtStatus.setText(""); txtTotal.setText("");
        txtPayment.setText(""); txtNotes.setText("");
    }

    private void loadData() throws Exception {
        model.setRowCount(0);
        String sql = "SELECT TripID, OrderNumber, Date, Status, TotalAmount, PaymentMethod, Notes, RouteID FROM Trip ORDER BY TripID ASC";

        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("TripID"),
                        rs.getString("OrderNumber"),
                        rs.getDate("Date"),
                        rs.getString("Status"),
                        rs.getDouble("TotalAmount"),
                        rs.getString("PaymentMethod"),
                        rs.getString("Notes"),
                        rs.getObject("RouteID")
                });
            }
        }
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

    private void loadVehicles() throws Exception {
        cbVehicle.removeAllItems();
        String sql = "SELECT VehicleID, Name, Identifier FROM Vehicle ORDER BY VehicleID";

        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                cbVehicle.addItem(rs.getInt("VehicleID") + " : " + rs.getString("Name") +
                        " (" + rs.getString("Identifier") + ")");
            }
        }
    }

    private void insertTrip() {
        String sql = "INSERT INTO Trip(OrderNumber, Date, Status, TotalAmount, PaymentMethod, Notes, RouteID) VALUES(?,?,?,?,?,?,?)";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, txtOrder.getText().trim());
            ps.setDate(2, Date.valueOf(txtDate.getText().trim()));
            ps.setString(3, txtStatus.getText().trim());
            ps.setDouble(4, Double.parseDouble(txtTotal.getText().trim()));
            ps.setString(5, txtPayment.getText().trim());
            ps.setString(6, txtNotes.getText().trim());

            String route = (String) cbRoute.getSelectedItem();
            int routeId = route == null ? 0 : Integer.parseInt(route.split(":")[0].trim());
            ps.setInt(7, routeId);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Trip added");

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void updateTrip() {
        int r = table.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Select row"); return; }

        int id = (int) model.getValueAt(r, 0);

        String sql = "UPDATE Trip SET OrderNumber=?, Date=?, Status=?, TotalAmount=?, PaymentMethod=?, Notes=?, RouteID=? WHERE TripID=?";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, txtOrder.getText().trim());
            ps.setDate(2, Date.valueOf(txtDate.getText().trim()));
            ps.setString(3, txtStatus.getText().trim());
            ps.setDouble(4, Double.parseDouble(txtTotal.getText().trim()));
            ps.setString(5, txtPayment.getText().trim());
            ps.setString(6, txtNotes.getText().trim());

            String route = (String) cbRoute.getSelectedItem();
            int routeId = route == null ? 0 : Integer.parseInt(route.split(":")[0].trim());
            ps.setInt(7, routeId);

            ps.setInt(8, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Trip updated");

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void deleteTrip() throws Exception {
        int r = table.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Select row"); return; }

        int id = (int) model.getValueAt(r, 0);

        if (JOptionPane.showConfirmDialog(this, "Delete trip?", "Confirm", JOptionPane.YES_NO_OPTION)
                != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM Trip WHERE TripID=?";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Deleted");

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void assignVehicleToTrip() throws Exception {
        int r = table.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Select trip row first"); return; }

        int tripId = (int) model.getValueAt(r, 0);
        String vehicleSel = (String) cbVehicle.getSelectedItem();

        if (vehicleSel == null) { JOptionPane.showMessageDialog(this, "Select a vehicle"); return; }

        int vehicleId = Integer.parseInt(vehicleSel.split(":")[0].trim());

        String sql = "INSERT INTO vehicle_trip(VehicleID, TripID) VALUES(?,?)";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, vehicleId);
            ps.setInt(2, tripId);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Vehicle assigned to trip");

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    // Provide back button if dashboard wants extra handling
    public JButton getBackButton() { return btnBack; }
}
