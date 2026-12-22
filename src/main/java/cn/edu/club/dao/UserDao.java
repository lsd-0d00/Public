package cn.edu.club.dao;

import cn.edu.club.domain.User;
import cn.edu.club.enums.Role;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** sys_user 表数据访问 */
public class UserDao extends BaseDao {

    private static final String COLS = "user_id, username, password_hash, real_name, role, status, last_login_at, created_at, updated_at";

    public User findByUsername(Connection conn, String username) throws SQLException {
        return one(conn, "SELECT " + COLS + " FROM sys_user WHERE username = ?", User.class, username);
    }

    public User findById(Connection conn, long userId) throws SQLException {
        return one(conn, "SELECT " + COLS + " FROM sys_user WHERE user_id = ?", User.class, userId);
    }

    public boolean existsUsername(Connection conn, String username) throws SQLException {
        return count(conn, "SELECT COUNT(*) FROM sys_user WHERE username = ?", username) > 0;
    }

    public long insert(Connection conn, String username, String passwordHash, String realName, Role role) throws SQLException {
        return insert(conn,
                "INSERT INTO sys_user (username, password_hash, real_name, role, status) VALUES (?, ?, ?, ?, 1)",
                username, passwordHash, realName, role.name());
    }

    public int updateLastLogin(Connection conn, long userId) throws SQLException {
        return update(conn, "UPDATE sys_user SET last_login_at = NOW() WHERE user_id = ?", userId);
    }

    public int updatePassword(Connection conn, long userId, String passwordHash) throws SQLException {
        return update(conn, "UPDATE sys_user SET password_hash = ? WHERE user_id = ?", passwordHash, userId);
    }

    public int updateStatus(Connection conn, long userId, int status) throws SQLException {
        return update(conn, "UPDATE sys_user SET status = ? WHERE user_id = ?", status, userId);
    }

    public List<User> listByRole(Connection conn, Role role) throws SQLException {
        return list(conn, "SELECT " + COLS + " FROM sys_user WHERE role = ? ORDER BY user_id", User.class, role.name());
    }
}
