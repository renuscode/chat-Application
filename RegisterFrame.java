package ui;

import javax.swing.*;

import chatapppack.HomeFrame;
import dao.UserDAO;
import model.User;

import java.awt.*;
import java.awt.event.*;

public class RegisterFrame extends JFrame implements ActionListener {

    JTextField usernameField,emailField;
    JPasswordField passwordField,confirmField;

    JButton registerButton,backButton;

    public RegisterFrame() {

        setTitle("Register");

        usernameField = new JTextField();
        emailField = new JTextField();

        passwordField = new JPasswordField();
        confirmField = new JPasswordField();

        registerButton = new JButton("Register");
        backButton = new JButton("Back");

        registerButton.addActionListener(this);
        backButton.addActionListener(this);

        setLayout(new GridLayout(5,2));

        add(new JLabel("Username"));
        add(usernameField);

        add(new JLabel("Email"));
        add(emailField);

        add(new JLabel("Password"));
        add(passwordField);

        add(new JLabel("Confirm Password"));
        add(confirmField);

        add(registerButton);
        add(backButton);

        setSize(400,250);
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

        String username = usernameField.getText();
        String email = emailField.getText();

        String password =
                String.valueOf(passwordField.getPassword());

        String confirm =
                String.valueOf(confirmField.getPassword());

        if(username.isEmpty() ||
                email.isEmpty() ||
                password.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Fill all fields");

            return;
        }

        if(!password.equals(confirm)) {

            JOptionPane.showMessageDialog(this,
                    "Passwords do not match");

            return;
        }

        UserDAO dao = new UserDAO();

        User user = new User(
                username,
                email,
                password,
                2);

        if(dao.registerUser(user)) {

            JOptionPane.showMessageDialog(this,
                    "Registration successful");

            dispose();

            new LoginFrame();

        }

        else {

            JOptionPane.showMessageDialog(this,
                    "Username already exists");

        }

    }

}