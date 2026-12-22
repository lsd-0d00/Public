package cn.edu.club.domain;

import cn.edu.club.enums.ActivityStatus;
import cn.edu.club.enums.RegState;
import cn.edu.club.util.DateTimes;

import java.time.LocalDateTime;

/** 社团活动（activity） */
public class Activity {

    private Long activityId;
    private Long clubId;
    private String title;
    private String description;
    private String location;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime regStartTime;
    private LocalDateTime regEndTime;
    private Integer capacity;
    private Integer registeredCount;
    private String checkinMode;
    private ActivityStatus status;
    private String cancelReason;
    private Long createdBy;
    private LocalDateTime publishedAt;
    private LocalDateTime archivedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ---- 联表/计算字段（不落库） ----
    private String clubName;
    private RegState regState;
    private Integer checkedInCount;
    private Integer signedCount;

    public String getStatusLabel() { return status == null ? "" : status.getLabel(); }
    public String getStatusName() { return status == null ? "" : status.name(); }
    public String getRegStateLabel() { return regState == null ? "" : regState.getLabel(); }
    public String getRegStateName() { return regState == null ? "" : regState.name(); }
    public String getCheckinModeLabel() { return "FORM".equals(checkinMode) ? "表单签到" : "签到码"; }
    public String getStartTimeText() { return DateTimes.format(startTime); }
    public String getEndTimeText() { return DateTimes.format(endTime); }
    public String getRegStartText() { return DateTimes.format(regStartTime); }
    public String getRegEndText() { return DateTimes.format(regEndTime); }
    public String getCreatedAtText() { return DateTimes.format(createdAt); }
    public String getPublishedAtText() { return DateTimes.format(publishedAt); }
    public String getArchivedAtText() { return DateTimes.format(archivedAt); }
    public String getStartInput() { return DateTimes.formatInput(startTime); }
    public String getEndInput() { return DateTimes.formatInput(endTime); }
    public String getRegStartInput() { return DateTimes.formatInput(regStartTime); }
    public String getRegEndInput() { return DateTimes.formatInput(regEndTime); }

    public int getProgressPercent() {
        if (capacity == null || capacity <= 0 || registeredCount == null) {
            return 0;
        }
        int p = registeredCount * 100 / capacity;
        return Math.max(0, Math.min(100, p));
    }

    public int getSeatLeft() {
        if (capacity == null) {
            return 0;
        }
        return Math.max(0, capacity - (registeredCount == null ? 0 : registeredCount));
    }

    public Long getActivityId() { return activityId; }
    public void setActivityId(Long activityId) { this.activityId = activityId; }
    public Long getClubId() { return clubId; }
    public void setClubId(Long clubId) { this.clubId = clubId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public LocalDateTime getRegStartTime() { return regStartTime; }
    public void setRegStartTime(LocalDateTime regStartTime) { this.regStartTime = regStartTime; }
    public LocalDateTime getRegEndTime() { return regEndTime; }
    public void setRegEndTime(LocalDateTime regEndTime) { this.regEndTime = regEndTime; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public Integer getRegisteredCount() { return registeredCount; }
    public void setRegisteredCount(Integer registeredCount) { this.registeredCount = registeredCount; }
    public String getCheckinMode() { return checkinMode; }
    public void setCheckinMode(String checkinMode) { this.checkinMode = checkinMode; }
    public ActivityStatus getStatus() { return status; }
    public void setStatus(ActivityStatus status) { this.status = status; }
    public String getCancelReason() { return cancelReason; }
    public void setCancelReason(String cancelReason) { this.cancelReason = cancelReason; }
    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }
    public LocalDateTime getArchivedAt() { return archivedAt; }
    public void setArchivedAt(LocalDateTime archivedAt) { this.archivedAt = archivedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public String getClubName() { return clubName; }
    public void setClubName(String clubName) { this.clubName = clubName; }
    public RegState getRegState() { return regState; }
    public void setRegState(RegState regState) { this.regState = regState; }
    public Integer getCheckedInCount() { return checkedInCount; }
    public void setCheckedInCount(Integer checkedInCount) { this.checkedInCount = checkedInCount; }
    public Integer getSignedCount() { return signedCount; }
    public void setSignedCount(Integer signedCount) { this.signedCount = signedCount; }
}
