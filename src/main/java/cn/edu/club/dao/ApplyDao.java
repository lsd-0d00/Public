package cn.edu.club.dao;

import cn.edu.club.domain.ClubPublishApply;
import cn.edu.club.enums.ApplyStatus;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** club_publish_apply 表数据访问 */
public class ApplyDao extends BaseDao {

    private static final String JOIN_SQL = "SELECT a.apply_id, a.club_id, a.apply_reason, a.status, a.reviewer_id, "
            + "a.review_comment, a.applied_at, a.reviewed_at, c.club_name AS clubName, "
            + "u.real_name AS leaderName, r.real_name AS reviewerName "
            + "FROM club_publish_apply a "
            + "JOIN club c ON a.club_id = c.club_id "
            + "JOIN sys_user u ON c.leader_id = u.user_id "
            + "LEFT JOIN sys_user r ON a.reviewer_id = r.user_id ";

    public long insert(Connection conn, long clubId, String applyReason) throws SQLException {
        return insert(conn,
                "INSERT INTO club_publish_apply (club_id, apply_reason, status) VALUES (?, ?, 'PENDING')",
                clubId, applyReason);
    }

    public ClubPublishApply findById(Connection conn, long applyId) throws SQLException {
        return one(conn, JOIN_SQL + "WHERE a.apply_id = ?", ClubPublishApply.class, applyId);
    }

    public ClubPublishApply findLatestByClub(Connection conn, long clubId) throws SQLException {
        return one(conn, JOIN_SQL + "WHERE a.club_id = ? ORDER BY a.apply_id DESC LIMIT 1", ClubPublishApply.class, clubId);
    }

    public List<ClubPublishApply> listByClub(Connection conn, long clubId) throws SQLException {
        return list(conn, JOIN_SQL + "WHERE a.club_id = ? ORDER BY a.apply_id DESC", ClubPublishApply.class, clubId);
    }

    public List<ClubPublishApply> listAll(Connection conn, ApplyStatus status) throws SQLException {
        if (status == null) {
            return list(conn, JOIN_SQL + "ORDER BY (a.status = 'PENDING') DESC, a.applied_at DESC, a.apply_id DESC",
                    ClubPublishApply.class);
        }
        return list(conn, JOIN_SQL + "WHERE a.status = ? ORDER BY a.applied_at DESC, a.apply_id DESC",
                ClubPublishApply.class, status.name());
    }

    public int review(Connection conn, long applyId, ApplyStatus status, long reviewerId, String comment) throws SQLException {
        return update(conn,
                "UPDATE club_publish_apply SET status = ?, reviewer_id = ?, review_comment = ?, reviewed_at = NOW() "
                        + "WHERE apply_id = ? AND status = 'PENDING'",
                status.name(), reviewerId, comment, applyId);
    }

    public long countPendingByClub(Connection conn, long clubId) throws SQLException {
        return count(conn, "SELECT COUNT(*) FROM club_publish_apply WHERE club_id = ? AND status = 'PENDING'", clubId);
    }
}
