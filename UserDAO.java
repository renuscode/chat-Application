package dao;

import java.sql.*;
import java.util.ArrayList;

import javax.swing.JOptionPane;

import chatapppack.DBConnection;
import model.User;

public class UserDAO {

    // Register User
    public boolean registerUser(User user) {

        String sql = "INSERT INTO USERS(USERNAME,EMAIL,PASSWORD,ROLE_ID) "
                   + "VALUES(?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.setInt(4, user.getRoleId());

            int rows = ps.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
        	JOptionPane.showMessageDialog(null, "Cannot register users");
        }

        return false;
    }

    // Login User
    public User loginUser(String username, String password) {

        String sql = "SELECT * FROM USERS "
                   + "WHERE USERNAME=? AND PASSWORD=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                User user = new User();

                user.setUserId(rs.getInt("USER_ID"));
                user.setUsername(rs.getString("USERNAME"));
                user.setEmail(rs.getString("EMAIL"));
                user.setPassword(rs.getString("PASSWORD"));
                user.setRoleId(rs.getInt("ROLE_ID"));
                user.setCreatedAt(rs.getTimestamp("CREATED_AT"));

                return user;
            }

        } catch (SQLException e) {
        	JOptionPane.showMessageDialog(null, "Cannot login");
        }

        return null;
    }

    public int getUserIdByUsername(String username) {

        String sql =
                "SELECT USER_ID FROM USERS WHERE USERNAME=?";

        try(Connection con =
                    DBConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(sql)) {

            ps.setString(1,username);

            ResultSet rs = ps.executeQuery();

            if(rs.next()) {

                return rs.getInt("USER_ID");

            }

        }
        catch(Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot find username");

        }

        return -1;
    }

    public ArrayList<String> getOnlineUsers() {

        ArrayList<String> users = new ArrayList<>();

        String sql =
            "SELECT USERNAME FROM USERS WHERE STATUS='ONLINE'";

        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {

            while(rs.next()) {

                users.add(rs.getString("USERNAME"));
            }

        } catch(Exception e) {
        	JOptionPane.showMessageDialog(null, "Cannot get online users");
        }

        return users;
    }
    public void updateStatus(String username,String status) {
    	String sql ="UPDATE USERS SET STATUS=? WHERE USERNAME=?";
    	try(Connection con =DBConnection.getConnection();
    			PreparedStatement ps =con.prepareStatement(sql)) {
    		ps.setString(1, status);
    		ps.setString(2, username);
    		ps.executeUpdate();
    	}
    	catch(Exception e) {
    		e.printStackTrace();
    		}
    	}
    public String getUsernameById(int userId) {

        String sql =
                "SELECT USERNAME FROM USERS WHERE USER_ID=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                return rs.getString("USERNAME");

            }

        }
        catch (Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot get users");

        }

        return "";
    }
    public ArrayList<String> getAllUsernames() {

        ArrayList<String> users = new ArrayList<>();

        String sql =
                "SELECT USERNAME FROM USERS ORDER BY USERNAME";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                users.add(
                        rs.getString("USERNAME"));

            }

        }
        catch (Exception e) {

        	JOptionPane.showMessageDialog(null, "Cannot get users");

        }

        return users;

    }
    }