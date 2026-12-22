package cn.edu.club.domain;

import cn.edu.club.util.DateTimes;

import java.time.LocalDateTime;

/** 签到会话（checkin_session）：一个活动仅一条，保存当前签到码摘要与有效期 */
public class CheckinSession {

    private Long sessionId;
    private Long activityId;
    private String status;          // OPEN / CLOSED
    private String codeHash;        // SHA-256(code + ":" + activityId)
    private LocalDateTime codeExpireAt;
    private Long openedBy;
    private LocalDateTime openedAt;
    private LocalDateTime closedAt;
    private LocalDateTime updatedAt;

    public boolean isOpen() { return "OPEN".equals(status); }
    public String getStatusLabel() { return isOpen() ? "签到中" : "未开启"; }
    public String getCodeExpireText() { return DateTimes.format(codeExpireAt); }
    public String getOpenedAtText() { return DateTimes.format(openedAt); }
    public String getClosedAtText() { return DateTimes.format(closedAt); }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }
    public Long getActivityId() { return activityId; }
    public void setActivityId(Long activityId) { this.activityId = activityId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCodeHash() { return codeHash; }
    public void setCodeHash(String codeHash) { this.codeHash = codeHash; }
    public LocalDateTime getCodeExpireAt() { return codeExpireAt; }
    public void setCodeExpireAt(LocalDateTime codeExpireAt) { this.codeExpireAt = codeExpireAt; }
    public Long getOpenedBy() { return openedBy; }
    public void setOpenedBy(Long openedBy) { this.openedBy = openedBy; }
    public LocalDateTime getOpenedAt() { return openedAt; }
    public void setOpenedAt(LocalDateTime openedAt) { this.openedAt = openedAt; }
    public LocalDateTime getClosedAt() { return closedAt; }
    public void setClosedAt(LocalDateTime closedAt) { this.closedAt = closedAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
