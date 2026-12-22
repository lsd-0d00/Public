package cn.edu.club.web.servlet;

import cn.edu.club.domain.Activity;
import cn.edu.club.domain.Club;
import cn.edu.club.domain.Registration;
import cn.edu.club.domain.User;
import cn.edu.club.enums.RegistrationStatus;
import cn.edu.club.exception.BizException;
import cn.edu.club.service.ActivityService;
import cn.edu.club.service.AdminService;
import cn.edu.club.service.ClubService;
import cn.edu.club.service.RegistrationService;
import cn.edu.club.util.CsvUtil;
import cn.edu.club.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** 负责人报名名单与签到表导出：/leader/roster */
public class LeaderRosterServlet extends BaseServlet {

    private final ClubService clubService = new ClubService();
    private final ActivityService activityService = new ActivityService();
    private final RegistrationService registrationService = new RegistrationService();
    private final AdminService adminService = new AdminService();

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
            if ("export".equals(WebUtil.str(req, "action"))) {
                export(req, resp, user, club, act);
                return;
            }
            RegistrationStatus status = parseStatus(WebUtil.str(req, "status"));
            List<Registration> roster = registrationService.listByActivity(activityId, status);
            int[] counts = registrationService.counts(activityId);
            req.setAttribute("act", act);
            req.setAttribute("club", club);
            req.setAttribute("roster", roster);
            req.setAttribute("counts", counts);
            req.setAttribute("status", status == null ? "ALL" : status.name());
            forward(req, resp, "leader/roster.jsp");
        } catch (BizException e) {
            flash(req, "error", e.getMessage());
            redirect(req, resp, "/leader/activities");
        }
    }

    /** 导出 CSV：UTF-8 BOM 防止 Excel 乱码；所有单元格经受公式注入防护；导出行为写入审计日志 */
    private void export(HttpServletRequest req, HttpServletResponse resp, User user, Club club, Activity act)
            throws IOException {
        List<Registration> all = registrationService.listByActivity(act.getActivityId(), null);
        StringBuilder sb = new StringBuilder();
        sb.append(CsvUtil.BOM);
        sb.append(CsvUtil.line("序号", "学号", "姓名", "报名状态", "报名时间", "签到时间", "签到方式"));
        int index = 1;
        for (Registration r : all) {
            sb.append(CsvUtil.line(
                    String.valueOf(index++),
                    r.getStudentUsername(),
                    r.getStudentName(),
                    r.getStatusLabel(),
                    r.getRegisteredAtText(),
                    r.getCheckinTimeText(),
                    r.getMethodLabel()));
        }
        adminService.record(user.getUserId(), "LEADER", "EXPORT_ROSTER", "ACTIVITY", act.getActivityId(),
                "导出签到表：" + act.getTitle() + "（" + club.getClubName() + "）", WebUtil.clientIp(req));

        String fileName = "签到表_" + act.getTitle() + ".csv";
        String encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name()).replace("+", "%20");
        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"roster_" + act.getActivityId()
                + ".csv\"; filename*=UTF-8''" + encoded);
        resp.setHeader("Cache-Control", "no-store");
        resp.getWriter().write(sb.toString());
        resp.getWriter().flush();
    }

    private RegistrationStatus parseStatus(String s) {
        if (s == null || s.isEmpty() || "ALL".equals(s)) {
            return null;
        }
        try {
            return RegistrationStatus.valueOf(s);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
