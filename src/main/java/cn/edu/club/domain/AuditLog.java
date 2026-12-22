package cn.edu.club.domain;

import cn.edu.club.util.DateTimes;

import java.time.LocalDateTime;

/** 操作审计日志（audit_log） */
public class AuditLog {

    private Long logId;
    private Long operatorId;
    private String operatorRole;
    private String action;
    private String targetType;
    private Long targetId;
    private String detail;
    private String ip;
    private LocalDateTime createdAt;

    // ---- 联表附加字段 ----
    private String operatorName;
    private String operatorUsername;

    public String getCreatedAtText() { return DateTimes.format(createdAt); }

    public String getOperatorDisplay() {
        if (operatorName != null && !operatorName.isEmpty()) {
            return operatorName;
        }
        if (operatorUsername != null && !operatorUsername.isEmpty()) {
            return operatorUsername;
        }
        return operatorId == null ? "系统" : ("用户#" + operatorId);
    }

    public String getRoleLabel() {
        if ("ADMIN".equals(operatorRole)) return "管理员";
        if ("LEADER".equals(operatorRole)) return "负责人";
        if ("STUDENT".equals(operatorRole)) return "学生";
        if ("SYSTEM".equals(operatorRole)) return "系统";
        return operatorRole == null ? "" : operatorRole;
    }

    public Long getLogId() { return logId; }
    public void setLogId(Long logId) { this.logId = logId; }
    public Long getOperatorId() { return operatorId; }
    public void setOperatorId(Long operatorId) { this.operatorId = operatorId; }
    public String getOperatorRole() { return operatorRole; }
    public void setOperatorRole(String operatorRole) { this.operatorRole = operatorRole; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getTargetType() { return targetType; }
    public void setTargetType(String targetType) { this.targetType = targetType; }
    public Long getTargetId() { return targetId; }
    public void setTargetId(Long targetId) { this.targetId = targetId; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getOperatorName() { return operatorName; }
    public void setOperatorName(String operatorName) { this.operatorName = operatorName; }
    public String getOperatorUsername() { return operatorUsername; }
    public void setOperatorUsername(String operatorUsername) { this.operatorUsername = operatorUsername; }
}
