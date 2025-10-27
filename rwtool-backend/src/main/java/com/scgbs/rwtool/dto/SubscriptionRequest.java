package com.scgbs.rwtool.dto;

public class SubscriptionRequest {
    private Long userId;
    private Long groupId;

    public SubscriptionRequest() {}

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getGroupId() { return groupId; }
    public void setGroupId(Long groupId) { this.groupId = groupId; }
}
