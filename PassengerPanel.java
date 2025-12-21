package com.panels;

import com.form.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class PassengerPanel extends JPanel {
    private DefaultTableModel model;
    private JTable table;
    private JTextField txtFullname, txtPhone, txtEmail, txtAddress, txtPassword;

    public PassengerPanel() throws Exception {
        setLayout(new BorderLayout());
        initUI();
        loadData();
    }

    private void initUI(){
        model = new DefaultTableModel(new String[]{"id","fullname","phone","email","address"},0){
            @Override public boolean isCellEditable(int r,int c){return false;}
        };
        table = new JTable(model); table.setRowHeight(24);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtFullname = new JTextField(10); txtPhone = new JTextField(8); txtEmail = new JTextField(12); txtAddress = new JTextField(12); txtPassword = new JTextField(8);
        JButton btnAdd = new JButton("Add"), btnEdit = new JButton("Edit"), btnDelete = new JButton("Delete"), btnRefresh = new JButton("Refresh");
        form.add(new JLabel("Name:")); form.add(txtFullname);
        form.add(new JLabel("Phone:")); form.add(txtPhone);
        form.add(new JLabel("Email:")); form.add(txtEmail);
        form.add(new JLabel("Address:")); form.add(txtAddress);
        form.add(btnAdd); form.add(btnEdit); form.add(btnDelete); form.add(btnRefresh);
        add(form, BorderLayout.SOUTH);

        btnAdd.addActionListener(e->{ try {
			insertPassenger();
		} catch (Exception e1) {
			
			e1.printStackTrace();
		} try {
			loadData();
		} catch (Exception e1) {
			
			e1.printStackTrace();
		} clearForm(); });
        btnEdit.addActionListener(e->{ try {
			updatePassenger();
		} catch (Exception e1) {
			
			e1.printStackTrace();
		} try {
			loadData();
		} catch (Exception e1) {
			
			e1.printStackTrace();
		} clearForm(); });
        btnDelete.addActionListener(e->{ try {
			deletePassenger();
		} catch (Exception e1) {
			
			e1.printStackTrace();
		} try {
			loadData();
		} catch (Exception e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		} clearForm(); });
        btnRefresh.addActionListener(e-> {
			try {
				loadData();
			} catch (Exception e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		});

        table.getSelectionModel().addListSelectionListener(e->{
            int r = table.getSelectedRow();
            if (r>=0){
                txtFullname.setText(String.valueOf(model.getValueAt(r,1)));
                txtPhone.setText(String.valueOf(model.getValueAt(r,2)));
                txtEmail.setText(String.valueOf(model.getValueAt(r,3)));
                txtAddress.setText(String.valueOf(model.getValueAt(r,4)));
            }
        });
    }

    private void clearForm(){ txtFullname.setText(""); txtPhone.setText(""); txtEmail.setText(""); txtAddress.setText(""); txtPassword.setText(""); }

    private void loadData() throws Exception{
        model.setRowCount(0);
        String sql = "SELECT id, fullname, phone, email, address FROM passengers ORDER BY id DESC";
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()){
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("fullname"),
                    rs.getString("phone"),
                    rs.getString("email"),
                    rs.getString("address")
                });
            }
        } catch (SQLException ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private void insertPassenger() throws Exception{
        String sql = "INSERT INTO passengers(fullname, phone, email, address, password) VALUES(?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtFullname.getText().trim());
            ps.setString(2, txtPhone.getText().trim());
            ps.setString(3, txtEmail.getText().trim());
            ps.setString(4, txtAddress.getText().trim());
            ps.setString(5, txtPassword.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this,"Passenger added");
        } catch (SQLException ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private void updatePassenger() throws Exception{
        int r = table.getSelectedRow(); if (r<0){ JOptionPane.showMessageDialog(this,"Select row"); return; }
        int id = (int) model.getValueAt(r,0);
        String sql = "UPDATE passengers SET fullname=?, phone=?, email=?, address=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txtFullname.getText().trim());
            ps.setString(2, txtPhone.getText().trim());
            ps.setString(3, txtEmail.getText().trim());
            ps.setString(4, txtAddress.getText().trim());
            ps.setInt(5, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this,"Updated");
        } catch (SQLException ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private void deletePassenger() throws Exception{
        int r = table.getSelectedRow(); if (r<0){ JOptionPane.showMessageDialog(this,"Select row"); return; }
        int id = (int) model.getValueAt(r,0);
        if (JOptionPane.showConfirmDialog(this,"Delete passenger?","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        String sql = "DELETE FROM passengers WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) { ps.setInt(1,id); ps.executeUpdate(); JOptionPane.showMessageDialog(this,"Deleted"); }
        catch (SQLException ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }
}
