package cn.edu.club.service;

import cn.edu.club.dao.ActivityDao;
import cn.edu.club.dao.AuditLogDao;
import cn.edu.club.dao.CheckinSessionDao;
import cn.edu.club.dao.RegistrationDao;
import cn.edu.club.domain.Activity;
import cn.edu.club.domain.CheckinSession;
import cn.edu.club.domain.Registration;
import cn.edu.club.enums.ActivityStatus;
import cn.edu.club.enums.RegistrationStatus;
import cn.edu.club.exception.BizException;
import cn.edu.club.exception.SystemException;
import cn.edu.club.tx.TransactionManager;
import cn.edu.club.util.CheckinCodeUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * 签到考勤：签到会话开启/关闭、签到码签发与刷新（摘要落库、明文仅在负责人会话中短暂显示）、
 * 签到码签到、表单签到、负责人补签。
 */
public class CheckinService extends BaseService {

    /** 签到码有效期（秒） */
    public static final int CODE_TTL_SECONDS = 120;

    private final ActivityDao activityDao = new ActivityDao();
    private final RegistrationDao regDao = new RegistrationDao();
    private final CheckinSessionDao sessionDao = new CheckinSessionDao();
    private final AuditLogDao auditDao = new AuditLogDao();

    public CheckinSession getSession(long activityId) {
        return read("查询签到会话失败", conn -> sessionDao.findByActivity(conn, activityId));
    }

    /** 开启签到会话：CODE 模式生成新签到码并返回明文，FORM 模式返回 null */
    public String openSession(long clubId, long activityId, long operatorId, String ip) {
        return write("开启签到失败", conn -> {
            Activity act = activityDao.findOwned(conn, activityId, clubId);
            if (act == null) {
                throw new BizException("活动不存在或无权操作");
            }
            if (act.getStatus() != ActivityStatus.PUBLISHED) {
                throw new BizException("仅已发布的活动可以开启签到");
            }
            LocalDateTime now = LocalDateTime.now();
            if (now.isBefore(act.getStartTime().minusMinutes(30))) {
                throw new BizException("活动开始前 30 分钟才可开启签到");
            }
            if (now.isAfter(act.getEndTime())) {
                throw new BizException("活动已结束，无法开启签到");
            }
            if ("CODE".equals(act.getCheckinMode())) {
                String code = CheckinCodeUtil.generateCode();
                LocalDateTime expireAt = now.plusSeconds(CODE_TTL_SECONDS);
                sessionDao.openCode(conn, activityId, CheckinCodeUtil.hashCode(code, activityId), expireAt, operatorId);
                auditDao.insert(conn, operatorId, "LEADER", "OPEN_CHECKIN", "ACTIVITY", activityId,
                        "开启签到（签到码模式）：" + act.getTitle(), ip);
                return code;
            }
            sessionDao.openForm(conn, activityId, operatorId);
            auditDao.insert(conn, operatorId, "LEADER", "OPEN_CHECKIN", "ACTIVITY", activityId,
                    "开启签到（表单模式）：" + act.getTitle(), ip);
            return null;
        });
    }

    /** 刷新签到码：仅 CODE 模式且会话处于开启状态，旧码立即失效 */
    public String refreshCode(long clubId, long activityId, long operatorId, String ip) {
        return write("刷新签到码失败", conn -> {
            Activity act = activityDao.findOwned(conn, activityId, clubId);
            if (act == null) {
                throw new BizException("活动不存在或无权操作");
            }
            if (act.getStatus() != ActivityStatus.PUBLISHED) {
                throw new BizException("活动已结束或已取消，无法刷新签到码");
            }
            if (!"CODE".equals(act.getCheckinMode())) {
                throw new BizException("表单签到无需签到码");
            }
            LocalDateTime now = LocalDateTime.now();
            if (now.isAfter(act.getEndTime())) {
                throw new BizException("活动已结束，无法刷新签到码");
            }
            CheckinSession cs = sessionDao.lockByActivity(conn, activityId);
            if (cs == null || !cs.isOpen()) {
                throw new BizException("签到会话尚未开启，请先开启签到");
            }
            String code = CheckinCodeUtil.generateCode();
            LocalDateTime expireAt = now.plusSeconds(CODE_TTL_SECONDS);
            int rows = sessionDao.refreshCode(conn, activityId, CheckinCodeUtil.hashCode(code, activityId), expireAt);
            if (rows != 1) {
                throw new BizException("签到会话状态已变化，请刷新后重试");
            }
            auditDao.insert(conn, operatorId, "LEADER", "REFRESH_CODE", "ACTIVITY", activityId,
                    "刷新签到码：" + act.getTitle(), ip);
            return code;
        });
    }

    public void closeSession(long clubId, long activityId, long operatorId, String ip) {
        write("关闭签到失败", conn -> {
            Activity act = activityDao.findOwned(conn, activityId, clubId);
            if (act == null) {
                throw new BizException("活动不存在或无权操作");
            }
            int rows = sessionDao.close(conn, activityId);
            if (rows != 1) {
                throw new BizException("签到会话未开启或已关闭");
            }
            auditDao.insert(conn, operatorId, "LEADER", "CLOSE_CHECKIN", "ACTIVITY", activityId,
                    "关闭签到：" + act.getTitle(), ip);
            return null;
        });
    }

    /** 签到码签到：锁报名记录与会话，校验活动状态、签到时段、签到码摘要与有效期，仅 SIGNED 可更新 */
    public void checkinByCode(long activityId, long studentId, String code) {
        if (code == null || !code.matches("\\d{6}")) {
            throw new BizException("请输入 6 位数字签到码");
        }
        Connection conn = null;
        try {
            conn = TransactionManager.begin();
            Registration reg = regDao.lockByActivityAndStudent(conn, activityId, studentId);
            if (reg == null || (reg.getStatus() != RegistrationStatus.SIGNED
                    && reg.getStatus() != RegistrationStatus.CHECKED_IN)) {
                throw new BizException("无有效报名记录，不能签到");
            }
            if (reg.getStatus() == RegistrationStatus.CHECKED_IN) {
                throw new BizException("你已签到，请勿重复提交");
            }
            Activity act = activityDao.findById(conn, activityId);
            CheckinSession cs = sessionDao.lockByActivity(conn, activityId);
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime openAt = act.getStartTime().minusMinutes(30);
            if (act.getStatus() != ActivityStatus.PUBLISHED || cs == null || !cs.isOpen()) {
                throw new BizException("签到未开始或已关闭");
            }
            if (now.isBefore(openAt) || now.isAfter(act.getEndTime())) {
                throw new BizException("当前不在签到时段内");
            }
            if (!"CODE".equals(act.getCheckinMode())) {
                throw new BizException("本活动使用表单签到，请切换签到方式");
            }
            String hash = CheckinCodeUtil.sha256(code + ":" + activityId);
            if (cs.getCodeExpireAt() == null || !cs.getCodeExpireAt().isAfter(now)
                    || !hash.equals(cs.getCodeHash())) {
                throw new BizException("签到码错误或已过期");
            }
            int rows = regDao.markCheckedIn(conn, reg.getRegId(), "CODE", null);
            if (rows != 1) {
                throw new BizException("签到状态已变化，请刷新后重试");
            }
            TransactionManager.commit(conn);
        } catch (SQLException e) {
            TransactionManager.rollback(conn);
            throw new SystemException("签到失败，请稍后重试", e);
        } catch (BizException e) {
            TransactionManager.rollback(conn);
            throw e;
        } catch (RuntimeException e) {
            TransactionManager.rollback(conn);
            throw e;
        } finally {
            TransactionManager.close(conn);
        }
    }

    /** 表单签到：活动为 FORM 模式且签到会话已开启，确认即完成签到 */
    public void checkinByForm(long activityId, long studentId) {
        Connection conn = null;
        try {
            conn = TransactionManager.begin();
            Registration reg = regDao.lockByActivityAndStudent(conn, activityId, studentId);
            if (reg == null || (reg.getStatus() != RegistrationStatus.SIGNED
                    && reg.getStatus() != RegistrationStatus.CHECKED_IN)) {
                throw new BizException("无有效报名记录，不能签到");
            }
            if (reg.getStatus() == RegistrationStatus.CHECKED_IN) {
                throw new BizException("你已签到，请勿重复提交");
            }
            Activity act = activityDao.findById(conn, activityId);
            CheckinSession cs = sessionDao.lockByActivity(conn, activityId);
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime openAt = act.getStartTime().minusMinutes(30);
            if (act.getStatus() != ActivityStatus.PUBLISHED || cs == null || !cs.isOpen()) {
                throw new BizException("签到未开始或已关闭");
            }
            if (now.isBefore(openAt) || now.isAfter(act.getEndTime())) {
                throw new BizException("当前不在签到时段内");
            }
            if (!"FORM".equals(act.getCheckinMode())) {
                throw new BizException("本活动使用签到码签到，请输入现场签到码");
            }
            int rows = regDao.markCheckedIn(conn, reg.getRegId(), "FORM", null);
            if (rows != 1) {
                throw new BizException("签到状态已变化，请刷新后重试");
            }
            TransactionManager.commit(conn);
        } catch (SQLException e) {
            TransactionManager.rollback(conn);
            throw new SystemException("签到失败，请稍后重试", e);
        } catch (BizException e) {
            TransactionManager.rollback(conn);
            throw e;
        } catch (RuntimeException e) {
            TransactionManager.rollback(conn);
            throw e;
        } finally {
            TransactionManager.close(conn);
        }
    }

    /** 负责人补签：活动未归档且已发布或已结束，仅 SIGNED 记录可补签为 CHECKED_IN(MANUAL) */
    public void manualCheckin(long clubId, long regId, long operatorId, String ip) {
        write("补签失败", conn -> {
            Registration reg = regDao.lockById(conn, regId);
            if (reg == null) {
                throw new BizException("报名记录不存在");
            }
            Activity act = activityDao.findOwned(conn, reg.getActivityId(), clubId);
            if (act == null) {
                throw new BizException("无权操作该活动的报名记录");
            }
            if (act.getStatus() == ActivityStatus.ARCHIVED) {
                throw new BizException("活动已归档，不能再修改签到结果");
            }
            if (act.getStatus() != ActivityStatus.PUBLISHED && act.getStatus() != ActivityStatus.ENDED) {
                throw new BizException("当前活动状态不可补签");
            }
            if (reg.getStatus() == RegistrationStatus.CHECKED_IN) {
                throw new BizException("该学生已签到，无需补签");
            }
            if (reg.getStatus() != RegistrationStatus.SIGNED) {
                throw new BizException("仅已报名未签到的学生可以补签");
            }
            int rows = regDao.markCheckedIn(conn, regId, "MANUAL", operatorId);
            if (rows != 1) {
                throw new BizException("签到状态已变化，请刷新后重试");
            }
            auditDao.insert(conn, operatorId, "LEADER", "MANUAL_CHECKIN", "REGISTRATION", regId,
                    "补签：活动#" + act.getActivityId() + " " + act.getTitle(), ip);
            return null;
        });
    }
}
