package com.finwell.entity;

import java.sql.Timestamp;

/**
 * Entity mapping for the {@code notifications} table.
 * Types: ADMIN_WARNING, ADMIN_NOTICE, ADVISOR_BROADCAST, REQUEST_UPDATE, SYSTEM.
 */
public class Notifications {

    private long notificationId;
    private Long recipientUserId;
    private Long senderUserId;
    private String notificationType;
    private Long broadcastGroupId;
    private String title;
    private String message;
    private boolean isRead;
    private Timestamp createdAt;

    public Notifications() {
    }

    public Notifications(long notificationId, Long recipientUserId, Long senderUserId,
                         String notificationType, Long broadcastGroupId, String title,
                         String message, boolean isRead, Timestamp createdAt) {
        this.notificationId = notificationId;
        this.recipientUserId = recipientUserId;
        this.senderUserId = senderUserId;
        this.notificationType = notificationType;
        this.broadcastGroupId = broadcastGroupId;
        this.title = title;
        this.message = message;
        this.isRead = isRead;
        this.createdAt = createdAt;
    }

    public long getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(long notificationId) {
        this.notificationId = notificationId;
    }

    public Long getRecipientUserId() {
        return recipientUserId;
    }

    public void setRecipientUserId(Long recipientUserId) {
        this.recipientUserId = recipientUserId;
    }

    public Long getSenderUserId() {
        return senderUserId;
    }

    public void setSenderUserId(Long senderUserId) {
        this.senderUserId = senderUserId;
    }

    public String getNotificationType() {
        return notificationType;
    }

    public void setNotificationType(String notificationType) {
        this.notificationType = notificationType;
    }

    public Long getBroadcastGroupId() {
        return broadcastGroupId;
    }

    public void setBroadcastGroupId(Long broadcastGroupId) {
        this.broadcastGroupId = broadcastGroupId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean isRead) {
        this.isRead = isRead;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Notifications{" +
                "notificationId=" + notificationId +
                ", recipientUserId=" + recipientUserId +
                ", senderUserId=" + senderUserId +
                ", notificationType='" + notificationType + '\'' +
                ", broadcastGroupId=" + broadcastGroupId +
                ", title='" + title + '\'' +
                ", message='" + message + '\'' +
                ", isRead=" + isRead +
                ", createdAt=" + createdAt +
                '}';
    }
}
