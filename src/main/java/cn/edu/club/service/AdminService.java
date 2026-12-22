package cn.edu.club.service;

import cn.edu.club.dao.ApplyDao;
import cn.edu.club.dao.AuditLogDao;
import cn.edu.club.dao.ClubDao;
import cn.edu.club.dao.UserDao;
import cn.edu.club.domain.AuditLog;
import cn.edu.club.domain.Club;
import cn.edu.club.domain.ClubPublishApply;
import cn.edu.club.enums.AccountStatus;
import cn.edu.club.enums.ApplyStatus;
import cn.edu.club.enums.PublishStatus;
import cn.edu.club.enums.Role;
import cn.edu.club.exception.BizException;
import cn.edu.club.util.PasswordUtil;

import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Pattern;

/** 管理员：社团账号管理、发布权限审核/撤销、审计日志查询 */
public class AdminService extends BaseService {

    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_]{4,20}$");
    private static final Pattern PASSWORD = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{8,32}$");

    private final UserDao userDao = new UserDao();
    private final ClubDao clubDao = new ClubDao();
    private final ApplyDao applyDao = new ApplyDao();
    private final AuditLogDao auditDao = new AuditLogDao();

    public List<Club> listClubs() {
        return read("查询社团列表失败", conn -> clubDao.listAllWithLeader(conn));
    }

    /** 新建社团及其负责人账号（同一事务） */
    public long createClub(long adminId, String clubName, String category, String description,
                           String leaderUsername, String leaderRealName, String password, String confirmPassword,
                           String ip) {
        if (clubName == null || clubName.length() < 2 || clubName.length() > 60) {
            throw new BizException("社团名称长度须为 2-60 个字符");
        }
        if (!ClubService.CATEGORIES.contains(category)) {
            throw new BizException("请选择正确的社团类别");
        }
        if (description != null && description.length() > 500) {
            throw new BizException("社团简介不能超过 500 字");
        }
        if (!USERNAME.matcher(leaderUsername == null ? "" : leaderUsername).matches()) {
            throw new BizException("负责人账号须为 4-20 位字母、数字或下划线");
        }
        if (leaderRealName == null || leaderRealName.length() < 2 || leaderRealName.length() > 20) {
            throw new BizException("负责人姓名长度须为 2-20 个字符");
        }
        checkPassword(password, confirmPassword);

        return write("新建社团失败", conn -> {
            if (clubDao.findByName(conn, clubName) != null) {
                throw new BizException("社团名称已存在");
            }
            if (userDao.existsUsername(conn, leaderUsername)) {
                throw new BizException("负责人账号已被占用");
            }
            long leaderId = userDao.insert(conn, leaderUsername, PasswordUtil.hash(password), leaderRealName, Role.LEADER);
            long clubId = clubDao.insert(conn, leaderId, clubName, category, description == null ? "" : description);
            auditDao.insert(conn, adminId, Role.ADMIN.name(), "CREATE_CLUB", "CLUB", clubId,
                    "新建社团：" + clubName + "，负责人账号：" + leaderUsername, ip);
            return clubId;
        });
    }

    /**
     * 启用/停用社团账号：同步 sys_user.status 与 club.account_status。
     *
     * @return 该社团负责人 userId（供 Web 层强制其下线）
     */
    public long toggleClub(long adminId, long clubId, boolean enable, String ip) {
        return write("更新社团账号状态失败", conn -> {
            Club club = clubDao.findById(conn, clubId);
            if (club == null) {
                throw new BizException("社团不存在");
            }
            if (enable && club.getAccountStatus() == AccountStatus.ACTIVE) {
                throw new BizException("社团账号当前已是启用状态");
            }
            if (!enable && club.getAccountStatus() == AccountStatus.DISABLED) {
                throw new BizException("社团账号当前已是停用状态");
            }
            clubDao.updateAccountStatus(conn, clubId, enable ? AccountStatus.ACTIVE : AccountStatus.DISABLED);
            userDao.updateStatus(conn, club.getLeaderId(), enable ? 1 : 0);
            auditDao.insert(conn, adminId, Role.ADMIN.name(), enable ? "ENABLE_CLUB" : "DISABLE_CLUB", "CLUB", clubId,
                    (enable ? "启用" : "停用") + "社团账号：" + club.getClubName(), ip);
            return club.getLeaderId();
        });
    }

    /** 重置负责人登录密码（不记录明文） */
    public long resetLeaderPassword(long adminId, long clubId, String newPassword, String confirmPassword, String ip) {
        checkPassword(newPassword, confirmPassword);
        return write("重置密码失败", conn -> {
            Club club = clubDao.findById(conn, clubId);
            if (club == null) {
                throw new BizException("社团不存在");
            }
            userDao.updatePassword(conn, club.getLeaderId(), PasswordUtil.hash(newPassword));
            auditDao.insert(conn, adminId, Role.ADMIN.name(), "RESET_PASSWORD", "USER", club.getLeaderId(),
                    "重置负责人账号密码：社团 " + club.getClubName(), ip);
            return club.getLeaderId();
        });
    }

    public List<ClubPublishApply> listApplies(ApplyStatus status) {
        return read("查询权限申请失败", conn -> applyDao.listAll(conn, status));
    }

    public ClubPublishApply getApply(long applyId) {
        return read("查询权限申请失败", conn -> applyDao.findById(conn, applyId));
    }

    /** 审核发布权限申请：驳回必须填写审核意见；通过/驳回同步 club.publish_status */
    public void reviewApply(long adminId, long applyId, boolean approve, String comment, String ip) {
        String c = comment == null ? "" : comment.trim();
        if (!approve && c.isEmpty()) {
            throw new BizException("驳回申请时必须填写审核意见");
        }
        if (c.length() > 500) {
            throw new BizException("审核意见不能超过 500 字");
        }
        write("审核发布权限失败", conn -> {
            ClubPublishApply apply = applyDao.findById(conn, applyId);
            if (apply == null) {
                throw new BizException("申请记录不存在");
            }
            if (apply.getStatus() != ApplyStatus.PENDING) {
                throw new BizException("该申请已处理，请勿重复提交");
            }
            ApplyStatus target = approve ? ApplyStatus.APPROVED : ApplyStatus.REJECTED;
            String finalComment = c.isEmpty() ? "同意开通发布权限。" : c;
            int rows = applyDao.review(conn, applyId, target, adminId, finalComment);
            if (rows != 1) {
                throw new BizException("申请状态已变化，请刷新后重试");
            }
            clubDao.updatePublishStatus(conn, apply.getClubId(),
                    approve ? PublishStatus.APPROVED : PublishStatus.REJECTED);
            auditDao.insert(conn, adminId, Role.ADMIN.name(), approve ? "APPROVE_PERMISSION" : "REJECT_PERMISSION",
                    "APPLY", applyId, (approve ? "通过" : "驳回") + "社团发布权限申请：" + apply.getClubName()
                            + "；意见：" + finalComment, ip);
            return null;
        });
    }

    /** 撤销已开通的发布权限 */
    public void revokePublish(long adminId, long clubId, String reason, String ip) {
        String r = reason == null ? "" : reason.trim();
        if (r.length() < 2 || r.length() > 300) {
            throw new BizException("撤销理由须为 2-300 字");
        }
        write("撤销发布权限失败", conn -> {
            Club club = clubDao.findById(conn, clubId);
            if (club == null) {
                throw new BizException("社团不存在");
            }
            if (club.getPublishStatus() != PublishStatus.APPROVED) {
                throw new BizException("该社团当前未开通发布权限");
            }
            clubDao.updatePublishStatus(conn, clubId, PublishStatus.REVOKED);
            auditDao.insert(conn, adminId, Role.ADMIN.name(), "REVOKE_PERMISSION", "CLUB", clubId,
                    "撤销发布权限：" + club.getClubName() + "；理由：" + r, ip);
            return null;
        });
    }

    public List<AuditLog> listAudit(String action, String operator, LocalDateTime from, LocalDateTime to,
                                    int offset, int size) {
        return read("查询审计日志失败", conn -> auditDao.list(conn, action, operator, from, to, offset, size));
    }

    public long countAudit(String action, String operator, LocalDateTime from, LocalDateTime to) {
        return read("统计审计日志失败", conn -> auditDao.count(conn, action, operator, from, to));
    }

    public List<String> auditActions() {
        return read("查询审计动作失败", conn -> auditDao.distinctActions(conn));
    }

    /** 记录一条审计日志（导出等只读操作使用） */
    public void record(long operatorId, String role, String action, String targetType, Long targetId,
                       String detail, String ip) {
        write("记录审计日志失败", conn -> auditDao.insert(conn, operatorId, role, action, targetType, targetId, detail, ip));
    }

    private void checkPassword(String password, String confirmPassword) {
        if (password == null || !PASSWORD.matcher(password).matches()) {
            throw new BizException("密码长度 8-32 位，且必须同时包含字母和数字");
        }
        if (!password.equals(confirmPassword)) {
            throw new BizException("两次输入的密码不一致");
        }
    }
}
