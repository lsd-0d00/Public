package cn.edu.club.enums;

/** 社团账号状态：ACTIVE 启用 / DISABLED 停用 */
public enum AccountStatus {
    ACTIVE("启用"),
    DISABLED("停用");

    private final String label;

    AccountStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
