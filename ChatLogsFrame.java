package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

import chatapppack.DBConnection;

public class ChatLogsFrame extends JFrame {

    JTable table;
    DefaultTableModel model;

    public ChatLogsFrame() {

        setTitle("Chat Logs");

        model = new DefaultTableModel();

        model.addColumn("Message ID");
        model.addColumn("Sender");
        model.addColumn("Receiver");
        model.addColumn("Message");
        model.addColumn("Type");
        model.addColumn("Time");

        table = new JTable(model);

        loadLogs();

        add(new JScrollPane(table));

        setSize(1000,500);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void loadLogs() {

        try {

            Connection con =
                    DBConnection.getConnection();

            String sql =
                    """
                    SELECT
                    m.MESSAGE_ID,
                    s.USERNAME AS SENDER_NAME,
                    r.USERNAME AS RECEIVER_NAME,
                    m.MESSAGE_TEXT,
                    m.MESSAGE_TYPE,
                    m.MSG_TIME
                    FROM MESSAGES m
                    JOIN USERS s
                    ON m.SENDER_ID=s.USER_ID
                    LEFT JOIN USERS r
                    ON m.RECEIVER_ID=r.USER_ID
                    ORDER BY m.MSG_TIME DESC
                    """;

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ResultSet rs =
                    ps.executeQuery();

            while(rs.next()) {

                model.addRow(new Object[] {

                        rs.getInt("MESSAGE_ID"),

                        rs.getString("SENDER_NAME"),

                        rs.getString("RECEIVER_NAME"),

                        rs.getString("MESSAGE_TEXT"),

                        rs.getString("MESSAGE_TYPE"),

                        rs.getTimestamp("MSG_TIME")

                });
            }

            rs.close();
            ps.close();
            con.close();

        }
        catch(Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage());

        }
    }
}