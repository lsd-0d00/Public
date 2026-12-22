package cn.edu.club.web.servlet;

import cn.edu.club.domain.Activity;
import cn.edu.club.domain.Club;
import cn.edu.club.domain.User;
import cn.edu.club.enums.ActivityStatus;
import cn.edu.club.exception.BizException;
import cn.edu.club.service.ActivityService;
import cn.edu.club.service.ClubService;
import cn.edu.club.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** 负责人活动管理：/leader/activities（列表、新建/编辑草稿、发布、取消、归档） */
public class LeaderActivityServlet extends BaseServlet {

    private final ClubService clubService = new ClubService();
    private final ActivityService activityService = new ActivityService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        try {
            Club club = clubService.getByLeader(user.getUserId());
            if (club == null) {
                throw new BizException("当前账号未绑定社团，请联系管理员");
            }
            String action = WebUtil.str(req, "action");
            if ("edit".equals(action)) {
                Long id = WebUtil.optLong(req, "id");
                Activity act;
                if (id == null) {
                    act = new Activity();
                    act.setCapacity(50);
                    act.setCheckinMode("CODE");
                } else {
                    act = activityService.getOwned(club.getClubId(), id);
                }
                req.setAttribute("act", act);
                req.setAttribute("club", club);
                forward(req, resp, "leader/activity_form.jsp");
                return;
            }
            String statusName = WebUtil.str(req, "status");
            ActivityStatus status = parseStatus(statusName);
            List<Activity> list = activityService.listByClub(club.getClubId(), status);
            req.setAttribute("list", list);
            req.setAttribute("club", club);
            req.setAttribute("status", status == null ? "ALL" : status.name());
            forward(req, resp, "leader/activities.jsp");
        } catch (BizException e) {
            flash(req, "error", e.getMessage());
            redirect(req, resp, "/leader/activities");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        String action = WebUtil.str(req, "action");
        try {
            Club club = clubService.getByLeader(user.getUserId());
            if (club == null) {
                throw new BizException("当前账号未绑定社团，请联系管理员");
            }
            String ip = WebUtil.clientIp(req);
            if ("save".equals(action)) {
                Long id = WebUtil.optLong(req, "id");
                try {
                    long savedId = activityService.saveDraft(club.getClubId(), id,
                            WebUtil.required(req, "title", "活动名称"),
                            WebUtil.required(req, "description", "活动说明"),
                            WebUtil.required(req, "location", "活动地点"),
                            WebUtil.required(req, "startTime", "活动开始时间"),
                            WebUtil.required(req, "endTime", "活动结束时间"),
                            WebUtil.required(req, "regStartTime", "报名开始时间"),
                            WebUtil.required(req, "regEndTime", "报名截止时间"),
                            WebUtil.reqInt(req, "capacity", "名额上限"),
                            WebUtil.str(req, "checkinMode"),
                            user.getUserId(), ip);
                    flash(req, "success", "草稿已保存（活动编号 #" + savedId + "）");
                    redirect(req, resp, "/leader/activities");
                } catch (BizException e) {
                    Activity act = new Activity();
                    act.setCapacity(50);
                    act.setCheckinMode("CODE");
                    if (id != null) {
                        try {
                            act = activityService.getOwned(club.getClubId(), id);
                        } catch (BizException ignore) {
                            // 权限错误时仍展示空白表单与错误信息
                        }
                    }
                    req.setAttribute("act", act);
                    req.setAttribute("club", club);
                    req.setAttribute("error", e.getMessage());
                    forward(req, resp, "leader/activity_form.jsp");
                }
                return;
            }
            long activityId = WebUtil.reqLong(req, "id", "活动");
            if ("publish".equals(action)) {
                activityService.publish(club.getClubId(), activityId, user.getUserId(), ip);
                flash(req, "success", "活动已发布，学生现可查看并报名");
            } else if ("cancel".equals(action)) {
                activityService.cancel(club.getClubId(), activityId, WebUtil.required(req, "reason", "取消理由"),
                        user.getUserId(), ip);
                flash(req, "success", "活动已取消，签到会话已关闭");
            } else if ("archive".equals(action)) {
                activityService.archive(club.getClubId(), activityId, user.getUserId(), ip);
                flash(req, "success", "活动已归档，名单与签到结果转为只读");
            } else {
                flash(req, "error", "不支持的操作");
            }
        } catch (BizException e) {
            flash(req, "error", e.getMessage());
        }
        redirect(req, resp, "/leader/activities");
    }

    private ActivityStatus parseStatus(String s) {
        if (s == null || s.isEmpty() || "ALL".equals(s)) {
            return null;
        }
        try {
            return ActivityStatus.valueOf(s);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
