package cn.edu.club.dao;

import cn.edu.club.domain.AuditLog;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** audit_log 表数据访问：只增不改，管理员按条件分页查询 */
public class AuditLogDao extends BaseDao {

    private static final String FROM_SQL = "FROM audit_log l LEFT JOIN sys_user u ON l.operator_id = u.user_id ";
    private static final String SELECT_SQL = "SELECT l.log_id, l.operator_id, l.operator_role, l.action, l.target_type, "
            + "l.target_id, l.detail, l.ip, l.created_at, u.real_name AS operatorName, u.username AS operatorUsername ";

    /** 查询条件与参数载体，避免分页列表与总数两次拼条件不一致 */
    private static final class Filter {
        final String where;
        final List<Object> args;

        Filter(String where, List<Object> args) {
            this.where = where;
            this.args = args;
        }
    }

    private Filter buildFilter(String action, String operator, LocalDateTime from, LocalDateTime to) {
        StringBuilder where = new StringBuilder("WHERE 1 = 1 ");
        List<Object> args = new ArrayList<Object>();
        if (action != null && !action.trim().isEmpty()) {
            where.append("AND l.action = ? ");
            args.add(action.trim());
        }
        if (operator != null && !operator.trim().isEmpty()) {
            where.append("AND (u.username LIKE ? OR u.real_name LIKE ?) ");
            String like = "%" + operator.trim() + "%";
            args.add(like);
            args.add(like);
        }
        if (from != null) {
            where.append("AND l.created_at >= ? ");
            args.add(from);
        }
        if (to != null) {
            where.append("AND l.created_at <= ? ");
            args.add(to);
        }
        return new Filter(where.toString(), args);
    }

    public long insert(Connection conn, Long operatorId, String operatorRole, String action, String targetType,
                       Long targetId, String detail, String ip) throws SQLException {
        return insert(conn,
                "INSERT INTO audit_log (operator_id, operator_role, action, target_type, target_id, detail, ip) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                operatorId, operatorRole, action, targetType, targetId, detail, ip);
    }

    public List<AuditLog> list(Connection conn, String action, String operator, LocalDateTime from, LocalDateTime to,
                               int offset, int size) throws SQLException {
        Filter f = buildFilter(action, operator, from, to);
        List<Object> params = new ArrayList<Object>(f.args);
        params.add(size);
        params.add(offset);
        String sql = SELECT_SQL + FROM_SQL + f.where + "ORDER BY l.log_id DESC LIMIT ? OFFSET ?";
        return list(conn, sql, AuditLog.class, params.toArray());
    }

    public long count(Connection conn, String action, String operator, LocalDateTime from, LocalDateTime to) throws SQLException {
        Filter f = buildFilter(action, operator, from, to);
        return count(conn, "SELECT COUNT(*) " + FROM_SQL + f.where, f.args.toArray());
    }

    public List<String> distinctActions(Connection conn) throws SQLException {
        return stringList(conn, "SELECT DISTINCT action FROM audit_log ORDER BY action");
    }
}
