package cn.edu.club.service;

import cn.edu.club.dao.ActivityDao;
import cn.edu.club.dao.AuditLogDao;
import cn.edu.club.dao.CheckinSessionDao;
import cn.edu.club.dao.ClubDao;
import cn.edu.club.dao.RegistrationDao;
import cn.edu.club.domain.Activity;
import cn.edu.club.domain.Club;
import cn.edu.club.enums.AccountStatus;
import cn.edu.club.enums.ActivityStatus;
import cn.edu.club.enums.PublishStatus;
import cn.edu.club.enums.RegState;
import cn.edu.club.exception.BizException;
import cn.edu.club.util.DateTimes;

import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** 活动管理：草稿保存、发布、取消、归档、到期自动结束，以及报名子状态计算 */
public class ActivityService extends BaseService {

    private final ActivityDao activityDao = new ActivityDao();
    private final ClubDao clubDao = new ClubDao();
    private final RegistrationDao registrationDao = new RegistrationDao();
    private final CheckinSessionDao sessionDao = new CheckinSessionDao();
    private final AuditLogDao auditDao = new AuditLogDao();

    /** 报名子状态（派生值）：综合活动状态、当前时间、报名窗口与名额 */
    public static RegState evalState(Activity a, LocalDateTime now) {
        if (a.getStatus() == ActivityStatus.CANCELLED) {
            return RegState.CANCELLED;
        }
        if (a.getStatus() == ActivityStatus.ENDED || a.getStatus() == ActivityStatus.ARCHIVED) {
            return RegState.ENDED;
        }
        if (a.getStatus() == ActivityStatus.DRAFT) {
            return RegState.UPCOMING;
        }
        if (now.isBefore(a.getRegStartTime())) {
            return RegState.UPCOMING;
        }
        if (now.isAfter(a.getRegEndTime())) {
            return RegState.CLOSED;
        }
        if (a.getRegisteredCount() != null && a.getCapacity() != null
                && a.getRegisteredCount() >= a.getCapacity()) {
            return RegState.FULL;
        }
        return RegState.OPEN;
    }

    public static void decorate(Activity a, LocalDateTime now) {
        a.setRegState(evalState(a, now));
    }

    public List<Activity> listPublished(String keyword, String category, String state) {
        List<Activity> all = read("查询活动列表失败", conn -> activityDao.listPublished(conn, keyword, category));
        LocalDateTime now = LocalDateTime.now();
        List<Activity> result = new ArrayList<Activity>();
        for (Activity a : all) {
            RegState s = evalState(a, now);
            a.setRegState(s);
            if (state != null && !state.isEmpty() && !"ALL".equals(state) && s.name() != null
                    && !s.name().equals(state)) {
                continue;
            }
            result.add(a);
        }
        return result;
    }

    public Activity detailPublished(long activityId) {
        Activity a = read("查询活动详情失败", conn -> activityDao.findById(conn, activityId));
        if (a == null || a.getStatus() != ActivityStatus.PUBLISHED) {
            return null;
        }
        decorate(a, LocalDateTime.now());
        return a;
    }

    public Activity getActivity(long activityId) {
        Activity a = read("查询活动失败", conn -> activityDao.findById(conn, activityId));
        if (a != null) {
            decorate(a, LocalDateTime.now());
        }
        return a;
    }

    public Activity getOwned(long clubId, long activityId) {
        Activity a = read("查询活动失败", conn -> activityDao.findOwned(conn, activityId, clubId));
        if (a == null) {
            throw new BizException("活动不存在或无权操作");
        }
        decorate(a, LocalDateTime.now());
        return a;
    }

    public List<Activity> listByClub(long clubId, ActivityStatus status) {
        List<Activity> list = read("查询活动列表失败", conn -> activityDao.listByClub(conn, clubId, status));
        LocalDateTime now = LocalDateTime.now();
        for (Activity a : list) {
            decorate(a, now);
        }
        return list;
    }

    /** 保存草稿：activityId 为空表示新建，否则仅允许修改本人社团的 DRAFT 活动 */
    public long saveDraft(long clubId, Long activityId, String title, String description, String location,
                          String startText, String endText, String regStartText, String regEndText,
                          int capacity, String checkinMode, long operatorId, String ip) {
        Activity a = new Activity();
        a.setTitle(title);
        a.setDescription(description);
        a.setLocation(location);
        a.setStartTime(DateTimes.parse(startText));
        a.setEndTime(DateTimes.parse(endText));
        a.setRegStartTime(DateTimes.parse(regStartText));
        a.setRegEndTime(DateTimes.parse(regEndText));
        a.setCapacity(capacity);
        a.setCheckinMode(checkinMode);
        validate(a);

        return write("保存活动失败", conn -> {
            if (activityId == null) {
                a.setClubId(clubId);
                a.setCreatedBy(operatorId);
                long id = activityDao.insert(conn, a);
                auditDao.insert(conn, operatorId, "LEADER", "CREATE_ACTIVITY", "ACTIVITY", id,
                        "新建活动草稿：" + a.getTitle(), ip);
                return id;
            }
            Activity old = activityDao.findOwned(conn, activityId, clubId);
            if (old == null) {
                throw new BizException("活动不存在或无权操作");
            }
            if (old.getStatus() != ActivityStatus.DRAFT) {
                throw new BizException("仅草稿状态的活动可以编辑");
            }
            a.setActivityId(activityId);
            a.setClubId(clubId);
            int rows = activityDao.updateDraft(conn, a);
            if (rows != 1) {
                throw new BizException("活动状态已变化，请刷新后重试");
            }
            auditDao.insert(conn, operatorId, "LEADER", "UPDATE_ACTIVITY", "ACTIVITY", activityId,
                    "修改活动草稿：" + a.getTitle(), ip);
            return activityId;
        });
    }

    private void validate(Activity a) {
        if (a.getTitle() == null || a.getTitle().length() < 2 || a.getTitle().length() > 100) {
            throw new BizException("活动名称长度须为 2-100 个字符");
        }
        if (a.getDescription() == null || a.getDescription().isEmpty()) {
            throw new BizException("活动说明不能为空");
        }
        if (a.getDescription().length() > 2000) {
            throw new BizException("活动说明不能超过 2000 字");
        }
        if (a.getLocation() == null || a.getLocation().length() < 2 || a.getLocation().length() > 100) {
            throw new BizException("活动地点长度须为 2-100 个字符");
        }
        if (a.getCapacity() == null || a.getCapacity() < 1 || a.getCapacity() > 500) {
            throw new BizException("名额上限须在 1-500 之间");
        }
        if (!"CODE".equals(a.getCheckinMode()) && !"FORM".equals(a.getCheckinMode())) {
            throw new BizException("请选择正确的签到方式");
        }
        if (!a.getEndTime().isAfter(a.getStartTime())) {
            throw new BizException("活动结束时间必须晚于开始时间");
        }
        if (!a.getRegStartTime().isBefore(a.getRegEndTime())) {
            throw new BizException("报名截止时间必须晚于报名开始时间");
        }
        if (a.getRegEndTime().isAfter(a.getStartTime())) {
            throw new BizException("报名截止时间不得晚于活动开始时间");
        }
    }

    /** 发布活动：社团账号启用且发布权限为 APPROVED；仅草稿可发布 */
    public void publish(long clubId, long activityId, long operatorId, String ip) {
        write("发布活动失败", conn -> {
            Club club = clubDao.findById(conn, clubId);
            if (club == null) {
                throw new BizException("社团不存在");
            }
            if (club.getAccountStatus() != AccountStatus.ACTIVE) {
                throw new BizException("社团账号已停用，不能发布活动");
            }
            if (club.getPublishStatus() != PublishStatus.APPROVED) {
                throw new BizException("社团尚未获得发布权限，请先在“社团资料”中提交申请并等待管理员审核");
            }
            Activity act = activityDao.findOwned(conn, activityId, clubId);
            if (act == null) {
                throw new BizException("活动不存在或无权操作");
            }
            if (act.getStatus() != ActivityStatus.DRAFT) {
                throw new BizException("仅草稿状态的活动可以发布");
            }
            LocalDateTime now = LocalDateTime.now();
            if (!now.isBefore(act.getRegEndTime())) {
                throw new BizException("报名截止时间已过，请先修改活动时间后再发布");
            }
            if (!now.isBefore(act.getEndTime())) {
                throw new BizException("活动结束时间已过，请先修改活动时间后再发布");
            }
            int rows = activityDao.publish(conn, activityId, clubId);
            if (rows != 1) {
                throw new BizException("活动状态已变化，请刷新后重试");
            }
            auditDao.insert(conn, operatorId, "LEADER", "PUBLISH_ACTIVITY", "ACTIVITY", activityId,
                    "发布活动：" + act.getTitle(), ip);
            return null;
        });
    }

    /** 取消活动：仅已发布且未开始的活动，必须填写理由；同时关闭签到会话 */
    public void cancel(long clubId, long activityId, String reason, long operatorId, String ip) {
        if (reason == null || reason.length() < 2 || reason.length() > 300) {
            throw new BizException("取消理由须为 2-300 字");
        }
        write("取消活动失败", conn -> {
            Activity act = activityDao.findOwned(conn, activityId, clubId);
            if (act == null) {
                throw new BizException("活动不存在或无权操作");
            }
            if (act.getStatus() != ActivityStatus.PUBLISHED) {
                throw new BizException("仅已发布的活动可以取消");
            }
            int rows = activityDao.cancel(conn, activityId, clubId, reason);
            if (rows != 1) {
                throw new BizException("活动已开始或状态已变化，无法取消");
            }
            sessionDao.close(conn, activityId);
            auditDao.insert(conn, operatorId, "LEADER", "CANCEL_ACTIVITY", "ACTIVITY", activityId,
                    "取消活动：" + act.getTitle() + "，理由：" + reason, ip);
            return null;
        });
    }

    /** 归档活动：仅已结束或已取消的活动，归档后只读 */
    public void archive(long clubId, long activityId, long operatorId, String ip) {
        write("归档活动失败", conn -> {
            Activity act = activityDao.findOwned(conn, activityId, clubId);
            if (act == null) {
                throw new BizException("活动不存在或无权操作");
            }
            if (act.getStatus() != ActivityStatus.ENDED && act.getStatus() != ActivityStatus.CANCELLED) {
                throw new BizException("仅已结束或已取消的活动可以归档");
            }
            int rows = activityDao.archive(conn, activityId, clubId);
            if (rows != 1) {
                throw new BizException("活动状态已变化，请刷新后重试");
            }
            sessionDao.close(conn, activityId);
            auditDao.insert(conn, operatorId, "LEADER", "ARCHIVE_ACTIVITY", "ACTIVITY", activityId,
                    "归档活动：" + act.getTitle(), ip);
            return null;
        });
    }

    /**
     * 定时任务（每分钟执行一次，全部幂等）：
     * 1) 到期活动 ENDED；2) 关闭已结束/已取消活动的签到会话；3) 已结束活动仍为 SIGNED 的记录标记 ABSENT。
     *
     * @return 依次为结束活动数、关闭会话数、标记缺席数
     */
    public int[] finalizeExpired() {
        return write("定时结算失败", conn -> {
            int ended = activityDao.endExpired(conn);
            int closed = sessionDao.closeFinishedSessions(conn);
            int absent = registrationDao.markAbsentForEnded(conn);
            if (ended > 0 || closed > 0 || absent > 0) {
                auditDao.insert(conn, null, "SYSTEM", "AUTO_FINISH", "SYSTEM", null,
                        "定时结算：结束活动 " + ended + " 个，关闭签到会话 " + closed + " 个，标记缺席 " + absent + " 人",
                        "127.0.0.1");
            }
            return new int[]{ended, closed, absent};
        });
    }

    public int endExpiredOnly() {
        return write("定时结束活动失败", conn -> activityDao.endExpired(conn));
    }

    /** 供其它 Service 在事务内复用的连接级校验（保留扩展点） */
    public Activity findInConnection(Connection conn, long activityId) throws java.sql.SQLException {
        return activityDao.findById(conn, activityId);
    }
}
