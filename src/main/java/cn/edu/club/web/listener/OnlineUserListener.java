package cn.edu.club.web.listener;

import cn.edu.club.domain.User;

import javax.servlet.http.HttpSessionAttributeListener;
import javax.servlet.http.HttpSessionBindingEvent;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;

/** 监听 Session 中 loginUser 属性的写入与移除，登记/移除在线会话 */
public class OnlineUserListener implements HttpSessionListener, HttpSessionAttributeListener {

    private static final String LOGIN_USER = "loginUser";

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        // 新会话尚未登录，无需登记
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        SessionRegistry.removeBySession(se.getSession());
    }

    @Override
    public void attributeAdded(HttpSessionBindingEvent event) {
        if (LOGIN_USER.equals(event.getName()) && event.getValue() instanceof User) {
            SessionRegistry.register(((User) event.getValue()).getUserId(), event.getSession());
        }
    }

    @Override
    public void attributeRemoved(HttpSessionBindingEvent event) {
        if (LOGIN_USER.equals(event.getName()) && event.getValue() instanceof User) {
            SessionRegistry.unregister(((User) event.getValue()).getUserId(), event.getSession());
        }
    }

    @Override
    public void attributeReplaced(HttpSessionBindingEvent event) {
        if (LOGIN_USER.equals(event.getName())) {
            if (event.getValue() instanceof User) {
                SessionRegistry.unregister(((User) event.getValue()).getUserId(), event.getSession());
            }
            Object current = event.getSession().getAttribute(LOGIN_USER);
            if (current instanceof User) {
                SessionRegistry.register(((User) current).getUserId(), event.getSession());
            }
        }
    }
}
