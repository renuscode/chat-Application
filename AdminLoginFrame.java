package chatapppack;

import javax.swing.*;

import ui.AdminDashboard;

import java.awt.*;
import java.awt.event.*;

public class AdminLoginFrame extends JFrame implements ActionListener {

    JTextField usernameField;
    JPasswordField passwordField;

    JButton loginButton;
    JButton backButton;

    public AdminLoginFrame() {

        setTitle("Admin Login");

        usernameField = new JTextField();
        passwordField = new JPasswordField();

        loginButton = new JButton("Login");
        backButton = new JButton("Back");

        loginButton.addActionListener(this);
        backButton.addActionListener(this);

        setLayout(new GridLayout(3,2));

        add(new JLabel("Admin Username"));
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
            new chatapppack.HomeFrame();
            return;
        }

        String username = usernameField.getText();
        String password =
                String.valueOf(passwordField.getPassword());

        if(username.equals("admin")
                && password.equals("admin123")) {

            dispose();
            new AdminDashboard();

        }
        else {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid Admin Login");

        }
    }
}