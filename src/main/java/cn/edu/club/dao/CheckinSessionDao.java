package cn.edu.club.dao;

import cn.edu.club.domain.CheckinSession;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;

/** checkin_session 表数据访问：每个活动一条记录，保存当前签到码摘要与有效期 */
public class CheckinSessionDao extends BaseDao {

    private static final String COLS = "session_id, activity_id, status, code_hash, code_expire_at, "
            + "opened_by, opened_at, closed_at, updated_at";

    public CheckinSession findByActivity(Connection conn, long activityId) throws SQLException {
        return one(conn, "SELECT " + COLS + " FROM checkin_session WHERE activity_id = ?", CheckinSession.class, activityId);
    }

    public CheckinSession lockByActivity(Connection conn, long activityId) throws SQLException {
        return one(conn, "SELECT " + COLS + " FROM checkin_session WHERE activity_id = ? FOR UPDATE",
                CheckinSession.class, activityId);
    }

    /** CODE 模式开启签到：不存在则插入，存在则覆盖为新会话与签到码 */
    public int openCode(Connection conn, long activityId, String codeHash, LocalDateTime expireAt, long openedBy) throws SQLException {
        return update(conn,
                "INSERT INTO checkin_session (activity_id, status, code_hash, code_expire_at, opened_by, opened_at, closed_at) "
                        + "VALUES (?, 'OPEN', ?, ?, ?, NOW(), NULL) "
                        + "ON DUPLICATE KEY UPDATE status = 'OPEN', code_hash = VALUES(code_hash), "
                        + "code_expire_at = VALUES(code_expire_at), opened_by = VALUES(opened_by), "
                        + "opened_at = NOW(), closed_at = NULL",
                activityId, codeHash, expireAt, openedBy);
    }

    /** FORM 模式开启签到：无需签到码 */
    public int openForm(Connection conn, long activityId, long openedBy) throws SQLException {
        return update(conn,
                "INSERT INTO checkin_session (activity_id, status, opened_by, opened_at, closed_at) "
                        + "VALUES (?, 'OPEN', ?, NOW(), NULL) "
                        + "ON DUPLICATE KEY UPDATE status = 'OPEN', code_hash = NULL, code_expire_at = NULL, "
                        + "opened_by = VALUES(opened_by), opened_at = NOW(), closed_at = NULL",
                activityId, openedBy);
    }

    public int refreshCode(Connection conn, long activityId, String codeHash, LocalDateTime expireAt) throws SQLException {
        return update(conn,
                "UPDATE checkin_session SET code_hash = ?, code_expire_at = ? WHERE activity_id = ? AND status = 'OPEN'",
                codeHash, expireAt, activityId);
    }

    public int close(Connection conn, long activityId) throws SQLException {
        return update(conn,
                "UPDATE checkin_session SET status = 'CLOSED', closed_at = NOW(), code_hash = NULL, code_expire_at = NULL "
                        + "WHERE activity_id = ? AND status = 'OPEN'",
                activityId);
    }

    /** 定时任务：活动已结束或已取消的签到会话统一关闭 */
    public int closeFinishedSessions(Connection conn) throws SQLException {
        return update(conn,
                "UPDATE checkin_session cs JOIN activity a ON cs.activity_id = a.activity_id "
                        + "SET cs.status = 'CLOSED', cs.closed_at = NOW(), cs.code_hash = NULL, cs.code_expire_at = NULL "
                        + "WHERE cs.status = 'OPEN' AND a.status IN ('ENDED', 'CANCELLED', 'ARCHIVED')");
    }
}
