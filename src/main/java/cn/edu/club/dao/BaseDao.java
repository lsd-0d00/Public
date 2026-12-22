package cn.edu.club.dao;

import cn.edu.club.util.RowMappers;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.ResultSetHandler;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO 基类：封装 DBUtils QueryRunner。
 * 所有方法都显式接收 Connection，由 Service 通过 TransactionManager 获取并控制事务，
 * 因此一个业务方法内的多次 DAO 调用天然处于同一事务中。
 */
public abstract class BaseDao {

    protected final QueryRunner run = new QueryRunner();

    protected <T> T one(Connection conn, String sql, Class<T> type, Object... params) throws SQLException {
        return run.query(conn, sql, RowMappers.one(type), params);
    }

    protected <T> List<T> list(Connection conn, String sql, Class<T> type, Object... params) throws SQLException {
        return run.query(conn, sql, RowMappers.list(type), params);
    }

    protected int update(Connection conn, String sql, Object... params) throws SQLException {
        return run.update(conn, sql, params);
    }

    /** 执行 INSERT 并返回自增主键 */
    protected long insert(Connection conn, String sql, Object... params) throws SQLException {
        Long id = run.insert(conn, sql, rs -> rs.next() ? rs.getLong(1) : 0L, params);
        return id == null ? 0L : id;
    }

    /** 查询单列 COUNT/SUM 等数值 */
    protected long count(Connection conn, String sql, Object... params) throws SQLException {
        Long n = run.query(conn, sql, rs -> rs.next() ? rs.getLong(1) : 0L, params);
        return n == null ? 0L : n;
    }

    /** 查询单列字符串列表（去重后的取值集合等） */
    protected List<String> stringList(Connection conn, String sql, Object... params) throws SQLException {
        return run.query(conn, sql, rs -> {
            List<String> result = new ArrayList<String>();
            while (rs.next()) {
                result.add(rs.getString(1));
            }
            return result;
        }, params);
    }
}
