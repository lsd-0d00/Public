package cn.edu.club.enums;

/** 社团发布权限状态：NONE -> PENDING -> APPROVED / REJECTED；APPROVED -> REVOKED */
public enum PublishStatus {
    NONE("未申请"),
    PENDING("待审核"),
    APPROVED("已开通"),
    REJECTED("已驳回"),
    REVOKED("已撤销");

    private final String label;

    PublishStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
