package cn.edu.club.web.filter;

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
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * CSRF 同步令牌校验：
 * GET 等安全请求确保 Session 中存在 _csrf；所有 POST 请求必须携带同名表单参数且与 Session 一致。
 */
public class CsrfFilter implements Filter {

    private static final String TOKEN_KEY = "_csrf";
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;
        if ("POST".equalsIgnoreCase(request.getMethod())) {
            HttpSession session = request.getSession(false);
            String expected = session == null ? null : (String) session.getAttribute(TOKEN_KEY);
            String actual = request.getParameter(TOKEN_KEY);
            if (expected == null || actual == null
                    || !MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                    actual.getBytes(StandardCharsets.UTF_8))) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "表单已过期或来源不明，请刷新页面后重试");
                return;
            }
            chain.doFilter(req, resp);
            return;
        }
        HttpSession session = request.getSession(true);
        if (session.getAttribute(TOKEN_KEY) == null) {
            byte[] bytes = new byte[24];
            RANDOM.nextBytes(bytes);
            session.setAttribute(TOKEN_KEY, Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
        }
        chain.doFilter(req, resp);
    }

    @Override
    public void destroy() {
    }
}
