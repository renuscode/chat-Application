package ui;

import javax.swing.*;

import chatapppack.ChatLogger;
import chatapppack.HomeFrame;
import dao.UserDAO;
import model.User;

import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame implements ActionListener {

    JTextField usernameField;
    JPasswordField passwordField;

    JButton loginButton,backButton;

    public LoginFrame() {

        setTitle("Login");

        usernameField = new JTextField();

        passwordField = new JPasswordField();

        loginButton = new JButton("Login");
        backButton = new JButton("Back");

        loginButton.addActionListener(this);
        backButton.addActionListener(this);

        setLayout(new GridLayout(3,2));

        add(new JLabel("Username"));
        add(usernameField);

        add(new JLabel("Password"));
        add(passwordField);

        add(loginButton);
        add(backButton);

        setSize(350,200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);

    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if(e.getSource()==backButton) {

            dispose();

            new HomeFrame();

            return;

        }

        UserDAO dao = new UserDAO();

        User user = dao.loginUser(
                usernameField.getText(),
                String.valueOf(passwordField.getPassword()));

        if(user != null) {

            ChatLogger.logActivity(
                    user.getUserId(),
                    "Logged In");
            dao.updateStatus(
                    user.getUsername(),
                    "ONLINE");

            dispose();

            new ChatFrame(user);
        }
        else {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid username/password");
        }
    }
}