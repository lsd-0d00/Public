package cn.edu.club.domain;

import cn.edu.club.enums.AccountStatus;
import cn.edu.club.enums.PublishStatus;
import cn.edu.club.util.DateTimes;

import java.time.LocalDateTime;

/** 社团（club）：一个社团对应一个负责人账号 */
public class Club {

    private Long clubId;
    private Long leaderId;
    private String clubName;
    private String category;
    private String description;
    private AccountStatus accountStatus;
    private PublishStatus publishStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ---- 联表查询附加字段（不落库） ----
    private String leaderUsername;
    private String leaderRealName;
    private Integer leaderStatus;
    private LocalDateTime leaderLastLoginAt;

    public String getAccountStatusLabel() { return accountStatus == null ? "" : accountStatus.getLabel(); }
    public String getPublishStatusLabel() { return publishStatus == null ? "" : publishStatus.getLabel(); }
    public String getLeaderStatusLabel() { return leaderStatus != null && leaderStatus == 1 ? "启用" : "停用"; }
    public String getCreatedAtText() { return DateTimes.format(createdAt); }
    public String getLeaderLastLoginText() { return DateTimes.format(leaderLastLoginAt); }
    public String getPublishStatusName() { return publishStatus == null ? "" : publishStatus.name(); }
    public String getAccountStatusName() { return accountStatus == null ? "" : accountStatus.name(); }

    public Long getClubId() { return clubId; }
    public void setClubId(Long clubId) { this.clubId = clubId; }
    public Long getLeaderId() { return leaderId; }
    public void setLeaderId(Long leaderId) { this.leaderId = leaderId; }
    public String getClubName() { return clubName; }
    public void setClubName(String clubName) { this.clubName = clubName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public AccountStatus getAccountStatus() { return accountStatus; }
    public void setAccountStatus(AccountStatus accountStatus) { this.accountStatus = accountStatus; }
    public PublishStatus getPublishStatus() { return publishStatus; }
    public void setPublishStatus(PublishStatus publishStatus) { this.publishStatus = publishStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public String getLeaderUsername() { return leaderUsername; }
    public void setLeaderUsername(String leaderUsername) { this.leaderUsername = leaderUsername; }
    public String getLeaderRealName() { return leaderRealName; }
    public void setLeaderRealName(String leaderRealName) { this.leaderRealName = leaderRealName; }
    public Integer getLeaderStatus() { return leaderStatus; }
    public void setLeaderStatus(Integer leaderStatus) { this.leaderStatus = leaderStatus; }
    public LocalDateTime getLeaderLastLoginAt() { return leaderLastLoginAt; }
    public void setLeaderLastLoginAt(LocalDateTime leaderLastLoginAt) { this.leaderLastLoginAt = leaderLastLoginAt; }
}
