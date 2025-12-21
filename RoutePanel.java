package com.panels;

import com.form.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class RoutePanel extends JPanel {

    private DefaultTableModel model;
    private JTable table;
    private JTextField txtStart, txtEnd, txtDistance;
    private final DashboardPanel parent;

    public RoutePanel(DashboardPanel parent) throws Exception {
    	this.parent = parent;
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

        // ----------------------------------------------------

        model = new DefaultTableModel(new String[]{"RouteID","StartPoint","EndPoint","Distance","CreatedAt"},0){
            @Override public boolean isCellEditable(int r,int c){return false;}
        };
        table = new JTable(model); 
        table.setRowHeight(24);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtStart = new JTextField(10);
        txtEnd = new JTextField(10);
        txtDistance = new JTextField(6);

        JButton btnAdd = new JButton("Add");
        JButton btnEdit = new JButton("Edit");
        JButton btnDelete = new JButton("Delete");
        JButton btnRefresh = new JButton("Refresh");

        form.add(new JLabel("Start:")); form.add(txtStart);
        form.add(new JLabel("End:")); form.add(txtEnd);
        form.add(new JLabel("Distance:")); form.add(txtDistance);
        form.add(btnAdd); form.add(btnEdit); form.add(btnDelete); form.add(btnRefresh);

        add(form, BorderLayout.SOUTH);

        btnAdd.addActionListener(e->{ 
            insertRoute(); 
            try { loadData(); } catch (Exception ex) { ex.printStackTrace(); }
            clearForm(); 
        });

        btnEdit.addActionListener(e->{ 
            updateRoute(); 
            try { loadData(); } catch (Exception ex) { ex.printStackTrace(); }
            clearForm(); 
        });

        btnDelete.addActionListener(e->{ 
            try { deleteRoute(); } catch (Exception ex) { ex.printStackTrace(); }
            try { loadData(); } catch (Exception ex) { ex.printStackTrace(); }
            clearForm(); 
        });

        btnRefresh.addActionListener(e->{
            try { loadData(); } catch (Exception ex) { ex.printStackTrace(); }
        });

        table.getSelectionModel().addListSelectionListener(e->{
            int r = table.getSelectedRow();
            if(r>=0){
                txtStart.setText(String.valueOf(model.getValueAt(r,1)));
                txtEnd.setText(String.valueOf(model.getValueAt(r,2)));
                txtDistance.setText(String.valueOf(model.getValueAt(r,3)));
            }
        });
    }

    private void clearForm(){
        txtStart.setText("");
        txtEnd.setText("");
        txtDistance.setText("");
    }

    private void loadData() throws Exception{
        model.setRowCount(0);
        String sql = "SELECT RouteID, StartPoint, EndPoint, Distance, CreatedAt FROM Route ORDER BY RouteID ASC";

        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)){
            
            while(rs.next()){
                model.addRow(new Object[]{
                    rs.getInt("RouteID"),
                    rs.getString("StartPoint"),
                    rs.getString("EndPoint"),
                    rs.getDouble("Distance"),
                    rs.getTimestamp("CreatedAt")
                });
            }

        } catch (SQLException ex){
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void insertRoute(){
        String sql = "INSERT INTO Route(StartPoint, EndPoint, Distance) VALUES(?,?,?)";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, txtStart.getText().trim());
            ps.setString(2, txtEnd.getText().trim());
            ps.setDouble(3, Double.parseDouble(txtDistance.getText().trim()));
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,"Route added");

        } catch (Exception ex){
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void updateRoute(){
        int r = table.getSelectedRow(); 
        if(r<0){
            JOptionPane.showMessageDialog(this,"Select row");
            return;
        }

        int id = (int) model.getValueAt(r,0);
        String sql = "UPDATE Route SET StartPoint=?, EndPoint=?, Distance=? WHERE RouteID=?";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, txtStart.getText().trim());
            ps.setString(2, txtEnd.getText().trim());
            ps.setDouble(3, Double.parseDouble(txtDistance.getText().trim()));
            ps.setInt(4, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,"Updated");

        } catch (Exception ex){
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void deleteRoute() throws Exception{
        int r = table.getSelectedRow();
        if(r<0){
            JOptionPane.showMessageDialog(this,"Select row");
            return;
        }

        int id = (int) model.getValueAt(r,0);
        if (JOptionPane.showConfirmDialog(this,"Delete route?","Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM Route WHERE RouteID=?";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            
            ps.setInt(1,id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this,"Deleted");

        } catch (SQLException ex){
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
