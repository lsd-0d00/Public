package cn.edu.club.web.listener;

import javax.servlet.http.HttpSession;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 在线会话台账：userId -> HttpSession。
 * 管理员停用社团账号或重置密码后，可据此强制对应负责人下线。
 */
public final class SessionRegistry {

    private static final ConcurrentMap<Long, HttpSession> ONLINE = new ConcurrentHashMap<Long, HttpSession>();

    private SessionRegistry() {
    }

    public static void register(Long userId, HttpSession session) {
        if (userId != null && session != null) {
            ONLINE.put(userId, session);
        }
    }

    public static void unregister(Long userId, HttpSession session) {
        if (userId != null) {
            ONLINE.remove(userId, session);
        }
    }

    public static void removeBySession(HttpSession session) {
        if (session != null) {
            ONLINE.values().removeIf(s -> s == session);
        }
    }

    /** 强制指定用户下线：使其 Session 立即失效，后续请求被 AuthFilter 拦截 */
    public static void kick(Long userId) {
        if (userId == null) {
            return;
        }
        HttpSession session = ONLINE.remove(userId);
        if (session != null) {
            try {
                session.invalidate();
            } catch (IllegalStateException ignore) {
                // 会话已失效
            }
        }
    }

    public static int onlineCount() {
        return ONLINE.size();
    }
}
