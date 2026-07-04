package ui;

import javax.swing.*;
import client.ChatClient;
import dao.GroupDAO;
import dao.MessageDAO;
import model.Message;
import model.User;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class GroupChatFrame extends JFrame implements ActionListener {

    private User currentUser;
    private String groupName;

    private JTextArea chatArea;
    private JTextField messageField;

    private JButton sendButton;
    private JButton deleteButton;
    private JButton emojiButton;

    private ChatClient client;

    private JPopupMenu emojiPopup;

    public GroupChatFrame(User currentUser,
                          String groupName,
                          ChatClient client) {

        this.currentUser = currentUser;
        this.groupName = groupName;
        this.client = client;

        setTitle("Group : " + groupName);

        // ================= CHAT AREA =================
        chatArea = new JTextArea();
        chatArea.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(chatArea);

        // ================= INPUT =================
        messageField = new JTextField();

        // ================= BUTTONS =================
        sendButton = new JButton("Send");
        deleteButton = new JButton("Delete Last Line");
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

        setSize(700, 450);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ================= HISTORY =================
    private void loadHistory() {

        chatArea.setText("");

        GroupDAO groupDAO = new GroupDAO();

        int groupId = groupDAO.getGroupId(groupName);

        MessageDAO dao = new MessageDAO();

        ArrayList<Message> history = dao.getGroupMessages(groupId);

        for (Message msg : history) {
            chatArea.append(msg.getMessageText() + "\n");
        }
    }

    // ================= ACTION HANDLER =================
    @Override
    public void actionPerformed(ActionEvent e) {

        // SEND MESSAGE
        if (e.getSource() == sendButton) {

            String msg = messageField.getText().trim();

            if (!msg.isEmpty()) {

                client.sendMessage("#" + groupName + " " + msg);

                messageField.setText("");
            }
        }

        // DELETE LINE
        else if (e.getSource() == deleteButton) {

            try {

                int start = chatArea.getLineStartOffset(
                        chatArea.getLineOfOffset(chatArea.getCaretPosition()));

                int end = chatArea.getLineEndOffset(
                        chatArea.getLineOfOffset(chatArea.getCaretPosition()));

                chatArea.replaceRange("", start, end);

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Select a line first");
            }
        }
    }

    // ================= REALTIME UPDATE =================
    public void appendMessage(String msg) {

        SwingUtilities.invokeLater(() -> {
            chatArea.append(msg + "\n");
        });
    }
}