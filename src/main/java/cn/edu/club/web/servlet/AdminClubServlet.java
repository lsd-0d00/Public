package cn.edu.club.web.servlet;

import cn.edu.club.domain.Club;
import cn.edu.club.domain.User;
import cn.edu.club.exception.BizException;
import cn.edu.club.service.AdminService;
import cn.edu.club.service.ClubService;
import cn.edu.club.util.WebUtil;
import cn.edu.club.web.listener.SessionRegistry;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** 管理员社团账号管理：/admin/clubs（列表、新建社团与负责人账号、启用/停用、重置密码） */
public class AdminClubServlet extends BaseServlet {

    private final AdminService adminService = new AdminService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<Club> clubs = adminService.listClubs();
        req.setAttribute("clubs", clubs);
        req.setAttribute("categories", ClubService.CATEGORIES);
        forward(req, resp, "admin/clubs.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User admin = currentUser(req);
        String action = WebUtil.str(req, "action");
        try {
            String ip = WebUtil.clientIp(req);
            if ("create".equals(action)) {
                String leaderUsername = WebUtil.required(req, "leaderUsername", "负责人账号");
                adminService.createClub(admin.getUserId(),
                        WebUtil.required(req, "clubName", "社团名称"),
                        WebUtil.required(req, "category", "社团类别"),
                        WebUtil.str(req, "description"),
                        leaderUsername,
                        WebUtil.required(req, "leaderRealName", "负责人姓名"),
                        req.getParameter("password"),
                        req.getParameter("confirmPassword"),
                        ip);
                flash(req, "success", "社团创建成功，负责人登录账号为 " + leaderUsername + "，请将初始密码告知负责人");
            } else if ("toggle".equals(action)) {
                long clubId = WebUtil.reqLong(req, "clubId", "社团");
                boolean enable = "1".equals(WebUtil.str(req, "enable"));
                long leaderId = adminService.toggleClub(admin.getUserId(), clubId, enable, ip);
                if (!enable) {
                    SessionRegistry.kick(leaderId);
                    flash(req, "success", "社团账号已停用，该负责人已被强制下线");
                } else {
                    flash(req, "success", "社团账号已启用");
                }
            } else if ("reset".equals(action)) {
                long clubId = WebUtil.reqLong(req, "clubId", "社团");
                long leaderId = adminService.resetLeaderPassword(admin.getUserId(), clubId,
                        req.getParameter("newPassword"), req.getParameter("confirmPassword"), ip);
                SessionRegistry.kick(leaderId);
                flash(req, "success", "负责人登录密码已重置，该负责人需使用新密码重新登录");
            } else {
                flash(req, "error", "不支持的操作");
            }
        } catch (BizException e) {
            flash(req, "error", e.getMessage());
        }
        redirect(req, resp, "/admin/clubs");
    }
}
