package cn.edu.club.web.servlet;

import cn.edu.club.domain.Activity;
import cn.edu.club.domain.CheckinSession;
import cn.edu.club.domain.Registration;
import cn.edu.club.domain.User;
import cn.edu.club.enums.ActivityStatus;
import cn.edu.club.enums.RegistrationStatus;
import cn.edu.club.exception.BizException;
import cn.edu.club.service.ActivityService;
import cn.edu.club.service.CheckinService;
import cn.edu.club.service.RegistrationService;
import cn.edu.club.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** 学生签到：/student/checkin，支持签到码与表单两种方式 */
public class StudentCheckinServlet extends BaseServlet {

    private final ActivityService activityService = new ActivityService();
    private final RegistrationService registrationService = new RegistrationService();
    private final CheckinService checkinService = new CheckinService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        try {
            long activityId = WebUtil.reqLong(req, "activityId", "活动");
            loadPage(req, activityId, user.getUserId());
            forward(req, resp, "student/checkin.jsp");
        } catch (BizException e) {
            flash(req, "error", e.getMessage());
            redirect(req, resp, "/student/registrations");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        long activityId = 0L;
        try {
            activityId = WebUtil.reqLong(req, "activityId", "活动");
            Activity act = activityService.getActivity(activityId);
            if (act == null) {
                throw new BizException("活动不存在");
            }
            if ("FORM".equals(act.getCheckinMode())) {
                checkinService.checkinByForm(activityId, user.getUserId());
            } else {
                checkinService.checkinByCode(activityId, user.getUserId(), WebUtil.str(req, "code"));
            }
            flash(req, "success", "签到成功");
            redirect(req, resp, "/student/checkin?activityId=" + activityId);
        } catch (BizException e) {
            if (activityId <= 0L) {
                flash(req, "error", e.getMessage());
                redirect(req, resp, "/student/registrations");
                return;
            }
            try {
                loadPage(req, activityId, user.getUserId());
                req.setAttribute("error", e.getMessage());
                forward(req, resp, "student/checkin.jsp");
            } catch (BizException ex) {
                flash(req, "error", ex.getMessage());
                redirect(req, resp, "/student/registrations");
            }
        }
    }

    /** 加载签到页所需数据；签到时段、会话状态均由服务端判定，页面倒计时仅作提示 */
    private void loadPage(HttpServletRequest req, long activityId, long studentId) {
        Activity act = activityService.getActivity(activityId);
        if (act == null) {
            throw new BizException("活动不存在");
        }
        Registration reg = registrationService.findDetail(activityId, studentId);
        CheckinSession cs = checkinService.getSession(activityId);
        LocalDateTime now = LocalDateTime.now();
        boolean inWindow = act.getStatus() == ActivityStatus.PUBLISHED
                && !now.isBefore(act.getStartTime().minusMinutes(30)) && !now.isAfter(act.getEndTime());
        boolean sessionOpen = cs != null && cs.isOpen();
        boolean activeReg = reg != null && (reg.getStatus() == RegistrationStatus.SIGNED
                || reg.getStatus() == RegistrationStatus.CHECKED_IN);
        boolean canCheckin = inWindow && sessionOpen && activeReg;
        Long expireMillis = (sessionOpen && cs.getCodeExpireAt() != null)
                ? Long.valueOf(cs.getCodeExpireAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
                : null;
        req.setAttribute("act", act);
        req.setAttribute("reg", reg);
        req.setAttribute("cs", cs);
        req.setAttribute("canCheckin", canCheckin);
        req.setAttribute("inWindow", inWindow);
        req.setAttribute("sessionOpen", sessionOpen);
        req.setAttribute("expireMillis", expireMillis);
        req.setAttribute("nowMillis", System.currentTimeMillis());
    }
}
