package dao;

import java.sql.*;
import java.util.ArrayList;

import javax.swing.JOptionPane;

import chatapppack.DBConnection;
import model.Group;

public class GroupDAO {

    // Create group
    public boolean createGroup(Group group) {

        String sql = """
                INSERT INTO GROUPS
                (GROUP_NAME, CREATED_BY)
                VALUES (?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, group.getGroupName());
            ps.setInt(2, group.getCreatedBy());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {

            JOptionPane.showMessageDialog(null, "Cannot create group");
        }

        return false;
    }

    // Get group id using group name
    public int getGroupId(String groupName) {

        String sql =
                "SELECT GROUP_ID FROM GROUPS WHERE GROUP_NAME=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, groupName);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                return rs.getInt("GROUP_ID");
            }

        } catch (Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot find such group Id");
        }

        return -1;
    }

    // Add member to group
    public boolean addMember(int groupId, int userId) {

        String sql = """
                INSERT INTO GROUP_MEMBERS
                (GROUP_ID, USER_ID)
                VALUES (?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot add members to the group");
        }

        return false;
    }

    // Remove member from group
    public boolean removeMember(int groupId, int userId) {

        String sql =
                "DELETE FROM GROUP_MEMBERS WHERE GROUP_ID=? AND USER_ID=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot delete group");
        }

        return false;
    }

    // Get all groups
    public ArrayList<Group> getAllGroups() {

        ArrayList<Group> groups = new ArrayList<>();

        String sql =
                "SELECT * FROM GROUPS ORDER BY GROUP_NAME";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Group group = new Group();

                group.setGroupId(
                        rs.getInt("GROUP_ID"));

                group.setGroupName(
                        rs.getString("GROUP_NAME"));

                group.setCreatedBy(
                        rs.getInt("CREATED_BY"));

                group.setCreatedAt(
                        rs.getTimestamp("CREATED_AT"));

                groups.add(group);
            }

        } catch (Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot load group");
        }

        return groups;
    }

    // Get groups of a user
    public ArrayList<String> getUserGroups(int userId) {

        ArrayList<String> groups = new ArrayList<>();

        String sql = """
                SELECT G.GROUP_NAME
                FROM GROUPS G
                JOIN GROUP_MEMBERS GM
                ON G.GROUP_ID = GM.GROUP_ID
                WHERE GM.USER_ID = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                groups.add(
                        rs.getString("GROUP_NAME"));
            }

        } catch (Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot get group users");
        }

        return groups;
    }

    // Get members of a group
    public ArrayList<String> getGroupMembers(int groupId) {

        ArrayList<String> members = new ArrayList<>();

        String sql = """
                SELECT U.USERNAME
                FROM USERS U
                JOIN GROUP_MEMBERS GM
                ON U.USER_ID = GM.USER_ID
                WHERE GM.GROUP_ID = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                members.add(
                        rs.getString("USERNAME"));
            }

        } catch (Exception e) {

        	JOptionPane.showMessageDialog(null, "no members of the group found");
        }

        return members;
    }

    // Delete group
    public boolean deleteGroup(int groupId) {

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            // Delete group messages
            PreparedStatement ps1 =
                    con.prepareStatement(
                            """
                            DELETE FROM MESSAGES
                            WHERE GROUP_ID=?
                            AND MESSAGE_TYPE='GROUP'
                            """);

            ps1.setInt(1, groupId);
            ps1.executeUpdate();

            // Delete group members
            PreparedStatement ps2 =
                    con.prepareStatement(
                            "DELETE FROM GROUP_MEMBERS WHERE GROUP_ID=?");

            ps2.setInt(1, groupId);
            ps2.executeUpdate();

            // Delete group itself
            PreparedStatement ps3 =
                    con.prepareStatement(
                            "DELETE FROM GROUPS WHERE GROUP_ID=?");

            ps3.setInt(1, groupId);

            int rows = ps3.executeUpdate();

            con.commit();

            return rows > 0;

        }
        catch (Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot delete group");

        }

        return false;
    }
    public ArrayList<String> getAllGroupNames() {

        ArrayList<String> groups =
                new ArrayList<>();

        String sql =
                "SELECT GROUP_NAME FROM GROUPS ORDER BY GROUP_NAME";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                groups.add(
                        rs.getString("GROUP_NAME"));

            }

        }
        catch (Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot load group");

        }

        return groups;
    }
    

}