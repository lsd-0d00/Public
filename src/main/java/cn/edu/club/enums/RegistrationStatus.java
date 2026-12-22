package cn.edu.club.enums;

/** 报名记录状态：SIGNED(已报名) / CHECKED_IN(已签到) / ABSENT(缺席) / CANCELLED(已取消) */
public enum RegistrationStatus {
    SIGNED("已报名"),
    CHECKED_IN("已签到"),
    ABSENT("缺席"),
    CANCELLED("已取消");

    private final String label;

    RegistrationStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
