package dbms;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class TourGUI {

    // ✅ Fixed DB URL
    static final String DB_URL = "jdbc:mysql://localhost:3306/tourdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    static final String USER = "root";
    static final String PASS = "dbms";

    JFrame frame;

    public TourGUI() {
        frame = new JFrame("Tour Management System");
        frame.setSize(900, 500);

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Customer", customerPanel());
        tabs.add("Tour", tourPanel());
        tabs.add("Booking", bookingPanel());

        frame.add(tabs);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    // ================= COMMON METHOD =================
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, USER, PASS);
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    private String getInput(String msg) {
        String input = JOptionPane.showInputDialog(msg);
        if (input == null || input.trim().isEmpty()) {
            throw new RuntimeException("Input cannot be empty");
        }
        return input.trim();
    }

    // ================= CUSTOMER =================
    JPanel customerPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Name", "Phone"}, 0);
        JTable table = new JTable(model);

        JPanel btn = new JPanel();
        JButton load = new JButton("Load");
        JButton add = new JButton("Add");
        JButton delete = new JButton("Delete");

        btn.add(load);
        btn.add(add);
        btn.add(delete);

        // LOAD
        load.addActionListener(e -> {
            model.setRowCount(0);
            try (Connection c = getConnection();
                 Statement s = c.createStatement()) {

                ResultSet rs = s.executeQuery("SELECT * FROM customer");
                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getString("customer_id"),
                            rs.getString("name"),
                            rs.getString("phone")
                    });
                }

            } catch (Exception ex) {
                showError(ex);
            }
        });

        // ADD
        add.addActionListener(e -> {
            try (Connection c = getConnection()) {
                PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO customer (customer_id, name, phone) VALUES (?, ?, ?)");

                ps.setString(1, getInput("Customer ID"));
                ps.setString(2, getInput("Name"));
                ps.setString(3, getInput("Phone"));

                ps.executeUpdate();
                load.doClick();

            } catch (Exception ex) {
                showError(ex);
            }
        });

        // DELETE
        delete.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r == -1) {
                JOptionPane.showMessageDialog(frame, "Select a row first!");
                return;
            }

            String id = model.getValueAt(r, 0).toString();

            try (Connection c = getConnection()) {
                PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM customer WHERE customer_id=?");

                ps.setString(1, id);
                ps.executeUpdate();

                load.doClick();

            } catch (Exception ex) {
                showError(ex);
            }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btn, BorderLayout.SOUTH);
        return panel;
    }

    // ================= TOUR =================
    JPanel tourPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Destination", "Price"}, 0);
        JTable table = new JTable(model);

        JPanel btn = new JPanel();
        JButton load = new JButton("Load");
        JButton add = new JButton("Add");

        btn.add(load);
        btn.add(add);

        // LOAD
        load.addActionListener(e -> {
            model.setRowCount(0);
            try (Connection c = getConnection();
                 Statement s = c.createStatement()) {

                ResultSet rs = s.executeQuery("SELECT * FROM tour");
                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getString("tour_id"),
                            rs.getString("destination"),
                            rs.getDouble("price")
                    });
                }

            } catch (Exception ex) {
                showError(ex);
            }
        });

        // ADD
        add.addActionListener(e -> {
            try (Connection c = getConnection()) {
                PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO tour (tour_id, destination, price) VALUES (?, ?, ?)");

                ps.setString(1, getInput("Tour ID"));
                ps.setString(2, getInput("Destination"));

                double price;
                try {
                    price = Double.parseDouble(getInput("Price"));
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame, "Invalid price!");
                    return;
                }

                ps.setDouble(3, price);
                ps.executeUpdate();
                load.doClick();

            } catch (Exception ex) {
                showError(ex);
            }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btn, BorderLayout.SOUTH);
        return panel;
    }

    // ================= BOOKING =================
    JPanel bookingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Booking ID", "Customer ID", "Tour ID"}, 0);
        JTable table = new JTable(model);

        JPanel btn = new JPanel();
        JButton load = new JButton("Load");
        JButton add = new JButton("Add");

        btn.add(load);
        btn.add(add);

        // LOAD
        load.addActionListener(e -> {
            model.setRowCount(0);
            try (Connection c = getConnection();
                 Statement s = c.createStatement()) {

                ResultSet rs = s.executeQuery("SELECT * FROM booking");
                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getString("booking_id"),
                            rs.getString("customer_id"),
                            rs.getString("tour_id")
                    });
                }

            } catch (Exception ex) {
                showError(ex);
            }
        });

        // ADD
        add.addActionListener(e -> {
            try (Connection c = getConnection()) {
                PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO booking (booking_id, customer_id, tour_id) VALUES (?, ?, ?)");

                ps.setString(1, getInput("Booking ID"));
                ps.setString(2, getInput("Customer ID"));
                ps.setString(3, getInput("Tour ID"));

                ps.executeUpdate();
                load.doClick();

            } catch (Exception ex) {
                showError(ex);
            }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btn, BorderLayout.SOUTH);
        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TourGUI::new);
    }
}