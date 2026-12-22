package cn.edu.club.domain;

import cn.edu.club.enums.ActivityStatus;
import cn.edu.club.enums.RegistrationStatus;
import cn.edu.club.util.DateTimes;

import java.time.LocalDateTime;

/** 活动报名记录（activity_registration）：同时保存考勤结果 */
public class Registration {

    private Long regId;
    private Long activityId;
    private Long studentId;
    private RegistrationStatus status;
    private LocalDateTime registeredAt;
    private LocalDateTime cancelledAt;
    private LocalDateTime checkinTime;
    private String checkinMethod;
    private Long checkinOperatorId;
    private LocalDateTime updatedAt;

    // ---- 联表附加字段 ----
    private String studentUsername;
    private String studentName;
    private String activityTitle;
    private String activityLocation;
    private String clubName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime regEndTime;
    private String checkinMode;
    private ActivityStatus activityStatus;

    public String getStatusLabel() { return status == null ? "" : status.getLabel(); }
    public String getStatusName() { return status == null ? "" : status.name(); }
    public String getActivityStatusLabel() { return activityStatus == null ? "" : activityStatus.getLabel(); }
    public String getActivityStatusName() { return activityStatus == null ? "" : activityStatus.name(); }

    public String getMethodLabel() {
        if ("CODE".equals(checkinMethod)) {
            return "签到码";
        }
        if ("FORM".equals(checkinMethod)) {
            return "表单签到";
        }
        if ("MANUAL".equals(checkinMethod)) {
            return "负责人补签";
        }
        return "";
    }

    public String getCheckinModeLabel() { return "FORM".equals(checkinMode) ? "表单签到" : "签到码"; }
    public String getRegisteredAtText() { return DateTimes.format(registeredAt); }
    public String getCancelledAtText() { return DateTimes.format(cancelledAt); }
    public String getCheckinTimeText() { return DateTimes.format(checkinTime); }
    public String getStartTimeText() { return DateTimes.format(startTime); }
    public String getEndTimeText() { return DateTimes.format(endTime); }
    public String getRegEndTimeText() { return DateTimes.format(regEndTime); }

    public Long getRegId() { return regId; }
    public void setRegId(Long regId) { this.regId = regId; }
    public Long getActivityId() { return activityId; }
    public void setActivityId(Long activityId) { this.activityId = activityId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public RegistrationStatus getStatus() { return status; }
    public void setStatus(RegistrationStatus status) { this.status = status; }
    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(LocalDateTime registeredAt) { this.registeredAt = registeredAt; }
    public LocalDateTime getCancelledAt() { return cancelledAt; }
    public void setCancelledAt(LocalDateTime cancelledAt) { this.cancelledAt = cancelledAt; }
    public LocalDateTime getCheckinTime() { return checkinTime; }
    public void setCheckinTime(LocalDateTime checkinTime) { this.checkinTime = checkinTime; }
    public String getCheckinMethod() { return checkinMethod; }
    public void setCheckinMethod(String checkinMethod) { this.checkinMethod = checkinMethod; }
    public Long getCheckinOperatorId() { return checkinOperatorId; }
    public void setCheckinOperatorId(Long checkinOperatorId) { this.checkinOperatorId = checkinOperatorId; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public String getStudentUsername() { return studentUsername; }
    public void setStudentUsername(String studentUsername) { this.studentUsername = studentUsername; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getActivityTitle() { return activityTitle; }
    public void setActivityTitle(String activityTitle) { this.activityTitle = activityTitle; }
    public String getActivityLocation() { return activityLocation; }
    public void setActivityLocation(String activityLocation) { this.activityLocation = activityLocation; }
    public String getClubName() { return clubName; }
    public void setClubName(String clubName) { this.clubName = clubName; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public LocalDateTime getRegEndTime() { return regEndTime; }
    public void setRegEndTime(LocalDateTime regEndTime) { this.regEndTime = regEndTime; }
    public String getCheckinMode() { return checkinMode; }
    public void setCheckinMode(String checkinMode) { this.checkinMode = checkinMode; }
    public ActivityStatus getActivityStatus() { return activityStatus; }
    public void setActivityStatus(ActivityStatus activityStatus) { this.activityStatus = activityStatus; }
}
