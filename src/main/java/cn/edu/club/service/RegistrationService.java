package cn.edu.club.service;

import cn.edu.club.dao.ActivityDao;
import cn.edu.club.dao.RegistrationDao;
import cn.edu.club.domain.Activity;
import cn.edu.club.domain.Registration;
import cn.edu.club.enums.ActivityStatus;
import cn.edu.club.enums.RegistrationStatus;
import cn.edu.club.exception.BizException;
import cn.edu.club.exception.SystemException;
import cn.edu.club.tx.TransactionManager;
import cn.edu.club.util.SqlErrors;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/** 报名管理：原子占座、重复报名拦截、取消释放名额、我的报名 */
public class RegistrationService extends BaseService {

    private final ActivityDao activityDao = new ActivityDao();
    private final RegistrationDao regDao = new RegistrationDao();

    /**
     * 报名（核心并发控制）：
     * 1) 条件 UPDATE 原子占座，状态/窗口/名额在同一条 SQL 中判断；
     * 2) 唯一键 (activity_id, student_id) 保证一人一活动仅一条记录，已取消记录在窗口内恢复为 SIGNED。
     */
    public void register(long activityId, long studentId) {
        Connection conn = null;
        try {
            conn = TransactionManager.begin();
            if (activityDao.tryOccupySeat(conn, activityId) == 0) {
                throw new BizException(activityDao.explainRegisterDenied(conn, activityId, studentId));
            }
            Registration old = regDao.find(conn, activityId, studentId);
            if (old == null) {
                regDao.insert(conn, activityId, studentId);
            } else if (old.getStatus() == RegistrationStatus.CANCELLED) {
                regDao.reactivate(conn, old.getRegId());
            } else {
                throw new BizException("你已报名该活动，请勿重复提交");
            }
            TransactionManager.commit(conn);
        } catch (SQLException e) {
            TransactionManager.rollback(conn);
            if (SqlErrors.isDuplicateKey(e)) {
                throw new BizException("你已报名该活动");
            }
            throw new SystemException("报名失败，请稍后重试", e);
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

    /** 取消报名：仅报名窗口内的 SIGNED 记录可取消，同时归还名额 */
    public void cancel(long activityId, long studentId) {
        Connection conn = null;
        try {
            conn = TransactionManager.begin();
            Activity act = activityDao.findById(conn, activityId);
            if (act == null) {
                throw new BizException("活动不存在");
            }
            if (act.getStatus() != ActivityStatus.PUBLISHED) {
                throw new BizException("活动状态已变化，无法取消报名");
            }
            if (LocalDateTime.now().isAfter(act.getRegEndTime())) {
                throw new BizException("报名已截止，无法取消报名");
            }
            Registration reg = regDao.lockByActivityAndStudent(conn, activityId, studentId);
            if (reg == null || reg.getStatus() != RegistrationStatus.SIGNED) {
                throw new BizException("当前报名状态不可取消");
            }
            int rows = regDao.cancel(conn, reg.getRegId());
            if (rows != 1) {
                throw new BizException("报名状态已变化，请刷新后重试");
            }
            activityDao.releaseSeat(conn, activityId);
            TransactionManager.commit(conn);
        } catch (SQLException e) {
            TransactionManager.rollback(conn);
            throw new SystemException("取消报名失败，请稍后重试", e);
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

    public List<Registration> listMine(long studentId) {
        return read("查询我的报名失败", conn -> regDao.listByStudent(conn, studentId));
    }

    public Registration findDetail(long activityId, long studentId) {
        return read("查询报名记录失败", conn -> regDao.findDetailByActivityAndStudent(conn, activityId, studentId));
    }

    public List<Registration> listByActivity(long activityId, RegistrationStatus status) {
        return read("查询报名名单失败", conn -> regDao.listByActivity(conn, activityId, status));
    }

    /** @return {已报名(SIGNED), 已签到(CHECKED_IN), 缺席(ABSENT), 已取消(CANCELLED)} */
    public int[] counts(long activityId) {
        return read("统计报名数据失败", conn -> new int[]{
                regDao.countByStatus(conn, activityId, RegistrationStatus.SIGNED),
                regDao.countByStatus(conn, activityId, RegistrationStatus.CHECKED_IN),
                regDao.countByStatus(conn, activityId, RegistrationStatus.ABSENT),
                regDao.countByStatus(conn, activityId, RegistrationStatus.CANCELLED)
        });
    }
}
