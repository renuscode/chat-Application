package dao;

import java.sql.*;
import java.util.ArrayList;

import javax.swing.JOptionPane;

import chatapppack.DBConnection;
import model.Message;

public class MessageDAO {

    // Save message
    public boolean saveMessage(Message msg) {

        String sql = """
                INSERT INTO MESSAGES
                (SENDER_ID, RECEIVER_ID, GROUP_ID,
                MESSAGE_TEXT, MESSAGE_TYPE)
                VALUES(?,?,?,?,?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, msg.getSenderId());

            if (msg.getReceiverId() == null)
                ps.setNull(2, Types.INTEGER);
            else
                ps.setInt(2, msg.getReceiverId());

            if (msg.getGroupId() == null)
                ps.setNull(3, Types.INTEGER);
            else
                ps.setInt(3, msg.getGroupId());

            ps.setString(4, msg.getMessageText());
            ps.setString(5, msg.getMessageType());

            return ps.executeUpdate() > 0;

        }
        catch (Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot save messages");

        }

        return false;
    }

    // Public messages
    public ArrayList<Message> getPublicMessages() {

        ArrayList<Message> list = new ArrayList<>();

        String sql = """
                SELECT *
                FROM MESSAGES
                WHERE MESSAGE_TYPE='PUBLIC'
                ORDER BY MSG_TIME
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Message msg = new Message();

                msg.setMessageId(rs.getInt("MESSAGE_ID"));
                msg.setSenderId(rs.getInt("SENDER_ID"));
                msg.setMessageText(rs.getString("MESSAGE_TEXT"));
                msg.setMessageType(rs.getString("MESSAGE_TYPE"));
                msg.setMsgTime(rs.getTimestamp("MSG_TIME"));

                list.add(msg);
               

            }

        }
        catch (Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot get messages");

        }

        return list;
    }

    // Private history
    public ArrayList<Message> getPrivateMessages(int user1,
                                                 int user2) {

        ArrayList<Message> list = new ArrayList<>();

        String sql = """
                SELECT *
                FROM MESSAGES
                WHERE MESSAGE_TYPE='PRIVATE'
                AND(
                (SENDER_ID=? AND RECEIVER_ID=?)
                OR
                (SENDER_ID=? AND RECEIVER_ID=?)
                )
                ORDER BY MSG_TIME
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, user1);
            ps.setInt(2, user2);
            ps.setInt(3, user2);
            ps.setInt(4, user1);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Message msg = new Message();

                msg.setMessageId(rs.getInt("MESSAGE_ID"));
                msg.setSenderId(rs.getInt("SENDER_ID"));
                msg.setReceiverId(rs.getInt("RECEIVER_ID"));
                msg.setMessageText(rs.getString("MESSAGE_TEXT"));
                msg.setMessageType(rs.getString("MESSAGE_TYPE"));
                msg.setMsgTime(rs.getTimestamp("MSG_TIME"));

                list.add(msg);

            }

        }
        catch (Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot get messages");

        }

        return list;
    }

    // Group messages
    public ArrayList<Message> getGroupMessages(int groupId) {

        ArrayList<Message> list = new ArrayList<>();

        String sql = """
                SELECT *
                FROM MESSAGES
                WHERE GROUP_ID=?
                AND MESSAGE_TYPE='GROUP'
                ORDER BY MSG_TIME
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Message msg = new Message();

                msg.setMessageId(rs.getInt("MESSAGE_ID"));
                msg.setSenderId(rs.getInt("SENDER_ID"));
                msg.setGroupId(rs.getInt("GROUP_ID"));
                msg.setMessageText(rs.getString("MESSAGE_TEXT"));
                msg.setMessageType(rs.getString("MESSAGE_TYPE"));
                msg.setMsgTime(rs.getTimestamp("MSG_TIME"));

                list.add(msg);

            }

        }
        catch (Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot get messages");

        }

        return list;
    }

    // Delete selected message
    
    public boolean deleteMessage(int messageId) {

        System.out.println("Deleting message ID = " + messageId);

        String sql =
                "DELETE FROM MESSAGES WHERE MESSAGE_ID=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setInt(1, messageId);

            int rows = ps.executeUpdate();

            System.out.println("Deleted rows = " + rows);

            return rows > 0;

        }
        catch (Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot delete messages");

        }

        return false;
    }
    }