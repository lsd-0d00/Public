package cn.edu.club.domain;

import cn.edu.club.enums.Role;
import cn.edu.club.util.DateTimes;

import java.time.LocalDateTime;

/** 系统用户（sys_user）：学生、社团负责人、社团管理员共用一张表 */
public class User {

    private Long userId;
    private String username;
    private String passwordHash;
    private String realName;
    private Role role;
    private Integer status;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public boolean isEnabled() {
        return status != null && status == 1;
    }

    public String getRoleName() {
        return role == null ? "" : role.name();
    }

    public String getRoleLabel() {
        return role == null ? "" : role.getLabel();
    }

    public String getStatusLabel() {
        return isEnabled() ? "启用" : "停用";
    }

    public String getLastLoginText() {
        return DateTimes.format(lastLoginAt);
    }

    public String getCreatedAtText() {
        return DateTimes.format(createdAt);
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(LocalDateTime lastLoginAt) { this.lastLoginAt = lastLoginAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
