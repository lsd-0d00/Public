package cn.edu.club.enums;

/** 发布权限申请单状态 */
public enum ApplyStatus {
    PENDING("待审核"),
    APPROVED("已通过"),
    REJECTED("已驳回");

    private final String label;

    ApplyStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
