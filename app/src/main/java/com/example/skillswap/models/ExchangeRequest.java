
package com.example.skillswap.models;

import com.google.firebase.Timestamp;

public class ExchangeRequest {

    private String requestId;
    private String senderId;
    private String senderName;
    private String receiverId;
    private String receiverName;
    private String skillName;
    private String offeredSkill;
    private String message;
    private String status;
    private Timestamp createdAt;

    public ExchangeRequest() {
    }

    public ExchangeRequest(
            String requestId,
            String senderId,
            String senderName,
            String receiverId,
            String receiverName,
            String skillName,
            String offeredSkill,
            String message,
            String status,
            Timestamp createdAt
    ) {
        this.requestId = requestId;
        this.senderId = senderId;
        this.senderName = senderName;
        this.receiverId = receiverId;
        this.receiverName = receiverName;
        this.skillName = skillName;
        this.offeredSkill = offeredSkill;
        this.message = message;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public String getOfferedSkill() {
        return offeredSkill;
    }

    public void setOfferedSkill(String offeredSkill) {
        this.offeredSkill = offeredSkill;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
