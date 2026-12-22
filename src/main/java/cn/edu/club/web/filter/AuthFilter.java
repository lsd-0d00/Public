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
import java.net.URLEncoder;

/**
 * 登录校验：映射 /student/*、/leader/*、/admin/*。
 * 未登录时跳转登录页，并通过 redirect 参数保留来源地址（登录成功后回跳）。
 */
public class AuthFilter implements Filter {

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
            String target = request.getRequestURI().substring(request.getContextPath().length());
            String query = request.getQueryString();
            if (query != null && !query.isEmpty()) {
                target = target + "?" + query;
            }
            response.sendRedirect(request.getContextPath() + "/login?redirect="
                    + URLEncoder.encode(target, "UTF-8"));
            return;
        }
        if (!user.isEnabled()) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        chain.doFilter(req, resp);
    }

    @Override
    public void destroy() {
    }
}
