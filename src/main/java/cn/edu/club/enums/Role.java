package cn.edu.club.enums;

/** 系统角色：与 sys_user.role 取值一致 */
public enum Role {
    STUDENT("普通学生"),
    LEADER("社团负责人"),
    ADMIN("社团管理员");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
