package ui;

import javax.swing.*;

import chatapppack.ChatLogger;
import client.ChatClient;
import dao.GroupDAO;
import dao.UserDAO;
import model.Group;
import model.User;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class GroupFrame extends JFrame implements ActionListener {

    private User currentUser;
    private ChatClient client;

    private JTextField groupNameField;

    private DefaultListModel<String> groupModel;
    private JList<String> groupList;

    private JButton createButton;
    private JButton deleteButton;
    private JButton openButton;

    // 🔴 MULTI SELECT DROPDOWN COMPONENTS
    private JButton userDropdownButton;
    private JPopupMenu userPopup;
    private List<JCheckBox> checkBoxes = new ArrayList<>();

    public GroupFrame(User currentUser, ChatClient client) {

        this.currentUser = currentUser;
        this.client = client;

        setTitle("Group Management");

        groupNameField = new JTextField();

        groupModel = new DefaultListModel<>();
        groupList = new JList<>(groupModel);

        createButton = new JButton("Create Group");
        deleteButton = new JButton("Delete Group");
        openButton = new JButton("Open Group Chat");

        createButton.addActionListener(this);
        deleteButton.addActionListener(this);
        openButton.addActionListener(this);

        // ================= MULTI SELECT DROPDOWN =================
        userDropdownButton = new JButton("Select Users ▼");
        userPopup = new JPopupMenu();

        userDropdownButton.addActionListener(e -> {
            userPopup.show(userDropdownButton, 0, userDropdownButton.getHeight());
        });

        // ================= UI LAYOUT =================
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(new JLabel("Group Name"), BorderLayout.NORTH);
        topPanel.add(groupNameField, BorderLayout.CENTER);

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(new JLabel("Users"), BorderLayout.NORTH);
        leftPanel.add(userDropdownButton, BorderLayout.CENTER);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(new JLabel("Groups"), BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(groupList), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(createButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(openButton);

        add(topPanel, BorderLayout.NORTH);
        add(leftPanel, BorderLayout.WEST);
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        loadUsers();
        loadGroups();

        setSize(750, 500);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ================= LOAD USERS INTO CHECKBOX DROPDOWN =================
    private void loadUsers() {

        userPopup.removeAll();
        checkBoxes.clear();

        UserDAO dao = new UserDAO();
        ArrayList<String> users = dao.getAllUsernames();

        for (String user : users) {

            if (!user.equals(currentUser.getUsername())) {

                JCheckBox cb = new JCheckBox(user);
                checkBoxes.add(cb);

                userPopup.add(cb);
            }
        }
    }

    // ================= LOAD GROUPS =================
    private void loadGroups() {

        groupModel.clear();

        GroupDAO dao = new GroupDAO();
        ArrayList<String> groups = dao.getAllGroupNames();

        for (String group : groups) {
            groupModel.addElement(group);
        }
    }

    // ================= ACTION HANDLER =================
    @Override
    public void actionPerformed(ActionEvent e) {

        GroupDAO groupDAO = new GroupDAO();
        UserDAO userDAO = new UserDAO();

        // ================= CREATE GROUP =================
        if (e.getSource() == createButton) {

            String groupName = groupNameField.getText().trim();

            if (groupName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter group name");
                return;
            }

            if (groupDAO.getGroupId(groupName) != -1) {
                JOptionPane.showMessageDialog(this, "Group already exists");
                return;
            }

            Group group = new Group(groupName, currentUser.getUserId());

            if (groupDAO.createGroup(group)) {

                int groupId = groupDAO.getGroupId(groupName);

                // Add creator
                groupDAO.addMember(groupId, currentUser.getUserId());

                // ================= ADD SELECTED USERS =================
                for (JCheckBox cb : checkBoxes) {

                    if (cb.isSelected()) {

                        String username = cb.getText();

                        int userId = userDAO.getUserIdByUsername(username);

                        groupDAO.addMember(groupId, userId);
                    }
                }

                ChatLogger.logActivity(
                        currentUser.getUserId(),
                        "Created Group : " + groupName
                );

                JOptionPane.showMessageDialog(this, "Group created successfully");

                groupNameField.setText("");

                // reset selections
                for (JCheckBox cb : checkBoxes) {
                    cb.setSelected(false);
                }

                loadGroups();

            } else {
                JOptionPane.showMessageDialog(this, "Unable to create group");
            }
        }

        // ================= DELETE GROUP =================
        else if (e.getSource() == deleteButton) {

            String groupName = groupList.getSelectedValue();

            if (groupName == null) {
                JOptionPane.showMessageDialog(this, "Select a group");
                return;
            }

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Delete group " + groupName + "?",
                    "Confirm",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {

                int groupId = groupDAO.getGroupId(groupName);

                if (groupDAO.deleteGroup(groupId)) {

                    JOptionPane.showMessageDialog(this, "Group deleted");
                    loadGroups();

                } else {
                    JOptionPane.showMessageDialog(this, "Unable to delete group");
                }
            }
        }

        // ================= OPEN GROUP CHAT =================
        else if (e.getSource() == openButton) {

            String groupName = groupList.getSelectedValue();

            if (groupName == null) {
                JOptionPane.showMessageDialog(this, "Select a group");
                return;
            }

            GroupChatFrame frame =
                    ChatFrame.groupFrames.get(groupName);

            if (frame == null) {

                frame = new GroupChatFrame(
                        currentUser,
                        groupName,
                        client
                );

                ChatFrame.groupFrames.put(groupName, frame);
            }

            frame.setVisible(true);
        }
    }
}