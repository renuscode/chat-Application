package ui;

import javax.swing.*;

import client.ChatClient;
import dao.MessageDAO;
import dao.UserDAO;
import model.Message;
import model.User;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class PrivateChatFrame extends JFrame implements ActionListener {

    private User currentUser;
    private String receiver;
    private ChatClient client;

    private DefaultListModel<Message> messageModel;
    private JList<Message> messageList;

    private JTextField messageField;

    private JButton sendButton;
    private JButton deleteButton;
    private JButton emojiButton;

    private JPopupMenu emojiPopup;

    public PrivateChatFrame(User currentUser,
                            String receiver,
                            ChatClient client) {

        this.currentUser = currentUser;
        this.receiver = receiver;
        this.client = client;

        setTitle("Private Chat : " + receiver);

        // ================= MESSAGE LIST =================
        messageModel = new DefaultListModel<>();
        messageList = new JList<>(messageModel);

        JScrollPane scrollPane = new JScrollPane(messageList);

        // ================= INPUT FIELD =================
        messageField = new JTextField();

        // ================= BUTTONS =================
        sendButton = new JButton("Send");
        deleteButton = new JButton("Delete");
        emojiButton = new JButton("😀");

        sendButton.addActionListener(this);
        deleteButton.addActionListener(this);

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

        // ================= BOTTOM PANEL =================
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(messageField, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(emojiButton);
        buttonPanel.add(sendButton);
        buttonPanel.add(deleteButton);

        bottomPanel.add(buttonPanel, BorderLayout.EAST);

        // ================= ADD UI =================
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        loadHistory();

        setSize(650, 450);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ================= LOAD HISTORY =================
    private void loadHistory() {

        messageModel.clear();

        UserDAO userDAO = new UserDAO();

        int receiverId = userDAO.getUserIdByUsername(receiver);

        MessageDAO dao = new MessageDAO();

        ArrayList<Message> history =
                dao.getPrivateMessages(currentUser.getUserId(), receiverId);

        for (Message msg : history) {
            messageModel.addElement(msg);
        }
    }

    // ================= REALTIME MESSAGE =================
    public void appendMessage(String msg) {

        SwingUtilities.invokeLater(() -> {

            Message message = new Message();
            message.setMessageText(msg);

            messageModel.addElement(message);
        });
    }

    // ================= ACTION HANDLER =================
    @Override
    public void actionPerformed(ActionEvent e) {

        // SEND MESSAGE
        if (e.getSource() == sendButton) {

            String msg = messageField.getText().trim();

            if (!msg.isEmpty()) {

                client.sendMessage("@" + receiver + " " + msg);

                messageField.setText("");
            }
        }

        // DELETE MESSAGE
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

                    JOptionPane.showMessageDialog(this, "Deleted");

                } else {
                    JOptionPane.showMessageDialog(this, "Unable to delete");
                }
            }
        }
    }
}