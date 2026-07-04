package ui;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

import javax.swing.table.DefaultTableModel;

import chatapppack.DBConnection;

public class ActiveUsersFrame extends JFrame {

    JTable table;
    DefaultTableModel model;

    public ActiveUsersFrame() {

        setTitle("Active Users");

        model = new DefaultTableModel();

        model.addColumn("User ID");
        model.addColumn("Activity");
        model.addColumn("Time");

        table = new JTable(model);

        loadActivities();

        add(new JScrollPane(table));

        setSize(700,400);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void loadActivities() {

        try {

            Connection con =
                    DBConnection.getConnection();

            String sql =
                    """
                    SELECT *
                    FROM USER_ACTIVITY_LOG
                    ORDER BY ACTIVITY_TIME DESC
                    """;

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ResultSet rs =
                    ps.executeQuery();

            while(rs.next()) {

                model.addRow(new Object[] {

                        rs.getInt("USER_ID"),
                        rs.getString("ACTIVITY"),
                        rs.getTimestamp(
                                "ACTIVITY_TIME")

                });

            }

        }
        catch(Exception e) {

            //e.printStackTrace();
        	JOptionPane.showMessageDialog(null, "Cannot load activites");

        }

    }

}