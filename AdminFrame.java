package ui;

import javax.swing.*;

import chatapppack.OnlineUserManager;
import chatapppack.ServerController;
import server.ChatServer;

import java.awt.*;
import java.awt.event.*;

public class AdminFrame extends JFrame
implements ActionListener {

    JButton startButton;
    JButton stopButton;
    JButton usersButton;
    JButton statusButton;

    JTextArea displayArea;

    public AdminFrame() {

        setTitle("Admin Dashboard");

        startButton =
                new JButton("Start Server");

        stopButton =
                new JButton("Stop Server");

        usersButton =
                new JButton("Connected Users");

        statusButton =
                new JButton("Server Status");

        displayArea =
                new JTextArea();

        displayArea.setEditable(false);

        startButton.addActionListener(this);
        stopButton.addActionListener(this);
        usersButton.addActionListener(this);
        statusButton.addActionListener(this);

        JPanel topPanel =
                new JPanel();

        topPanel.add(startButton);
        topPanel.add(stopButton);
        topPanel.add(usersButton);
        topPanel.add(statusButton);

        add(topPanel,BorderLayout.NORTH);

        add(new JScrollPane(displayArea),
                BorderLayout.CENTER);

        setSize(700,500);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setVisible(true);

    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if(e.getSource()==startButton) {

            ServerController.startServer();

            displayArea.append(
                    "Server Started\n");

        }

        else if(e.getSource()==stopButton) {

            ServerController.stopServer();

            displayArea.append(
                    "Server Stopped\n");

        }

        else if(e.getSource()==statusButton) {

            if(ChatServer.isRunning()) {

                displayArea.append(
                        "Status : Running\n");

            }

            else {

                displayArea.append(
                        "Status : Stopped\n");

            }

        }

        else if(e.getSource()==usersButton) {

            displayArea.append(
                    "\nConnected Users\n");

            for(String user :
                    OnlineUserManager
                    .getUsers()
                    .keySet()) {

                displayArea.append(
                        user + "\n");

            }

        }

    }

}