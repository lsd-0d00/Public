package cn.edu.club.web.servlet;

import cn.edu.club.domain.Activity;
import cn.edu.club.domain.Registration;
import cn.edu.club.domain.User;
import cn.edu.club.enums.Role;
import cn.edu.club.exception.BizException;
import cn.edu.club.service.ActivityService;
import cn.edu.club.service.RegistrationService;
import cn.edu.club.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** 活动浏览：列表（公开）与详情（公开，登录学生可看本人报名状态） */
public class ActivityServlet extends BaseServlet {

    private final ActivityService activityService = new ActivityService();
    private final RegistrationService registrationService = new RegistrationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id;
        try {
            id = WebUtil.optLong(req, "id");
        } catch (BizException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        if (id != null) {
            Activity act = activityService.detailPublished(id);
            if (act == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            User user = currentUser(req);
            Registration myReg = null;
            if (user != null && user.getRole() == Role.STUDENT) {
                myReg = registrationService.findDetail(id, user.getUserId());
            }
            req.setAttribute("act", act);
            req.setAttribute("myReg", myReg);
            forward(req, resp, "student/activity_detail.jsp");
            return;
        }
        String keyword = WebUtil.str(req, "keyword");
        String category = WebUtil.str(req, "category");
        String state = WebUtil.str(req, "state");
        List<Activity> list = activityService.listPublished(keyword, category, state);
        req.setAttribute("list", list);
        req.setAttribute("keyword", keyword);
        req.setAttribute("category", category);
        req.setAttribute("state", state.isEmpty() ? "ALL" : state);
        forward(req, resp, "student/activities.jsp");
    }
}
