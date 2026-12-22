package cn.edu.club.web.filter;

import cn.edu.club.domain.User;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/** 角色鉴权：按 URL 前缀判断所需角色，Session 中的角色不可被前端篡改，越权返回 403 */
public class RoleFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;
        HttpSession session = request.getSession(false);
        User user = (session == null) ? null : (User) session.getAttribute("loginUser");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        String uri = request.getRequestURI().substring(request.getContextPath().length());
        String required = uri.startsWith("/admin/") ? "ADMIN"
                : uri.startsWith("/leader/") ? "LEADER" : "STUDENT";
        if (!required.equals(user.getRole().name())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "无权访问该资源");
            return;
        }
        chain.doFilter(req, resp);
    }

    @Override
    public void destroy() {
    }
}
