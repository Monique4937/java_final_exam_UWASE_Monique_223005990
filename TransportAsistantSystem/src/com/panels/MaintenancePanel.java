package com.panels;

import com.form.DBConnection;

import javax.swing.*;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class MaintenancePanel extends JPanel {

    private DefaultTableModel model;
    private JTable table;
    private JComboBox<String> cbVehicle;
    private JTextField txtDesc, txtStatus;
    private JTextField txtRemarks;
    private JLabel lblDate;
    private final DashboardPanel parent;
    private JButton btnAdd, btnEdit, btnDelete, btnRefresh;

    public MaintenancePanel(DashboardPanel parent) throws Exception {
    	this.parent = parent;
        setLayout(new BorderLayout());
        buildTop();
        initUI();
        loadVehicles();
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


        model = new DefaultTableModel(new String[]{
                "MaintenanceID", "Vehicle", "Description", "Date", "Status", "Remarks"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(26);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ---------------- FORM PANEL ----------------
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;

        cbVehicle = new JComboBox<>();
        txtDesc = new JTextField(18);
        txtStatus = new JTextField(10);
        txtRemarks = new JTextField(20);
        lblDate = new JLabel(LocalDate.now().toString()); // auto date

        btnAdd = new JButton("Add");
        btnEdit = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnRefresh = new JButton("Refresh");

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row; form.add(new JLabel("Vehicle:"), gbc);
        gbc.gridx = 1; form.add(cbVehicle, gbc);

        gbc.gridx = 2; form.add(new JLabel("Description:"), gbc);
        gbc.gridx = 3; form.add(txtDesc, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; form.add(new JLabel("Date:"), gbc);
        gbc.gridx = 1; form.add(lblDate, gbc);

        gbc.gridx = 2; form.add(new JLabel("Status:"), gbc);
        gbc.gridx = 3; form.add(txtStatus, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; form.add(new JLabel("Remarks:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; form.add(txtRemarks, gbc);
        gbc.gridwidth = 1;

        row++;
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btns.add(btnAdd); 
        btns.add(btnEdit); 
        btns.add(btnDelete); 
        btns.add(btnRefresh);

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 4; 
        form.add(btns, gbc);

        add(form, BorderLayout.SOUTH);


        btnAdd.addActionListener(e -> {
            insertMaintenance();
            try { loadData(); } catch (Exception ex) { ex.printStackTrace(); }
            clearForm();
        });

        btnEdit.addActionListener(e -> {
            updateMaintenance();
            try { loadData(); } catch (Exception ex) { ex.printStackTrace(); }
            clearForm();
        });

        btnDelete.addActionListener(e -> {
            try { deleteMaintenance(); } catch (Exception ex) { ex.printStackTrace(); }
            try { loadData(); } catch (Exception ex) { ex.printStackTrace(); }
            clearForm();
        });

        btnRefresh.addActionListener(e -> {
            try { loadVehicles(); loadData(); } catch (Exception ex) { ex.printStackTrace(); }
        });

        ListSelectionListener selListener = evt -> {
            int r = table.getSelectedRow();
            if (r >= 0) {
                cbVehicle.setSelectedItem(String.valueOf(model.getValueAt(r, 1)));
                txtDesc.setText(String.valueOf(model.getValueAt(r, 2)));
                lblDate.setText(String.valueOf(model.getValueAt(r, 3)));
                txtStatus.setText(String.valueOf(model.getValueAt(r, 4)));
                txtRemarks.setText(String.valueOf(model.getValueAt(r, 5)));
            }
        };

        table.getSelectionModel().addListSelectionListener(selListener);
    }

    private void clearForm() {
        cbVehicle.setSelectedIndex(-1);
        txtDesc.setText("");
        lblDate.setText(LocalDate.now().toString());
        txtStatus.setText("");
        txtRemarks.setText("");
    }

    public void loadVehicles() throws Exception {
        cbVehicle.removeAllItems();
        String[][] tries = {
                {"Vehicle", "VehicleID", "Name", "Identifier"},
                {"vehicles", "id", "name", "identifier"},
                {"vehicles", "vehicle_id", "name", "identifier"}
        };

        boolean ok = false;
        try (Connection c = DBConnection.getConnection()) {
            for (String[] t : tries) {
                try (Statement st = c.createStatement();
                     ResultSet rs = st.executeQuery(
                             "SELECT " + t[1] + ", " + t[2] + ", " + t[3] + " FROM " + t[0])) {

                    while (rs.next()) {
                        String label = rs.getString(t[2]) + " (" + rs.getString(t[3]) + ")";
                        cbVehicle.addItem(rs.getInt(t[1]) + " : " + label);
                    }
                    ok = true;
                    break;

                } catch (SQLException ignore) {}
            }
        }

        if (!ok) cbVehicle.addItem("1 : Unknown");
    }

    public void loadData() throws Exception {
        model.setRowCount(0);

        String[] tries = {
                "SELECT MaintenanceID, VehicleID, Description, Date, Status, Remarks FROM Maintenance ORDER BY MaintenanceID ASC",
                "SELECT id AS MaintenanceID, vehicle_id AS VehicleID, description AS Description, date AS Date, status AS Status, remarks AS Remarks FROM maintenance_logs ORDER BY id ASC"
        };

        boolean ok = false;

        try (Connection c = DBConnection.getConnection()) {
            for (String q : tries) {
                try (Statement st = c.createStatement();
                     ResultSet rs = st.executeQuery(q)) {

                    while (rs.next()) {
                        model.addRow(new Object[]{
                                rs.getInt("MaintenanceID"),
                                rs.getObject("VehicleID"),
                                rs.getString("Description"),
                                rs.getObject("Date"),
                                rs.getString("Status"),
                                rs.getString("Remarks")
                        });
                    }
                    ok = true;
                    break;

                } catch (SQLException ignore) {}
            }
        }
    }

    private void insertMaintenance() {
        String[] tries = {
                "INSERT INTO Maintenance (VehicleID, Description, Date, Status, Remarks) VALUES (?, ?, CURDATE(), ?, ?)",
                "INSERT INTO maintenance_logs (vehicle_id, description, date, status, remarks) VALUES (?, ?, CURDATE(), ?, ?)"
        };

        try (Connection c = DBConnection.getConnection()) {

            String veh = (String) cbVehicle.getSelectedItem();
            if (veh == null) { JOptionPane.showMessageDialog(this, "Choose vehicle"); return; }

            int vid = Integer.parseInt(veh.split(":")[0].trim());

            boolean ok = false;
            for (String sql : tries) {
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1, vid);
                    ps.setString(2, txtDesc.getText().trim());
                    ps.setString(3, txtStatus.getText().trim());
                    ps.setString(4, txtRemarks.getText().trim());
                    ps.executeUpdate();
                    ok = true;
                    break;
                } catch (SQLException ignore) {}
            }

            JOptionPane.showMessageDialog(this, ok ? "Maintenance logged" : "Insert failed");

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void updateMaintenance() {
        int r = table.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Select row"); return; }

        int id = (int) model.getValueAt(r, 0);

        String[] tries = {
                "UPDATE Maintenance SET VehicleID=?, Description=?, Date=CURDATE(), Status=?, Remarks=? WHERE MaintenanceID=?",
                "UPDATE maintenance_logs SET vehicle_id=?, description=?, date=CURDATE(), status=?, remarks=? WHERE id=?"
        };

        try (Connection c = DBConnection.getConnection()) {

            String veh = (String) cbVehicle.getSelectedItem();
            int vid = Integer.parseInt(veh.split(":")[0].trim());

            boolean ok = false;
            for (String sql : tries) {
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1, vid);
                    ps.setString(2, txtDesc.getText().trim());
                    ps.setString(3, txtStatus.getText().trim());
                    ps.setString(4, txtRemarks.getText().trim());
                    ps.setInt(5, id);
                    ps.executeUpdate();
                    ok = true;
                    break;
                } catch (SQLException ignore) {}
            }

            JOptionPane.showMessageDialog(this, ok ? "Updated" : "Update failed");

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void deleteMaintenance() throws Exception {
        int r = table.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Select row"); return; }

        int id = (int) model.getValueAt(r, 0);

        if (JOptionPane.showConfirmDialog(this, "Delete record?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        String[] tries = {
                "DELETE FROM Maintenance WHERE MaintenanceID=?",
                "DELETE FROM maintenance_logs WHERE id=?"
        };

        try (Connection c = DBConnection.getConnection()) {

            boolean ok = false;
            for (String sql : tries) {
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                    ok = true;
                    break;
                } catch (SQLException ignore) {}
            }

            JOptionPane.showMessageDialog(this, ok ? "Deleted" : "Delete failed");

        }
    }

    public void refreshData() {
        try { loadVehicles(); loadData(); }
        catch (Exception ex) { ex.printStackTrace(); }
    }
}
