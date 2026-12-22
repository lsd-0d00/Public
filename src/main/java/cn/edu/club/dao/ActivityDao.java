package cn.edu.club.dao;

import cn.edu.club.domain.Activity;
import cn.edu.club.enums.ActivityStatus;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** activity 表数据访问：包含原子占座、条件发布、取消与归档等关键 SQL */
public class ActivityDao extends BaseDao {

    private static final String SELECT = "SELECT a.activity_id, a.club_id, a.title, a.description, a.location, "
            + "a.start_time, a.end_time, a.reg_start_time, a.reg_end_time, a.capacity, a.registered_count, "
            + "a.checkin_mode, a.status, a.cancel_reason, a.created_by, a.published_at, a.archived_at, "
            + "a.created_at, a.updated_at, c.club_name AS clubName, "
            + "(SELECT COUNT(*) FROM activity_registration r WHERE r.activity_id = a.activity_id AND r.status = 'CHECKED_IN') AS checkedInCount "
            + "FROM activity a JOIN club c ON a.club_id = c.club_id ";

    public long insert(Connection conn, Activity a) throws SQLException {
        return insert(conn,
                "INSERT INTO activity (club_id, title, description, location, start_time, end_time, reg_start_time, "
                        + "reg_end_time, capacity, registered_count, checkin_mode, status, created_by) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, 'DRAFT', ?)",
                a.getClubId(), a.getTitle(), a.getDescription(), a.getLocation(), a.getStartTime(), a.getEndTime(),
                a.getRegStartTime(), a.getRegEndTime(), a.getCapacity(), a.getCheckinMode(), a.getCreatedBy());
    }

    public int updateDraft(Connection conn, Activity a) throws SQLException {
        return update(conn,
                "UPDATE activity SET title = ?, description = ?, location = ?, start_time = ?, end_time = ?, "
                        + "reg_start_time = ?, reg_end_time = ?, capacity = ?, checkin_mode = ? "
                        + "WHERE activity_id = ? AND club_id = ? AND status = 'DRAFT'",
                a.getTitle(), a.getDescription(), a.getLocation(), a.getStartTime(), a.getEndTime(),
                a.getRegStartTime(), a.getRegEndTime(), a.getCapacity(), a.getCheckinMode(),
                a.getActivityId(), a.getClubId());
    }

    public Activity findById(Connection conn, long activityId) throws SQLException {
        return one(conn, SELECT + "WHERE a.activity_id = ?", Activity.class, activityId);
    }

    public Activity findOwned(Connection conn, long activityId, long clubId) throws SQLException {
        return one(conn, SELECT + "WHERE a.activity_id = ? AND a.club_id = ?", Activity.class, activityId, clubId);
    }

    public List<Activity> listPublished(Connection conn, String keyword, String category) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT);
        sql.append("WHERE a.status = 'PUBLISHED' AND c.publish_status = 'APPROVED' AND c.account_status = 'ACTIVE' ");
        List<Object> args = new ArrayList<Object>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (a.title LIKE ? OR a.location LIKE ? OR c.club_name LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            args.add(like);
            args.add(like);
            args.add(like);
        }
        if (category != null && !category.trim().isEmpty()) {
            sql.append("AND c.category = ? ");
            args.add(category.trim());
        }
        sql.append("ORDER BY a.reg_end_time ASC, a.start_time ASC");
        return list(conn, sql.toString(), Activity.class, args.toArray());
    }

    public List<Activity> listByClub(Connection conn, long clubId, ActivityStatus status) throws SQLException {
        if (status == null) {
            return list(conn, SELECT + "WHERE a.club_id = ? ORDER BY a.created_at DESC, a.activity_id DESC",
                    Activity.class, clubId);
        }
        return list(conn, SELECT + "WHERE a.club_id = ? AND a.status = ? ORDER BY a.created_at DESC, a.activity_id DESC",
                Activity.class, clubId, status.name());
    }

    /** 原子占座：状态、报名窗口、名额余量在同一条 UPDATE 中判断 */
    public int tryOccupySeat(Connection conn, long activityId) throws SQLException {
        return update(conn,
                "UPDATE activity SET registered_count = registered_count + 1 "
                        + "WHERE activity_id = ? AND status = 'PUBLISHED' "
                        + "AND NOW() BETWEEN reg_start_time AND reg_end_time AND registered_count < capacity",
                activityId);
    }

    public int releaseSeat(Connection conn, long activityId) throws SQLException {
        return update(conn,
                "UPDATE activity SET registered_count = registered_count - 1 "
                        + "WHERE activity_id = ? AND registered_count > 0",
                activityId);
    }

    public int publish(Connection conn, long activityId, long clubId) throws SQLException {
        return update(conn,
                "UPDATE activity SET status = 'PUBLISHED', published_at = NOW() "
                        + "WHERE activity_id = ? AND club_id = ? AND status = 'DRAFT'",
                activityId, clubId);
    }

    public int cancel(Connection conn, long activityId, long clubId, String reason) throws SQLException {
        return update(conn,
                "UPDATE activity SET status = 'CANCELLED', cancel_reason = ? "
                        + "WHERE activity_id = ? AND club_id = ? AND status = 'PUBLISHED' AND start_time > NOW()",
                reason, activityId, clubId);
    }

    public int archive(Connection conn, long activityId, long clubId) throws SQLException {
        return update(conn,
                "UPDATE activity SET status = 'ARCHIVED', archived_at = NOW() "
                        + "WHERE activity_id = ? AND club_id = ? AND status IN ('ENDED', 'CANCELLED')",
                activityId, clubId);
    }

    /** 定时任务：把已过结束时间的活动置为 ENDED（幂等） */
    public int endExpired(Connection conn) throws SQLException {
        return update(conn, "UPDATE activity SET status = 'ENDED' WHERE status = 'PUBLISHED' AND end_time <= NOW()");
    }

    /** 报名失败时给出准确原因：活动状态、报名窗口、名额、是否重复报名 */
    public String explainRegisterDenied(Connection conn, long activityId, long studentId) throws SQLException {
        Activity a = findById(conn, activityId);
        if (a == null) {
            return "活动不存在";
        }
        if (a.getStatus() == ActivityStatus.CANCELLED) {
            return "活动已取消，无法报名";
        }
        if (a.getStatus() == ActivityStatus.ARCHIVED) {
            return "活动已归档，无法报名";
        }
        if (a.getStatus() == ActivityStatus.ENDED) {
            return "活动已结束，无法报名";
        }
        if (a.getStatus() == ActivityStatus.DRAFT) {
            return "活动尚未发布，无法报名";
        }
        long active = count(conn,
                "SELECT COUNT(*) FROM activity_registration WHERE activity_id = ? AND student_id = ? AND status <> 'CANCELLED'",
                activityId, studentId);
        if (active > 0) {
            return "你已报名该活动，请勿重复提交";
        }
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        if (now.isBefore(a.getRegStartTime())) {
            return "报名尚未开始";
        }
        if (now.isAfter(a.getRegEndTime())) {
            return "报名已截止";
        }
        if (a.getRegisteredCount() != null && a.getCapacity() != null
                && a.getRegisteredCount() >= a.getCapacity()) {
            return "名额已满，报名自动关闭";
        }
        return "当前无法报名";
    }
}
