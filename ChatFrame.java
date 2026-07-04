package ui;

import javax.swing.*;

import client.ChatClient;
import dao.MessageDAO;
import model.Message;
import model.User;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.HashMap;

public class ChatFrame extends JFrame implements ActionListener {

    private User currentUser;
    private ChatClient client;

    private DefaultListModel<Message> messageModel;
    private JList<Message> messageList;

    private DefaultListModel<String> onlineModel;
    private JList<String> onlineList;

    private JTextField messageField;

    private JButton sendButton;
    private JButton privateButton;
    private JButton groupButton;
    private JButton deleteButton;
    private JButton logoutButton;

    // 🔥 Emoji
    private JButton emojiButton;
    private JPopupMenu emojiPopup;

    private HashMap<String, PrivateChatFrame> privateFrames;
    static HashMap<String, GroupChatFrame> groupFrames;

    public ChatFrame(User currentUser) {

        this.currentUser = currentUser;

        privateFrames = new HashMap<>();
        groupFrames = new HashMap<>();

        setTitle("Chat Application - " + currentUser.getUsername());

        // ================= MESSAGE LIST =================
        messageModel = new DefaultListModel<>();
        messageList = new JList<>(messageModel);

        // ================= ONLINE USERS =================
        onlineModel = new DefaultListModel<>();
        onlineList = new JList<>(onlineModel);

        // ================= INPUT =================
        messageField = new JTextField();

        // ================= BUTTONS =================
        sendButton = new JButton("Send");
        privateButton = new JButton("Private Chat");
        groupButton = new JButton("Group Chat");
        deleteButton = new JButton("Delete");
        logoutButton = new JButton("Logout");

        emojiButton = new JButton("😀");

        sendButton.addActionListener(this);
        privateButton.addActionListener(this);
        groupButton.addActionListener(this);
        deleteButton.addActionListener(this);
        logoutButton.addActionListener(this);

        // ================= EMOJI POPUP =================
        emojiPopup = new JPopupMenu();

        String[] emojis = {
                "😀", "😂", "😍", "😎", "😭",
                "👍", "🙏", "🔥", "❤️", "🎉",
                "😡", "😢", "😁", "😴", "🤔"
        };

        for (String emoji : emojis) {

            JMenuItem item = new JMenuItem(emoji);

            item.addActionListener(e -> {
                messageField.setText(messageField.getText() + emoji);
            });

            emojiPopup.add(item);
        }

        emojiButton.addActionListener(e -> {
            emojiPopup.show(emojiButton, 0, emojiButton.getHeight());
        });

        // ================= CLIENT =================
        client = new ChatClient(
                "localhost",
                5000,
                currentUser.getUsername(),
                this::receiveMessage
        );

        // ================= UI =================
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(messageField, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(emojiButton);
        buttonPanel.add(sendButton);
        buttonPanel.add(privateButton);
        buttonPanel.add(groupButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(logoutButton);

        bottomPanel.add(buttonPanel, BorderLayout.EAST);

        add(new JScrollPane(messageList), BorderLayout.CENTER);
        add(new JScrollPane(onlineList), BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        loadPublicHistory();

        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    // ================= SEND =================
    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == sendButton) {

            String msg = messageField.getText().trim();

            if (!msg.isEmpty()) {
                client.sendMessage(msg);
                messageField.setText("");
            }
        }

        else if (e.getSource() == privateButton) {

            String receiver = onlineList.getSelectedValue();

            if (receiver == null) {
                JOptionPane.showMessageDialog(this, "Select a user");
                return;
            }

            if (receiver.equals(currentUser.getUsername())) {
                JOptionPane.showMessageDialog(this, "Cannot chat with yourself");
                return;
            }

            PrivateChatFrame frame = privateFrames.get(receiver);

            if (frame == null) {

                frame = new PrivateChatFrame(
                        currentUser,
                        receiver,
                        client
                );

                privateFrames.put(receiver, frame);
            }

            frame.setVisible(true);
        }

        else if (e.getSource() == groupButton) {

            GroupFrame frame = new GroupFrame(currentUser, client);
            frame.setVisible(true);
        }

        else if (e.getSource() == deleteButton) {

            Message selected = messageList.getSelectedValue();

            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Select a message");
                return;
            }

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Delete selected message?",
                    "Confirm",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {

                MessageDAO dao = new MessageDAO();

                if (dao.deleteMessage(selected.getMessageId())) {
                    messageModel.removeElement(selected);
                } else {
                    JOptionPane.showMessageDialog(this, "Unable to delete");
                }
            }
        }

        else if (e.getSource() == logoutButton) {

            client.disconnect();
            dispose();
            new LoginFrame();
        }
    }

    // ================= RECEIVE =================
    private void receiveMessage(String msg) {

        SwingUtilities.invokeLater(() -> {

            try {

                if (msg.startsWith("ONLINE|")) {

                    updateOnlineUsers(msg);

                }

                else if (msg.startsWith("PUBLIC|")) {

                    String[] parts = msg.split("\\|", 3);

                    if (parts.length == 3) {

                        Message m = new Message();
                        m.setMessageText(parts[1] + " : " + parts[2]);

                        messageModel.addElement(m);
                    }
                }

                else if (msg.startsWith("PRIVATE|")) {

                    String[] parts = msg.split("\\|", 4);

                    if (parts.length == 4) {

                        String sender = parts[1];
                        String receiver = parts[2];
                        String text = parts[3];

                        String otherUser =
                                sender.equals(currentUser.getUsername())
                                        ? receiver
                                        : sender;

                        PrivateChatFrame frame = privateFrames.get(otherUser);

                        if (frame == null) {

                            frame = new PrivateChatFrame(
                                    currentUser,
                                    otherUser,
                                    client
                            );

                            privateFrames.put(otherUser, frame);
                        }

                        frame.appendMessage(sender + " : " + text);
                    }
                }

                else if (msg.startsWith("GROUP|")) {

                    String[] parts = msg.split("\\|", 4);

                    if (parts.length == 4) {

                        String groupName = parts[1];
                        String sender = parts[2];
                        String text = parts[3];

                        GroupChatFrame frame = groupFrames.get(groupName);

                        if (frame == null) {

                            frame = new GroupChatFrame(
                                    currentUser,
                                    groupName,
                                    client
                            );

                            groupFrames.put(groupName, frame);
                        }

                        frame.appendMessage(sender + " : " + text);
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

        });
    }

    // ================= ONLINE USERS =================
    private void updateOnlineUsers(String msg) {

        onlineModel.clear();

        String[] parts = msg.split("\\|", 2);

        if (parts.length < 2) return;

        String[] users = parts[1].split(",");

        for (String user : users) {

            user = user.trim();

            if (!user.isEmpty()
                    && !user.equals(currentUser.getUsername())) {

                onlineModel.addElement(user);
            }
        }
    }

    // ================= HISTORY =================
    private void loadPublicHistory() {

        messageModel.clear();

        MessageDAO dao = new MessageDAO();

        ArrayList<Message> history = dao.getPublicMessages();

        for (Message msg : history) {
            messageModel.addElement(msg);
        }
    }

    public void appendMessage(String msg) {

        Message m = new Message();
        m.setMessageText(msg);

        messageModel.addElement(m);
    }

    public ChatClient getClient() {
        return client;
    }

    public User getCurrentUser() {
        return currentUser;
    }
}