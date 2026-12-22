package cn.edu.club.web.servlet;

import cn.edu.club.domain.Registration;
import cn.edu.club.domain.User;
import cn.edu.club.exception.BizException;
import cn.edu.club.service.RegistrationService;
import cn.edu.club.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** 学生报名：我的报名、报名、取消报名（仅使用 Session 中的 studentId，不信任前端传入） */
public class StudentRegistrationServlet extends BaseServlet {

    private final RegistrationService registrationService = new RegistrationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        List<Registration> list = registrationService.listMine(user.getUserId());
        req.setAttribute("list", list);
        forward(req, resp, "student/my_registrations.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        String action = WebUtil.str(req, "action");
        try {
            long activityId = WebUtil.reqLong(req, "activityId", "活动");
            if ("register".equals(action)) {
                registrationService.register(activityId, user.getUserId());
                flash(req, "success", "报名成功，请在活动开始前 30 分钟至活动结束期间完成签到");
            } else if ("cancel".equals(action)) {
                registrationService.cancel(activityId, user.getUserId());
                flash(req, "success", "已取消报名，名额已释放");
            } else {
                flash(req, "error", "不支持的操作");
            }
        } catch (BizException e) {
            flash(req, "error", e.getMessage());
        }
        redirect(req, resp, WebUtil.safeBack(req, "back", "/student/registrations"));
    }
}
