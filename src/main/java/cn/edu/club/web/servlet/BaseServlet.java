package cn.edu.club.web.servlet;

import cn.edu.club.domain.User;
import cn.edu.club.enums.Role;
import cn.edu.club.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/** Servlet 基类：当前用户、视图转发、重定向、Flash 提示与角色首页 */
public abstract class BaseServlet extends HttpServlet {

    protected static final String LOGIN_USER = "loginUser";

    protected User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute(LOGIN_USER);
    }

    protected void forward(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + view).forward(req, resp);
    }

    /** path 以 "/" 开头，自动拼接上下文路径 */
    protected void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    protected void flash(HttpServletRequest req, String type, String message) {
        WebUtil.flash(req, type, message);
    }

    protected String homeFor(User user) {
        if (user.getRole() == Role.ADMIN) {
            return "/admin/clubs";
        }
        if (user.getRole() == Role.LEADER) {
            return "/leader/activities";
        }
        return "/activities";
    }

    /** 登录成功后的回跳地址必须属于当前角色可访问的范围，避免越权跳转与开放重定向 */
    protected boolean isAllowedTarget(User user, String target) {
        if (target == null || !target.startsWith("/") || target.startsWith("//")
                || target.contains("\r") || target.contains("\n")) {
            return false;
        }
        if (target.startsWith("/login") || target.startsWith("/logout") || target.startsWith("/register")) {
            return false;
        }
        if (user.getRole() == Role.STUDENT) {
            return target.equals("/activities") || target.startsWith("/activities?")
                    || target.startsWith("/student/");
        }
        if (user.getRole() == Role.LEADER) {
            return target.startsWith("/leader/");
        }
        return target.startsWith("/admin/");
    }
}
