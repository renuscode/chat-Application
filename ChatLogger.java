package chatapppack;

import java.sql.*;

import javax.swing.JOptionPane;

public class ChatLogger {

    public static void logActivity(int userId,
                                   String activity) {

        String sql =
                """
                INSERT INTO CHAT_LOGS(USER_ID,ACTIVITY)
                VALUES(?,?)
                """;

        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps =
                    con.prepareStatement(sql)) {

            ps.setInt(1,userId);

            ps.setString(2,activity);

            ps.executeUpdate();

        }
        catch(Exception e) {

            JOptionPane.showMessageDialog(null, "Cannot load");

        }

    }

}