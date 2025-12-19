package com.form;

import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.swing.*;

import com.panels.DashboardPanel;

public class LoginForm extends JFrame {
    private JTextField txtUser;
    private JPasswordField txtPass;

    public LoginForm() {
        setTitle("Transport Assistant - Login");
        setSize(420, 240);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        initUI();
    }

    private void initUI() {

        // ===== Main Panel Styling =====
        JPanel main = new JPanel(new BorderLayout());
        main.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        main.setBackground(new Color(245, 248, 250));
        setContentPane(main);

        // ===== Title =====
        JLabel title = new JLabel("User Login", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(25, 118, 211));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
        main.add(title, BorderLayout.NORTH);

        // ===== Form Panel =====
        JPanel p = new JPanel(new GridLayout(2, 2, 10, 15));
        p.setOpaque(false);

        JLabel lblUser = new JLabel("Username:");
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        txtUser = new JTextField();
        styleField(txtUser);

        JLabel lblPass = new JLabel("Password:");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        txtPass = new JPasswordField();
        styleField(txtPass);

        p.add(lblUser);
        p.add(txtUser);
        p.add(lblPass);
        p.add(txtPass);

        main.add(p, BorderLayout.CENTER);

        // ===== Buttons =====
        JButton btnLogin = new JButton("Login");
        JButton btnCancel = new JButton("Cancel");

        styleButton(btnLogin, new Color(25, 118, 211));
        styleButton(btnCancel, new Color(220, 53, 69));

        JPanel bp = new JPanel();
        bp.setOpaque(false);
        bp.add(btnLogin);
        bp.add(btnCancel);

        main.add(bp, BorderLayout.SOUTH);

        // ===== ENTER KEY triggers doLogin() =====
        getRootPane().setDefaultButton(btnLogin);

        // Also trigger login when pressing Enter in text fields
        txtUser.addActionListener(e -> btnLogin.doClick());
        txtPass.addActionListener(e -> btnLogin.doClick());

        // ===== Button Actions =====
        btnLogin.addActionListener(e -> {
            try {
                doLogin();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
                ex.printStackTrace();
            }
        });

        btnCancel.addActionListener(e -> System.exit(0));
    }

    // ========== UI Helper Methods ==========
    private void styleField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180), 1, true),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setPreferredSize(new Dimension(120, 35));
        btn.setFocusPainted(false);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBorder(BorderFactory.createLineBorder(bg, 1, true));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // ========== LOGIN LOGIC (unchanged) ==========
    private void doLogin() throws Exception {
        String uname = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());

        if (uname.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter username/password");
            return;
        }

        Connection c = DBConnection.getConnection();

        // 1) Check admin/dispatcher
        String sql1 = "SELECT id, role, password FROM users WHERE username=?";
        PreparedStatement ps1 = c.prepareStatement(sql1);
        ps1.setString(1, uname);
        ResultSet rs1 = ps1.executeQuery();

        if (rs1.next()) {
            if (!pass.equals(rs1.getString("password"))) {
                JOptionPane.showMessageDialog(this, "Invalid password");
                return;
            }

            dispose();
            new DashboardPanel(rs1.getInt("id"), rs1.getString("role").toLowerCase()).setVisible(true);
            return;
        }

        // 2) Check driver
        String sql2 = "SELECT DriverID, password FROM Driver WHERE username=?";
        PreparedStatement ps2 = c.prepareStatement(sql2);
        ps2.setString(1, uname);
        ResultSet rs2 = ps2.executeQuery();

        if (rs2.next()) {
            if (!pass.equals(rs2.getString("password"))) {
                JOptionPane.showMessageDialog(this, "Invalid password");
                return;
            }

            dispose();
            new DashboardPanel(rs2.getInt("DriverID"), "driver").setVisible(true);
            return;
        }

        JOptionPane.showMessageDialog(this, "User not found!");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
