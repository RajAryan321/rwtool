package com.scgbs.rwtool.dto;

public class BookmarkRequest {
    private Long userId;
    private Long reportId;

    public BookmarkRequest() {}

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getReportId() { return reportId; }
    public void setReportId(Long reportId) { this.reportId = reportId; }
}
