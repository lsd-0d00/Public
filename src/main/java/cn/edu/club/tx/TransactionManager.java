package cn.edu.club.tx;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * 事务管理器：通过 ThreadLocal 把同一个 Connection 绑定到当前线程，
 * Service 显式调用 begin / commit / rollback / close，DAO 只使用传入的 Connection。
 */
public final class TransactionManager {

    private static final ThreadLocal<Connection> HOLDER = new ThreadLocal<Connection>();
    private static volatile DataSource dataSource;

    private TransactionManager() {
    }

    public static void init(DataSource ds) {
        dataSource = ds;
    }

    public static Connection begin() throws SQLException {
        if (dataSource == null) {
            throw new SQLException("数据源尚未初始化");
        }
        Connection conn = dataSource.getConnection();
        conn.setAutoCommit(false);
        HOLDER.set(conn);
        return conn;
    }

    public static Connection current() {
        return HOLDER.get();
    }

    public static void commit(Connection conn) throws SQLException {
        if (conn != null) {
            conn.commit();
        }
    }

    public static void rollback(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignore) {
                // rollback 失败不覆盖原始异常
            }
        }
    }

    public static void close(Connection conn) {
        HOLDER.remove();
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignore) {
                // ignore
            }
            try {
                conn.close();
            } catch (SQLException ignore) {
                // ignore
            }
        }
    }
}
