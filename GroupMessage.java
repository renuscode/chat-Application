package model;

import java.sql.Timestamp;

public class GroupMessage {

    private int groupMessageId;
    private int groupId;
    private int senderId;
    private String messageText;
    private Timestamp msgTime;

    public GroupMessage() {

    }

    public GroupMessage(int groupId,
                        int senderId,
                        String messageText) {

        this.groupId = groupId;
        this.senderId = senderId;
        this.messageText = messageText;
    }

    public int getGroupId() {
        return groupId;
    }

    public int getSenderId() {
        return senderId;
    }

    public String getMessageText() {
        return messageText;
    }
}