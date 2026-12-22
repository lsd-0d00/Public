package cn.edu.club.web.servlet;

import cn.edu.club.domain.User;
import cn.edu.club.exception.BizException;
import cn.edu.club.service.AuthService;
import cn.edu.club.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/** 认证入口：/login、/logout、/register */
public class AuthServlet extends BaseServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/login".equals(path)) {
            User user = currentUser(req);
            if (user != null) {
                redirect(req, resp, homeFor(user));
                return;
            }
            forward(req, resp, "auth/login.jsp");
        } else if ("/register".equals(path)) {
            forward(req, resp, "auth/register.jsp");
        } else {
            redirect(req, resp, "/login");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/login".equals(path)) {
            String username = WebUtil.str(req, "username");
            String password = req.getParameter("password");
            String redirect = req.getParameter("redirect");
            try {
                User user = authService.login(username, password == null ? "" : password, WebUtil.clientIp(req));
                HttpSession old = req.getSession(false);
                if (old != null) {
                    old.invalidate();
                }
                HttpSession session = req.getSession(true);
                session.setAttribute(LOGIN_USER, user);
                String target = isAllowedTarget(user, redirect) ? redirect : homeFor(user);
                resp.sendRedirect(req.getContextPath() + target);
            } catch (BizException e) {
                req.setAttribute("error", e.getMessage());
                req.setAttribute("username", username);
                req.setAttribute("redirect", redirect);
                forward(req, resp, "auth/login.jsp");
            }
        } else if ("/register".equals(path)) {
            String username = WebUtil.str(req, "username");
            String realName = WebUtil.str(req, "realName");
            String password = req.getParameter("password");
            String confirm = req.getParameter("confirmPassword");
            try {
                authService.registerStudent(username, realName, password, confirm, WebUtil.clientIp(req));
                flash(req, "success", "注册成功，请使用新账号登录");
                redirect(req, resp, "/login");
            } catch (BizException e) {
                req.setAttribute("error", e.getMessage());
                req.setAttribute("username", username);
                req.setAttribute("realName", realName);
                forward(req, resp, "auth/register.jsp");
            }
        } else if ("/logout".equals(path)) {
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            redirect(req, resp, "/login");
        } else {
            redirect(req, resp, "/login");
        }
    }
}
