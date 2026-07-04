package dao;

import java.sql.*;

import javax.swing.JOptionPane;

import chatapppack.DBConnection;
import model.GroupMessage;

public class GroupMessageDAO {

    public boolean saveGroupMessage(GroupMessage gm) {

        String sql =
                """
                INSERT INTO GROUP_MESSAGES
                (GROUP_ID,SENDER_ID,MESSAGE_TEXT)
                VALUES(?,?,?)
                """;

        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps =
                    con.prepareStatement(sql)) {

            ps.setInt(1, gm.getGroupId());
            ps.setInt(2, gm.getSenderId());
            ps.setString(3, gm.getMessageText());

            return ps.executeUpdate() > 0;

        }
        catch(Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot save group messages");

        }

        return false;
    }

}