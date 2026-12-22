package cn.edu.club.domain;

import cn.edu.club.enums.ApplyStatus;
import cn.edu.club.util.DateTimes;

import java.time.LocalDateTime;

/** 社团发布权限申请单（club_publish_apply） */
public class ClubPublishApply {

    private Long applyId;
    private Long clubId;
    private String applyReason;
    private ApplyStatus status;
    private Long reviewerId;
    private String reviewComment;
    private LocalDateTime appliedAt;
    private LocalDateTime reviewedAt;

    // ---- 联表附加字段 ----
    private String clubName;
    private String leaderName;
    private String reviewerName;

    public String getStatusLabel() { return status == null ? "" : status.getLabel(); }
    public String getStatusName() { return status == null ? "" : status.name(); }
    public String getAppliedAtText() { return DateTimes.format(appliedAt); }
    public String getReviewedAtText() { return DateTimes.format(reviewedAt); }

    public Long getApplyId() { return applyId; }
    public void setApplyId(Long applyId) { this.applyId = applyId; }
    public Long getClubId() { return clubId; }
    public void setClubId(Long clubId) { this.clubId = clubId; }
    public String getApplyReason() { return applyReason; }
    public void setApplyReason(String applyReason) { this.applyReason = applyReason; }
    public ApplyStatus getStatus() { return status; }
    public void setStatus(ApplyStatus status) { this.status = status; }
    public Long getReviewerId() { return reviewerId; }
    public void setReviewerId(Long reviewerId) { this.reviewerId = reviewerId; }
    public String getReviewComment() { return reviewComment; }
    public void setReviewComment(String reviewComment) { this.reviewComment = reviewComment; }
    public LocalDateTime getAppliedAt() { return appliedAt; }
    public void setAppliedAt(LocalDateTime appliedAt) { this.appliedAt = appliedAt; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
    public String getClubName() { return clubName; }
    public void setClubName(String clubName) { this.clubName = clubName; }
    public String getLeaderName() { return leaderName; }
    public void setLeaderName(String leaderName) { this.leaderName = leaderName; }
    public String getReviewerName() { return reviewerName; }
    public void setReviewerName(String reviewerName) { this.reviewerName = reviewerName; }
}
