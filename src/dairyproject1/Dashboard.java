package dairyproject1;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
public class Dashboard {
    JFrame f;
    JTable table;
    DefaultTableModel model;
    JTextField nameField, breedField, milkField, idField;
    JLabel totalCows, avgMilk;
    public Dashboard() {
        f = new JFrame("Admin Dashboard");
        f.getContentPane().setBackground(new Color(241, 245, 249));
        f.setLayout(null);
        JPanel side = new JPanel();
        side.setBackground(new Color(30, 41, 59));
        side.setBounds(0, 0, 180, 550);
        side.setLayout(null);
        JLabel logo = new JLabel("ADMIN");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setBounds(40, 20, 100, 30);
        JButton viewBtn = sideBtn("View Cows", 120);
        JButton historyBtn = sideBtn("History", 170);
        side.add(logo);
        side.add(viewBtn);
        side.add(historyBtn);
        JLabel header = new JLabel("Dairy Management - Admin Panel");
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setBounds(200, 20, 400, 30);
        JPanel card1 = cardPanel(200, 70);
        JPanel card2 = cardPanel(380, 70);
        totalCows = new JLabel("0");
        totalCows.setFont(new Font("Segoe UI", Font.BOLD, 22));
        avgMilk = new JLabel("0");
        avgMilk.setFont(new Font("Segoe UI", Font.BOLD, 22));
        card1.add(new JLabel("Total Cows"));
        card1.add(totalCows);
        card2.add(new JLabel("Avg Milk"));
        card2.add(avgMilk);
        JPanel form = new JPanel();
        form.setLayout(null);
        form.setBackground(Color.WHITE);
        form.setBounds(200, 160, 300, 300);
        JLabel l1 = new JLabel("ID");
        JLabel l2 = new JLabel("Name");
        JLabel l3 = new JLabel("Breed");
        JLabel l4 = new JLabel("Milk");
        l1.setBounds(20, 20, 100, 25);
        l2.setBounds(20, 60, 100, 25);
        l3.setBounds(20, 100, 100, 25);
        l4.setBounds(20, 140, 100, 25);
        idField = new JTextField();
        nameField = new JTextField();
        breedField = new JTextField();
        milkField = new JTextField();
        idField.setBounds(100, 20, 150, 25);
        nameField.setBounds(100, 60, 150, 25);
        breedField.setBounds(100, 100, 150, 25);
        milkField.setBounds(100, 140, 150, 25);
        JButton add = mainBtn("Add", 180);
        JButton update = mainBtn("Update", 210);
        JButton delete = mainBtn("Delete", 240);
        form.add(l1); form.add(idField);
        form.add(l2); form.add(nameField);
        form.add(l3); form.add(breedField);
        form.add(l4); form.add(milkField);
        form.add(add); form.add(update); form.add(delete);
        model = new DefaultTableModel();
        model.setColumnIdentifiers(new String[]{"ID","Name","Breed","Milk","Date","Action"});
        table = new JTable(model);
        JScrollPane pane = new JScrollPane(table);
        pane.setBounds(520, 160, 350, 300);
        f.add(side);
        f.add(header);
        f.add(card1);
        f.add(card2);
        f.add(form);
        f.add(pane);
        f.setSize(900, 550);
        f.setLocationRelativeTo(null);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setVisible(true);
        add.addActionListener(e -> insert());
        update.addActionListener(e -> update());
        delete.addActionListener(e -> delete());
        viewBtn.addActionListener(e -> loadCows());
        historyBtn.addActionListener(e -> loadHistory());
        table.getSelectionModel().addListSelectionListener(e -> fillFields());
        loadStats();
    }
    void showMessage(String msg, String title, int type) {
        JOptionPane.showMessageDialog(f, msg, title, type);
    }
    void insert() {
        try {
            Connection c = DBConnection.getConnection();
            PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO cows(cow_name, breed, milk_per_day, date_added) VALUES (?,?,?,CURDATE())",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, nameField.getText());
            ps.setString(2, breedField.getText());
            ps.setDouble(3, Double.parseDouble(milkField.getText()));
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            int cowId = 0;
            if (rs.next()) cowId = rs.getInt(1);
            PreparedStatement h = c.prepareStatement(
                    "INSERT INTO history(cow_id, cow_name, action) VALUES (?,?,?)");
            h.setInt(1, cowId);
            h.setString(2, nameField.getText());
            h.setString(3, "ADD");
            h.executeUpdate();
            showMessage("Cow added successfully ✅", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadCows();
            loadStats();
            c.close();
        } catch (Exception e) {
            showMessage("Error while adding ❌", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    void update() {
        try {
            Connection c = DBConnection.getConnection();
            PreparedStatement ps = c.prepareStatement(
                    "UPDATE cows SET cow_name=?, breed=?, milk_per_day=? WHERE cow_id=?");
            ps.setString(1, nameField.getText());
            ps.setString(2, breedField.getText());
            ps.setDouble(3, Double.parseDouble(milkField.getText()));
            ps.setInt(4, Integer.parseInt(idField.getText()));
            ps.executeUpdate();
            PreparedStatement h = c.prepareStatement(
                    "INSERT INTO history(cow_id, cow_name, action) VALUES (?,?,?)");
            h.setInt(1, Integer.parseInt(idField.getText()));
            h.setString(2, nameField.getText());
            h.setString(3, "UPDATE");
            h.executeUpdate();
            showMessage("Updated successfully ✏", "Updated", JOptionPane.INFORMATION_MESSAGE);
            loadCows();
            loadStats();
            c.close();
        } catch (Exception e) {
            showMessage("Update failed ❌", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    void delete() {
        int confirm = JOptionPane.showConfirmDialog(
                f,
                "Are you sure you want to delete?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM cows WHERE cow_id=?");
                ps.setInt(1, Integer.parseInt(idField.getText()));
                ps.executeUpdate();
                PreparedStatement h = c.prepareStatement(
                        "INSERT INTO history(cow_id, cow_name, action) VALUES (?,?,?)");
                h.setInt(1, Integer.parseInt(idField.getText()));
                h.setString(2, nameField.getText());
                h.setString(3, "DELETE");
                h.executeUpdate();
                showMessage("Deleted successfully 🗑", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                loadCows();
                loadStats();
                c.close();
            } catch (Exception e) {
                showMessage("Delete failed ❌", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    void loadCows() {
        try {
            Connection c = DBConnection.getConnection();
            ResultSet rs = c.createStatement().executeQuery("SELECT * FROM cows");
            model.setRowCount(0);
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getDouble(4),
                        rs.getDate(5),
                        "ACTIVE"
                });
            }
            c.close();
        } catch (Exception e) { e.printStackTrace(); }
    }
    void loadHistory() {
        try {
            Connection c = DBConnection.getConnection();
            ResultSet rs = c.createStatement().executeQuery(
                    "SELECT cow_id, cow_name, action, action_date FROM history");
            model.setRowCount(0);
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt(1),
                        rs.getString(2),
                        "-",
                        "-",
                        rs.getTimestamp(4),
                        rs.getString(3)
                });
            }
            c.close();
        } catch (Exception e) { e.printStackTrace(); }
    }
    void loadStats() {
        try {
            Connection c = DBConnection.getConnection();
            ResultSet r1 = c.createStatement().executeQuery("SELECT COUNT(*) FROM cows");
            if (r1.next()) totalCows.setText(r1.getString(1));
            ResultSet r2 = c.createStatement().executeQuery("SELECT AVG(milk_per_day) FROM cows");
            if (r2.next()) avgMilk.setText(r2.getString(1));
            c.close();
        } catch (Exception e) { e.printStackTrace(); }
    }
    void fillFields() {
        int r = table.getSelectedRow();
        if (r != -1) {
            idField.setText(model.getValueAt(r, 0).toString());
            nameField.setText(model.getValueAt(r, 1).toString());
        }
    }
    JPanel cardPanel(int x, int y) {
        JPanel p = new JPanel(new GridLayout(2,1));
        p.setBackground(Color.WHITE);
        p.setBounds(x, y, 150, 70);
        return p;
    }
    JButton sideBtn(String text, int y) {
        JButton b = new JButton(text);
        b.setBounds(20, y, 140, 30);
        b.setBackground(new Color(51, 65, 85));
        b.setForeground(Color.WHITE);
        return b;
    }
    JButton mainBtn(String text, int y) {
        JButton b = new JButton(text);
        b.setBounds(80, y, 120, 25);
        b.setBackground(new Color(37, 99, 235));
        b.setForeground(Color.WHITE);
        return b;
    }
}