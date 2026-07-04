package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

import chatapppack.HomeFrame;
import chatapppack.OnlineUserManager;
import dao.UserDAO;
import server.ChatServer;

public class AdminDashboard extends JFrame implements ActionListener {

    private JButton startServerButton;
    private JButton stopServerButton;
    private JButton connectedUsersButton;
    private JButton chatLogsButton;
   // private JButton activeUsersButton;
    private JButton logoutButton;

    public AdminDashboard() {

        setTitle("Admin Dashboard");

        startServerButton =
                new JButton("Start Server");

        stopServerButton =
                new JButton("Stop Server");

        connectedUsersButton =
                new JButton("View Connected Users");

        chatLogsButton =
                new JButton("View Chat Logs");

        //activeUsersButton =
                new JButton("Monitor Active Users");

        logoutButton =
                new JButton("Logout");

        startServerButton.addActionListener(this);
        stopServerButton.addActionListener(this);
        connectedUsersButton.addActionListener(this);
        chatLogsButton.addActionListener(this);
        //activeUsersButton.addActionListener(this);
        logoutButton.addActionListener(this);

        JPanel panel =
                new JPanel(new GridLayout(6,1,10,10));

        panel.add(startServerButton);
        panel.add(stopServerButton);
        panel.add(connectedUsersButton);
        panel.add(chatLogsButton);
        //panel.add(activeUsersButton);
        panel.add(logoutButton);

        add(panel);

        setSize(400,400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
    	

        // START SERVER
    	if(e.getSource() == startServerButton) {

    	    System.out.println("Starting server from AdminDashboard");

    	    Thread serverThread = new Thread(() -> {

    	        ChatServer.startServer();

    	    });

    	    serverThread.start();
    	}

        // STOP SERVER
    	else if(e.getSource() == stopServerButton) {

    	    System.out.println(
    	            "Server Running Status = "
    	            + ChatServer.isRunning());

    	    if(ChatServer.isRunning()) {

    	        ChatServer.stopServer();

    	        JOptionPane.showMessageDialog(
    	                this,
    	                "Server Stopped Successfully");

    	    }
    	    else {

    	        JOptionPane.showMessageDialog(
    	                this,
    	                "Server is Not Running");
    	    }
    	}

        // VIEW CONNECTED USERS
        else if(e.getSource()
                == connectedUsersButton) {

            UserDAO dao =
                    new UserDAO();

            ArrayList<String> users =
                    dao.getOnlineUsers();

            if(users.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "No Users Connected");

                return;
            }

            StringBuilder sb =
                    new StringBuilder();

            for(String user : users) {

                sb.append(user)
                  .append("\n");
            }

            JOptionPane.showMessageDialog(
                    this,
                    sb.toString(),
                    "Connected Users",
                    JOptionPane.INFORMATION_MESSAGE);
        }
        // VIEW CHAT LOGS
        else if(e.getSource() == chatLogsButton) {

            new ChatLogsFrame();

        }

        // MONITOR ACTIVE USERS
        //else if(e.getSource() == activeUsersButton) {

            //new ActiveUsersFrame();

        //}

        // LOGOUT
        else if(e.getSource() == logoutButton) {

            dispose();

            new HomeFrame();

        }

    }

}