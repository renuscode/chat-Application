package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

import chatapppack.HomeFrame;

public class UserOptionFrame extends JFrame implements ActionListener {

    JButton loginButton;
    JButton registerButton;
    JButton backButton;

    public UserOptionFrame() {

        setTitle("User Menu");

        loginButton = new JButton("Login");
        registerButton = new JButton("Register");
        backButton = new JButton("Back");

        loginButton.addActionListener(this);
        registerButton.addActionListener(this);
        backButton.addActionListener(this);

        setLayout(new GridLayout(3,1,10,10));

        add(loginButton);
        add(registerButton);
        add(backButton);

        setSize(300,200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        dispose();

        if(e.getSource()==loginButton) {

            new LoginFrame();

        }
        else if(e.getSource()==registerButton) {

            new RegisterFrame();

        }
        else {

            new HomeFrame();

        }
    }
}