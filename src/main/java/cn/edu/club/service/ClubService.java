package cn.edu.club.service;

import cn.edu.club.dao.ApplyDao;
import cn.edu.club.dao.AuditLogDao;
import cn.edu.club.dao.ClubDao;
import cn.edu.club.domain.Club;
import cn.edu.club.domain.ClubPublishApply;
import cn.edu.club.enums.AccountStatus;
import cn.edu.club.enums.PublishStatus;
import cn.edu.club.exception.BizException;

import java.util.Arrays;
import java.util.List;

/** 社团资料维护与发布权限申请（负责人端） */
public class ClubService extends BaseService {

    public static final List<String> CATEGORIES = Arrays.asList("学术科技", "文化艺术", "体育竞技", "志愿公益", "创新创业");

    private final ClubDao clubDao = new ClubDao();
    private final ApplyDao applyDao = new ApplyDao();
    private final AuditLogDao auditDao = new AuditLogDao();

    public Club getByLeader(long leaderId) {
        return read("查询社团信息失败", conn -> clubDao.findByLeaderId(conn, leaderId));
    }

    public ClubPublishApply getLatestApply(long clubId) {
        return read("查询申请记录失败", conn -> applyDao.findLatestByClub(conn, clubId));
    }

    public List<ClubPublishApply> listApplies(long clubId) {
        return read("查询申请记录失败", conn -> applyDao.listByClub(conn, clubId));
    }

    public void updateInfo(long leaderId, String clubName, String category, String description, String ip) {
        if (clubName == null || clubName.length() < 2 || clubName.length() > 60) {
            throw new BizException("社团名称长度须为 2-60 个字符");
        }
        if (!CATEGORIES.contains(category)) {
            throw new BizException("请选择正确的社团类别");
        }
        if (description != null && description.length() > 500) {
            throw new BizException("社团简介不能超过 500 字");
        }
        write("保存社团资料失败", conn -> {
            Club club = clubDao.findByLeaderId(conn, leaderId);
            if (club == null) {
                throw new BizException("当前账号未绑定社团，请联系管理员");
            }
            Club sameName = clubDao.findByName(conn, clubName);
            if (sameName != null && !sameName.getClubId().equals(club.getClubId())) {
                throw new BizException("社团名称已存在");
            }
            clubDao.updateInfo(conn, club.getClubId(), clubName, category, description == null ? "" : description);
            auditDao.insert(conn, leaderId, "LEADER", "UPDATE_CLUB", "CLUB", club.getClubId(),
                    "维护社团资料：" + clubName, ip);
            return null;
        });
    }

    /** 提交发布权限申请：仅未申请/已驳回/已撤销的社团可以申请，待审核期间不可重复提交 */
    public long submitApply(long leaderId, String reason, String ip) {
        if (reason == null || reason.length() < 10 || reason.length() > 500) {
            throw new BizException("申请说明须为 10-500 字");
        }
        return write("提交申请失败", conn -> {
            Club club = clubDao.findByLeaderId(conn, leaderId);
            if (club == null) {
                throw new BizException("当前账号未绑定社团，请联系管理员");
            }
            if (club.getAccountStatus() != AccountStatus.ACTIVE) {
                throw new BizException("社团账号已停用，不能提交申请");
            }
            if (club.getPublishStatus() == PublishStatus.PENDING) {
                throw new BizException("已有申请正在审核中，请勿重复提交");
            }
            if (club.getPublishStatus() == PublishStatus.APPROVED) {
                throw new BizException("已开通发布权限，无需重复申请");
            }
            long applyId = applyDao.insert(conn, club.getClubId(), reason);
            clubDao.updatePublishStatus(conn, club.getClubId(), PublishStatus.PENDING);
            auditDao.insert(conn, leaderId, "LEADER", "APPLY_PERMISSION", "APPLY", applyId,
                    "提交发布权限申请：" + club.getClubName(), ip);
            return applyId;
        });
    }
}
