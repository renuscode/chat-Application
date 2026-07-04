package model;

import java.sql.Timestamp;

public class Group {

    private int groupId;
    private String groupName;
    private int createdBy;
    private Timestamp createdAt;

    public Group() {

    }

    public Group(String groupName, int createdBy) {
        this.groupName = groupName;
        this.createdBy = createdBy;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public int getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}