package dairyproject1;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
public class LoginUI {
    public static void main(String[] args) {
        JFrame f = new JFrame("Admin Login");
        JPanel bg = new JPanel();
        bg.setLayout(null);
        bg.setBackground(new Color(241, 245, 249));
        JPanel card = new JPanel();
        card.setLayout(null);
        card.setBackground(Color.WHITE);
        card.setBounds(100, 40, 320, 260);
        JLabel title = new JLabel("Admin Login");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(30, 41, 59));
        title.setBounds(90, 15, 200, 30);
        JLabel l1 = new JLabel("Username");
        JLabel l2 = new JLabel("Password");
        l1.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        l2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        l1.setBounds(30, 70, 100, 25);
        l2.setBounds(30, 120, 100, 25);
        JTextField user = new JTextField();
        JPasswordField pass = new JPasswordField();
        user.setBounds(120, 70, 150, 30);
        pass.setBounds(120, 120, 150, 30);
        user.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pass.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JButton login = new JButton("Login");
        login.setBounds(100, 180, 120, 35);
        login.setBackground(new Color(37, 99, 235));
        login.setForeground(Color.WHITE);
        login.setFocusPainted(false);
        login.setFont(new Font("Segoe UI", Font.BOLD, 14));
        login.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                login.setBackground(new Color(29, 78, 216));
            }
            public void mouseExited(MouseEvent e) {
                login.setBackground(new Color(37, 99, 235));
            }
        });
        card.add(title);
        card.add(l1); card.add(user);
        card.add(l2); card.add(pass);
        card.add(login);
        bg.add(card);
        f.add(bg);
        f.setSize(500, 350);
        f.setLocationRelativeTo(null);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setVisible(true);
        login.addActionListener(e -> {
            try {
                Connection conn = DBConnection.getConnection();

                if (conn == null) {
                    JOptionPane.showMessageDialog(f, "DB Connection Failed ❌");
                    return;
                }
                PreparedStatement ps = conn.prepareStatement(
                        "SELECT * FROM users WHERE username=? AND password=?"
                );
                ps.setString(1, user.getText());
                ps.setString(2, new String(pass.getPassword()));
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    JOptionPane.showMessageDialog(f, "Login Success ✅");
                    f.dispose();
                    new Dashboard();
                } else {
                    JOptionPane.showMessageDialog(f, "Invalid Login ❌");
                }
                conn.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }
}