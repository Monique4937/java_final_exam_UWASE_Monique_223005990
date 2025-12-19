package com.panels;

import com.form.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

/**
 * DriverPanel:
 * - Back button on top returns to dashboard (calls parent.showDashboardHome()).
 * - Delete button visible only when isAdmin == true (passed from Dashboard).
 */
public class DriverPanel extends JPanel {
    private DefaultTableModel model;
    private JTable table;
    private JTextField txtName, txtPhone, txtLicense, txtUsername;
    private JButton btnAdd, btnUpdate, btnDelete, btnRefresh;
    private final DashboardPanel parent;
    private final boolean isAdmin;

    public DriverPanel(DashboardPanel parent, boolean isAdmin) throws Exception {
        this.parent = parent;
        this.isAdmin = isAdmin;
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

    private void initUI() {
        model = new DefaultTableModel(new String[]{"DriverID","Name","Phone","LicenseNumber","Username","CreatedAt"}, 0) {
            @Override public boolean isCellEditable(int r,int c){ return false; }
        };
        table = new JTable(model);
        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setDefaultEditor(Object.class, null);
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(200, 238, 230));
        header.setForeground(Color.BLACK);
        header.setOpaque(true);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // form / controls
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        txtName = new JTextField(12);
        txtPhone = new JTextField(10);
        txtLicense = new JTextField(10);
        txtUsername = new JTextField(10);

        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnRefresh = new JButton("Refresh");

        form.add(new JLabel("Name:")); form.add(txtName);
        form.add(new JLabel("Phone:")); form.add(txtPhone);
        form.add(new JLabel("License:")); form.add(txtLicense);
        form.add(new JLabel("Username:")); form.add(txtUsername);

        form.add(btnAdd); form.add(btnUpdate);
        // only show delete for admin
        form.add(btnDelete);
        form.add(btnRefresh);
        add(form, BorderLayout.SOUTH);

        btnDelete.setVisible(isAdmin);

        // Actions
        btnAdd.addActionListener(e -> {
            try { insertDriver(); loadData(); clearForm(); } catch (Exception ex) { showError(ex); }
        });
        btnUpdate.addActionListener(e -> {
            try { updateDriver(); loadData(); clearForm(); } catch (Exception ex) { showError(ex); }
        });
        btnDelete.addActionListener(e -> {
            try { deleteDriver(); loadData(); clearForm(); } catch (Exception ex) { showError(ex); }
        });
        btnRefresh.addActionListener(e -> {
            try { loadData(); } catch (Exception ex) { showError(ex); }
        });

        // selection -> populate form
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0) {
                txtName.setText(String.valueOf(model.getValueAt(r,1)));
                txtPhone.setText(String.valueOf(model.getValueAt(r,2)));
                txtLicense.setText(String.valueOf(model.getValueAt(r,3)));
                txtUsername.setText(String.valueOf(model.getValueAt(r,4)));
            }
        });
    }

    private void clearForm(){
        txtName.setText("");
        txtPhone.setText("");
        txtLicense.setText("");
        txtUsername.setText("");
    }

    // newest first
    public void loadData() throws Exception {
        model.setRowCount(0);
        String sql = "SELECT DriverID, Name, Phone, LicenseNumber, username, CreatedAt FROM driver ORDER BY DriverID ASC";
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()){
                model.addRow(new Object[]{
                        rs.getInt("DriverID"),
                        rs.getString("Name"),
                        rs.getString("Phone"),
                        rs.getString("LicenseNumber"),
                        rs.getString("username"),
                        rs.getTimestamp("CreatedAt")
                });
            }
        }
    }

    private void insertDriver() throws Exception {
        String n = txtName.getText().trim();
        String p = txtPhone.getText().trim();
        String l = txtLicense.getText().trim();
        String u = txtUsername.getText().trim();
        if (n.isEmpty() || u.isEmpty()) { JOptionPane.showMessageDialog(this, "Name and username required"); return; }

        String sql = "INSERT INTO driver(Name, Phone, LicenseNumber, username, password) VALUES(?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, n);
            ps.setString(2, p.isEmpty() ? null : p);
            ps.setString(3, l.isEmpty() ? null : l);
            ps.setString(4, u);
            ps.setString(5, "changeme");
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Driver added");
        }
    }

    private void updateDriver() throws Exception {
        int r = table.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Select a row"); return; }
        int id = (int) model.getValueAt(r, 0);
        String n = txtName.getText().trim();
        String p = txtPhone.getText().trim();
        String l = txtLicense.getText().trim();
        String u = txtUsername.getText().trim();
        if (n.isEmpty() || u.isEmpty()) { JOptionPane.showMessageDialog(this, "Name and username required"); return; }

        String sql = "UPDATE driver SET Name=?, Phone=?, LicenseNumber=?, username=? WHERE DriverID=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, n);
            ps.setString(2, p.isEmpty() ? null : p);
            ps.setString(3, l.isEmpty() ? null : l);
            ps.setString(4, u);
            ps.setInt(5, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Driver updated");
        }
    }

    private void deleteDriver() throws Exception {
        if (!isAdmin) {
            JOptionPane.showMessageDialog(this, "Only admin can delete drivers.");
            return;
        }
        int r = table.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Select a row"); return; }
        int id = (int) model.getValueAt(r, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete driver?", "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        String sql = "DELETE FROM driver WHERE DriverID=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Deleted");
        }
    }

    private void showError(Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
    }

    // allow dashboard to refresh this panel
    public void refresh() {
        try { loadData(); } 
        catch (Exception ex) { showError(ex); }
    }
}
