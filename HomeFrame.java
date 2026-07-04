package chatapppack;

import javax.swing.*;

import ui.UserOptionFrame;

import java.awt.*;
import java.awt.event.*;

public class HomeFrame extends JFrame implements ActionListener {

    JButton adminButton;
    JButton userButton;

    public HomeFrame() {

        setTitle("Real Time Chat Application");

        adminButton = new JButton("Admin");
        userButton = new JButton("User");

        adminButton.addActionListener(this);
        userButton.addActionListener(this);

        JPanel panel = new JPanel(new GridLayout(2,1,10,10));

        panel.add(adminButton);
        panel.add(userButton);

        add(panel);
        //setExtendedState(JFrame.MAXIMIZED_BOTH);

        setSize(350,200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if(e.getSource() == adminButton) {

            dispose();
            new AdminLoginFrame();

        }
        else {

            dispose();
            new UserOptionFrame();

        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new HomeFrame();

        });

    }
}