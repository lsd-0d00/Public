package cn.edu.club.dao;

import cn.edu.club.domain.Registration;
import cn.edu.club.enums.RegistrationStatus;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** activity_registration 表数据访问：报名、取消、签到、缺席、名单查询 */
public class RegistrationDao extends BaseDao {

    private static final String COLS = "r.reg_id, r.activity_id, r.student_id, r.status, r.registered_at, "
            + "r.cancelled_at, r.checkin_time, r.checkin_method, r.checkin_operator_id, r.updated_at";

    private static final String DETAIL_SQL = "SELECT " + COLS + ", a.title AS activityTitle, "
            + "a.location AS activityLocation, a.start_time AS startTime, a.end_time AS endTime, "
            + "a.reg_end_time AS regEndTime, a.checkin_mode AS checkinMode, a.status AS activityStatus, "
            + "c.club_name AS clubName FROM activity_registration r "
            + "JOIN activity a ON r.activity_id = a.activity_id "
            + "JOIN club c ON a.club_id = c.club_id ";

    public Registration find(Connection conn, long activityId, long studentId) throws SQLException {
        return one(conn, "SELECT " + COLS + " FROM activity_registration r WHERE r.activity_id = ? AND r.student_id = ?",
                Registration.class, activityId, studentId);
    }

    public Registration findById(Connection conn, long regId) throws SQLException {
        return one(conn, "SELECT " + COLS + " FROM activity_registration r WHERE r.reg_id = ?", Registration.class, regId);
    }

    public long insert(Connection conn, long activityId, long studentId) throws SQLException {
        return insert(conn,
                "INSERT INTO activity_registration (activity_id, student_id, status) VALUES (?, ?, 'SIGNED')",
                activityId, studentId);
    }

    /** 取消后在报名窗口内重新报名：复用原记录（唯一键 (activity_id, student_id)） */
    public int reactivate(Connection conn, long regId) throws SQLException {
        return update(conn,
                "UPDATE activity_registration SET status = 'SIGNED', cancelled_at = NULL, checkin_time = NULL, "
                        + "checkin_method = NULL, checkin_operator_id = NULL WHERE reg_id = ? AND status = 'CANCELLED'",
                regId);
    }

    public int cancel(Connection conn, long regId) throws SQLException {
        return update(conn,
                "UPDATE activity_registration SET status = 'CANCELLED', cancelled_at = NOW() "
                        + "WHERE reg_id = ? AND status = 'SIGNED'",
                regId);
    }

    public Registration lockByActivityAndStudent(Connection conn, long activityId, long studentId) throws SQLException {
        return one(conn,
                "SELECT " + COLS + " FROM activity_registration r WHERE r.activity_id = ? AND r.student_id = ? FOR UPDATE",
                Registration.class, activityId, studentId);
    }

    public Registration lockById(Connection conn, long regId) throws SQLException {
        return one(conn, "SELECT " + COLS + " FROM activity_registration r WHERE r.reg_id = ? FOR UPDATE",
                Registration.class, regId);
    }

    /** 签到/补签：仅 SIGNED 可更新为 CHECKED_IN，防止重复签到与并发覆盖 */
    public int markCheckedIn(Connection conn, long regId, String method, Long operatorId) throws SQLException {
        return update(conn,
                "UPDATE activity_registration SET status = 'CHECKED_IN', checkin_time = NOW(), "
                        + "checkin_method = ?, checkin_operator_id = ? WHERE reg_id = ? AND status = 'SIGNED'",
                method, operatorId, regId);
    }

    /** 定时任务：已结束活动仍未签到的记录统一标记缺席 */
    public int markAbsentForEnded(Connection conn) throws SQLException {
        return update(conn,
                "UPDATE activity_registration r JOIN activity a ON r.activity_id = a.activity_id "
                        + "SET r.status = 'ABSENT' WHERE r.status = 'SIGNED' AND a.status = 'ENDED'");
    }

    public List<Registration> listByStudent(Connection conn, long studentId) throws SQLException {
        return list(conn, DETAIL_SQL + "WHERE r.student_id = ? ORDER BY r.registered_at DESC", Registration.class, studentId);
    }

    public Registration findDetailByActivityAndStudent(Connection conn, long activityId, long studentId) throws SQLException {
        return one(conn, DETAIL_SQL + "WHERE r.activity_id = ? AND r.student_id = ?",
                Registration.class, activityId, studentId);
    }

    public List<Registration> listByActivity(Connection conn, long activityId, RegistrationStatus status) throws SQLException {
        String sql = "SELECT " + COLS + ", u.username AS studentUsername, u.real_name AS studentName "
                + "FROM activity_registration r JOIN sys_user u ON r.student_id = u.user_id "
                + "WHERE r.activity_id = ? ";
        if (status == null) {
            return list(conn, sql + "ORDER BY r.registered_at ASC", Registration.class, activityId);
        }
        return list(conn, sql + "AND r.status = ? ORDER BY r.registered_at ASC", Registration.class, activityId, status.name());
    }

    public int countByStatus(Connection conn, long activityId, RegistrationStatus status) throws SQLException {
        return (int) count(conn,
                "SELECT COUNT(*) FROM activity_registration WHERE activity_id = ? AND status = ?",
                activityId, status.name());
    }

    /** 有效报名人数（含已签到、缺席，不含已取消） */
    public int countValid(Connection conn, long activityId) throws SQLException {
        return (int) count(conn,
                "SELECT COUNT(*) FROM activity_registration WHERE activity_id = ? AND status <> 'CANCELLED'",
                activityId);
    }
}
