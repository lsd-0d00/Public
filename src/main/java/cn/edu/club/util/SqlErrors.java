package cn.edu.club.util;

import java.sql.SQLException;

/** SQL 异常识别工具：用于把唯一键冲突翻译为业务异常 */
public final class SqlErrors {

    private static final int ER_DUP_ENTRY = 1062;

    private SqlErrors() {
    }

    public static boolean isDuplicateKey(SQLException e) {
        SQLException cur = e;
        while (cur != null) {
            if (cur.getErrorCode() == ER_DUP_ENTRY || "23000".equals(cur.getSQLState())) {
                if (cur.getErrorCode() == ER_DUP_ENTRY) {
                    return true;
                }
            }
            cur = cur.getNextException();
        }
        return false;
    }
}
