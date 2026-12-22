package cn.edu.club.enums;

/** 活动主状态机：DRAFT -> PUBLISHED -> ENDED -> ARCHIVED；PUBLISHED -> CANCELLED -> ARCHIVED */
public enum ActivityStatus {
    DRAFT("草稿"),
    PUBLISHED("已发布"),
    CANCELLED("已取消"),
    ENDED("已结束"),
    ARCHIVED("已归档");

    private final String label;

    ActivityStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
