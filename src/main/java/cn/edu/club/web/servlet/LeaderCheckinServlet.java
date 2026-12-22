package cn.edu.club.web.servlet;

import cn.edu.club.domain.Activity;
import cn.edu.club.domain.CheckinSession;
import cn.edu.club.domain.Club;
import cn.edu.club.domain.Registration;
import cn.edu.club.domain.User;
import cn.edu.club.exception.BizException;
import cn.edu.club.service.ActivityService;
import cn.edu.club.service.CheckinService;
import cn.edu.club.service.ClubService;
import cn.edu.club.service.RegistrationService;
import cn.edu.club.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.ZoneId;
import java.util.List;

/** 负责人签到管理台：/leader/checkin（开启/关闭签到、刷新签到码、补签、统计） */
public class LeaderCheckinServlet extends BaseServlet {

    private final ClubService clubService = new ClubService();
    private final ActivityService activityService = new ActivityService();
    private final CheckinService checkinService = new CheckinService();
    private final RegistrationService registrationService = new RegistrationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        try {
            Club club = clubService.getByLeader(user.getUserId());
            if (club == null) {
                throw new BizException("当前账号未绑定社团，请联系管理员");
            }
            long activityId = WebUtil.reqLong(req, "activityId", "活动");
            Activity act = activityService.getOwned(club.getClubId(), activityId);
            CheckinSession cs = checkinService.getSession(activityId);
            int[] counts = registrationService.counts(activityId);
            List<Registration> roster = registrationService.listByActivity(activityId, null);
            String codeKey = "chkCode#" + activityId;
            String code = null;
            if (cs != null && cs.isOpen() && "CODE".equals(act.getCheckinMode())) {
                code = (String) req.getSession().getAttribute(codeKey);
            } else {
                req.getSession().removeAttribute(codeKey);
            }
            Long expireMillis = (cs != null && cs.isOpen() && cs.getCodeExpireAt() != null)
                    ? Long.valueOf(cs.getCodeExpireAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
                    : null;
            req.setAttribute("act", act);
            req.setAttribute("cs", cs);
            req.setAttribute("counts", counts);
            req.setAttribute("roster", roster);
            req.setAttribute("code", code);
            req.setAttribute("expireMillis", expireMillis);
            req.setAttribute("nowMillis", System.currentTimeMillis());
            forward(req, resp, "leader/checkin.jsp");
        } catch (BizException e) {
            flash(req, "error", e.getMessage());
            redirect(req, resp, "/leader/activities");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        String action = WebUtil.str(req, "action");
        long activityId = 0L;
        try {
            Club club = clubService.getByLeader(user.getUserId());
            if (club == null) {
                throw new BizException("当前账号未绑定社团，请联系管理员");
            }
            activityId = WebUtil.reqLong(req, "activityId", "活动");
            String ip = WebUtil.clientIp(req);
            if ("open".equals(action)) {
                String code = checkinService.openSession(club.getClubId(), activityId, user.getUserId(), ip);
                if (code != null) {
                    req.getSession().setAttribute("chkCode#" + activityId, code);
                    flash(req, "success", "签到已开启，签到码有效期 " + CheckinService.CODE_TTL_SECONDS + " 秒，请向学生展示");
                } else {
                    flash(req, "success", "表单签到已开启，学生可在活动签到页确认签到");
                }
            } else if ("refresh".equals(action)) {
                String code = checkinService.refreshCode(club.getClubId(), activityId, user.getUserId(), ip);
                req.getSession().setAttribute("chkCode#" + activityId, code);
                flash(req, "success", "签到码已刷新，旧签到码立即失效");
            } else if ("close".equals(action)) {
                checkinService.closeSession(club.getClubId(), activityId, user.getUserId(), ip);
                req.getSession().removeAttribute("chkCode#" + activityId);
                flash(req, "success", "签到已关闭，未签到学生保持“已报名”状态");
            } else if ("manual".equals(action)) {
                long regId = WebUtil.reqLong(req, "regId", "报名记录");
                checkinService.manualCheckin(club.getClubId(), regId, user.getUserId(), ip);
                flash(req, "success", "补签成功，签到方式记为“负责人补签”");
            } else {
                flash(req, "error", "不支持的操作");
            }
            redirect(req, resp, "/leader/checkin?activityId=" + activityId);
        } catch (BizException e) {
            flash(req, "error", e.getMessage());
            if (activityId > 0L) {
                redirect(req, resp, "/leader/checkin?activityId=" + activityId);
            } else {
                redirect(req, resp, "/leader/activities");
            }
        }
    }
}
