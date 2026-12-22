package cn.edu.club.enums;

/**
 * 报名子状态（派生值，不落库）：由活动状态、当前时间、报名窗口与名额实时计算，
 * 用于页面标签与"满额自动关闭报名"的展示。
 */
public enum RegState {
    UPCOMING("未开始"),
    OPEN("报名中"),
    FULL("名额已满"),
    CLOSED("已截止"),
    CANCELLED("已取消"),
    ENDED("已结束");

    private final String label;

    RegState(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
