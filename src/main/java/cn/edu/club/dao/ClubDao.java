package cn.edu.club.dao;

import cn.edu.club.domain.Club;
import cn.edu.club.enums.AccountStatus;
import cn.edu.club.enums.PublishStatus;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** club 表数据访问 */
public class ClubDao extends BaseDao {

    private static final String COLS = "c.club_id, c.leader_id, c.club_name, c.category, c.description, "
            + "c.account_status, c.publish_status, c.created_at, c.updated_at";

    public Club findById(Connection conn, long clubId) throws SQLException {
        return one(conn, "SELECT " + COLS + " FROM club c WHERE c.club_id = ?", Club.class, clubId);
    }

    public Club findByLeaderId(Connection conn, long leaderId) throws SQLException {
        return one(conn, "SELECT " + COLS + " FROM club c WHERE c.leader_id = ?", Club.class, leaderId);
    }

    public Club findByName(Connection conn, String clubName) throws SQLException {
        return one(conn, "SELECT " + COLS + " FROM club c WHERE c.club_name = ?", Club.class, clubName);
    }

    public long insert(Connection conn, long leaderId, String clubName, String category, String description) throws SQLException {
        return insert(conn,
                "INSERT INTO club (leader_id, club_name, category, description, account_status, publish_status) "
                        + "VALUES (?, ?, ?, ?, 'ACTIVE', 'NONE')",
                leaderId, clubName, category, description);
    }

    public int updateInfo(Connection conn, long clubId, String clubName, String category, String description) throws SQLException {
        return update(conn, "UPDATE club SET club_name = ?, category = ?, description = ? WHERE club_id = ?",
                clubName, category, description, clubId);
    }

    public int updateAccountStatus(Connection conn, long clubId, AccountStatus status) throws SQLException {
        return update(conn, "UPDATE club SET account_status = ? WHERE club_id = ?", status.name(), clubId);
    }

    public int updatePublishStatus(Connection conn, long clubId, PublishStatus status) throws SQLException {
        return update(conn, "UPDATE club SET publish_status = ? WHERE club_id = ?", status.name(), clubId);
    }

    public List<Club> listAllWithLeader(Connection conn) throws SQLException {
        String sql = "SELECT " + COLS + ", u.username AS leaderUsername, u.real_name AS leaderRealName, "
                + "u.status AS leaderStatus, u.last_login_at AS leaderLastLoginAt "
                + "FROM club c JOIN sys_user u ON c.leader_id = u.user_id ORDER BY c.club_id DESC";
        return list(conn, sql, Club.class);
    }
}
