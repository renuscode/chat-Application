package model;

import java.sql.Timestamp;

public class Message {

    private int messageId;
    private Integer senderId;
    private Integer receiverId;
    private Integer groupId;
    private String messageText;
    private String messageType;
    private Timestamp msgTime;

    public Message() {
    }

    public Message(Integer senderId,
                   Integer receiverId,
                   Integer groupId,
                   String messageText,
                   String messageType) {

        this.senderId = senderId;
        this.receiverId = receiverId;
        this.groupId = groupId;
        this.messageText = messageText;
        this.messageType = messageType;
    }

    public Message(int messageId,
                   Integer senderId,
                   Integer receiverId,
                   Integer groupId,
                   String messageText,
                   String messageType,
                   Timestamp msgTime) {

        this.messageId = messageId;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.groupId = groupId;
        this.messageText = messageText;
        this.messageType = messageType;
        this.msgTime = msgTime;
    }

    public int getMessageId() {
        return messageId;
    }

    public void setMessageId(int messageId) {
        this.messageId = messageId;
    }

    public Integer getSenderId() {
        return senderId;
    }

    public void setSenderId(Integer senderId) {
        this.senderId = senderId;
    }

    public Integer getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Integer receiverId) {
        this.receiverId = receiverId;
    }

    public Integer getGroupId() {
        return groupId;
    }

    public void setGroupId(Integer groupId) {
        this.groupId = groupId;
    }

    public String getMessageText() {
        return messageText;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }

    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }

    public Timestamp getMsgTime() {
        return msgTime;
    }

    public void setMsgTime(Timestamp msgTime) {
        this.msgTime = msgTime;
    }

    @Override
    public String toString() {

        if (msgTime != null) {

            return msgTime + " : " + messageText;

        }

        return messageText;
    }

}