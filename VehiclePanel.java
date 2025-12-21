package com.panels;

import com.form.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

/**
 * VehiclePanel
 * - VehiclePanel() no-arg constructor: safe for reflection-based creation
 * - VehiclePanel(DashboardPanel dashboard, boolean sidebarCollapsed): preferred so Back works
 *
 * Table is non-editable. Exposes refresh() for DashboardPanel to call.
 */
public class VehiclePanel extends JPanel {
    private DefaultTableModel model;
    private JTable table;
    private JTextField txtName, txtIdentifier, txtStatus, txtLocation, txtContact;

    private JButton btnBack;   // top back button

    // optional reference to dashboard so Back button can navigate home
    private final DashboardPanel parent;
    private boolean sidebarCollapsed = false;

    // ---------- Constructors ----------
    // No-arg for reflection / safeCreate - delegates to main constructor
    public VehiclePanel() throws Exception {
        this(null, false);
    }

    // Preferred constructor: pass dashboard so back returns to dashboard
    public VehiclePanel(DashboardPanel parent, boolean sidebarCollapsed) throws Exception {
        this.parent = parent;
        this.sidebarCollapsed = sidebarCollapsed;
        setLayout(new BorderLayout());
        buildTop();
        initUI();
        loadData();
    }
    private void buildTop() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnBack = new JButton("← Back");
        btnBack.setFocusPainted(false);
        btnBack.addActionListener(e -> parent.showDashboardHome());
        top.add(btnBack);
        add(top, BorderLayout.NORTH);
    }

    // ---------- UI ----------
    private void initUI() {
       
//        topBar.add(btnBack);
//        add(topBar, BorderLayout.NORTH);

        // Table and model
        model = new DefaultTableModel(
                new String[]{"VehicleID","Name","Identifier","Status","Location","Contact","AssignedSince","DriverID"}, 0
        ) {
            @Override public boolean isCellEditable(int r,int c){ return false; }
        };

        table = new JTable(model);
        table.setRowHeight(24);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setDefaultEditor(Object.class, null);
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(200, 238, 230));
        header.setForeground(Color.BLACK);
        header.setOpaque(true);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // Form / controls area
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        txtName = new JTextField(10);
        txtIdentifier = new JTextField(8);
        txtStatus = new JTextField(8);
        txtLocation = new JTextField(10);
        txtContact = new JTextField(8);

        JButton btnAdd = new JButton("Add");
        JButton btnEdit = new JButton("Edit");
        JButton btnDelete = new JButton("Delete");
        JButton btnRefresh = new JButton("Refresh");

        // style form buttons similar to other panels
        btnAdd.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnEdit.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnDelete.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnRefresh.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        form.add(new JLabel("Name:")); form.add(txtName);
        form.add(new JLabel("ID:")); form.add(txtIdentifier);
        form.add(new JLabel("Status:")); form.add(txtStatus);
        form.add(new JLabel("Location:")); form.add(txtLocation);
        form.add(new JLabel("Contact:")); form.add(txtContact);

        form.add(btnAdd); form.add(btnEdit); form.add(btnDelete); form.add(btnRefresh);

        add(form, BorderLayout.SOUTH);

        // ---------- Actions ----------
        btnAdd.addActionListener(e -> {
            try { insertVehicle(); loadData(); clearForm(); }
            catch (Exception ex) { ex.printStackTrace(); showError(ex); }
        });

        btnEdit.addActionListener(e -> {
            try { updateVehicle(); loadData(); clearForm(); }
            catch (Exception ex) { ex.printStackTrace(); showError(ex); }
        });

        btnDelete.addActionListener(e -> {
            try { deleteVehicle(); loadData(); clearForm(); }
            catch (Exception ex) { ex.printStackTrace(); showError(ex); }
        });

        btnRefresh.addActionListener(e -> {
            try { loadData(); } catch (Exception ex) { ex.printStackTrace(); showError(ex); }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0) {
                txtName.setText(String.valueOf(model.getValueAt(r,1)));
                txtIdentifier.setText(String.valueOf(model.getValueAt(r,2)));
                txtStatus.setText(String.valueOf(model.getValueAt(r,3)));
                txtLocation.setText(String.valueOf(model.getValueAt(r,4)));
                txtContact.setText(String.valueOf(model.getValueAt(r,5)));
            }
        });
    }

    // ---------- Helpers / DB operations ----------
    public void refresh() { // allow dashboard to refresh this panel
        try { loadData(); } catch (Exception ex) { showError(ex); }
    }

    private void clearForm() {
        txtName.setText("");
        txtIdentifier.setText("");
        txtStatus.setText("");
        txtLocation.setText("");
        txtContact.setText("");
    }

    private void loadData() throws Exception {
        model.setRowCount(0);
        String sql = "SELECT VehicleID, Name, Identifier, Status, Location, Contact, AssignedSince, DriverID FROM Vehicle ORDER BY VehicleID ASC";
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("VehicleID"),
                        rs.getString("Name"),
                        rs.getString("Identifier"),
                        rs.getString("Status"),
                        rs.getString("Location"),
                        rs.getString("Contact"),
                        rs.getDate("AssignedSince"),
                        rs.getObject("DriverID")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void insertVehicle() throws Exception {
        String sql = "INSERT INTO Vehicle(Name, Identifier, Status, Location, Contact) VALUES(?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtName.getText().trim());
            ps.setString(2, txtIdentifier.getText().trim());
            ps.setString(3, txtStatus.getText().trim());
            ps.setString(4, txtLocation.getText().trim());
            ps.setString(5, txtContact.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Vehicle added");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void updateVehicle() throws Exception {
        int r = table.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this,"Select row"); return; }
        int id = (int) model.getValueAt(r,0);
        String sql = "UPDATE Vehicle SET Name=?, Identifier=?, Status=?, Location=?, Contact=? WHERE VehicleID=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtName.getText().trim());
            ps.setString(2, txtIdentifier.getText().trim());
            ps.setString(3, txtStatus.getText().trim());
            ps.setString(4, txtLocation.getText().trim());
            ps.setString(5, txtContact.getText().trim());
            ps.setInt(6, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Vehicle updated");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void deleteVehicle() throws Exception {
        int r = table.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this,"Select row"); return; }
        int id = (int) model.getValueAt(r,0);
        if (JOptionPane.showConfirmDialog(this, "Delete vehicle?", "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        String sql = "DELETE FROM Vehicle WHERE VehicleID=?";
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

    private void showError(Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
    }

    // Expose back button if Dashboard needs to attach extra behavior
    public JButton getBackButton() { return btnBack; }
}
