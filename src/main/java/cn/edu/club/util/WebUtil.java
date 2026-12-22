package cn.edu.club.util;

import cn.edu.club.exception.BizException;

import javax.servlet.http.HttpServletRequest;

/** Web 层参数处理工具：统一去空格、类型转换、异常提示与客户端 IP 获取 */
public final class WebUtil {

    private WebUtil() {
    }

    public static String str(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    public static String required(HttpServletRequest req, String name, String label) {
        String v = str(req, name);
        if (v.isEmpty()) {
            throw new BizException(label + "不能为空");
        }
        return v;
    }

    public static Long optLong(HttpServletRequest req, String name) {
        String v = str(req, name);
        if (v.isEmpty()) {
            return null;
        }
        try {
            return Long.valueOf(v);
        } catch (NumberFormatException e) {
            throw new BizException("参数 " + name + " 格式不正确");
        }
    }

    public static long reqLong(HttpServletRequest req, String name, String label) {
        Long v = optLong(req, name);
        if (v == null) {
            throw new BizException(label + "不能为空");
        }
        return v;
    }

    public static Integer optInt(HttpServletRequest req, String name) {
        String v = str(req, name);
        if (v.isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(v);
        } catch (NumberFormatException e) {
            throw new BizException("参数 " + name + " 格式不正确");
        }
    }

    public static int reqInt(HttpServletRequest req, String name, String label) {
        Integer v = optInt(req, name);
        if (v == null) {
            throw new BizException(label + "不能为空");
        }
        return v;
    }

    /** 获取客户端 IP，兼容反向代理场景，最长 45 字符（兼容 IPv6） */
    public static String clientIp(HttpServletRequest req) {
        String ip = req.getHeader("X-Forwarded-For");
        if (ip != null && !ip.trim().isEmpty()) {
            int comma = ip.indexOf(',');
            ip = (comma > 0 ? ip.substring(0, comma) : ip).trim();
        } else {
            ip = req.getRemoteAddr();
        }
        if (ip == null) {
            return "";
        }
        return ip.length() > 45 ? ip.substring(0, 45) : ip;
    }

    /** 页面间跳转地址白名单：只允许站内以单个 "/" 开头的相对路径，防止开放重定向 */
    public static String safeBack(HttpServletRequest req, String name, String defaultPath) {
        String v = req.getParameter(name);
        if (v == null) {
            return defaultPath;
        }
        v = v.trim();
        if (v.startsWith("/") && !v.startsWith("//") && !v.contains("\r") && !v.contains("\n")
                && v.indexOf('\\') < 0) {
            return v;
        }
        return defaultPath;
    }

    public static void flash(HttpServletRequest req, String type, String message) {
        req.getSession(true).setAttribute("flashType", type);
        req.getSession(true).setAttribute("flashMessage", message);
    }

    public static int page(HttpServletRequest req, String name) {
        String v = str(req, name);
        if (v.isEmpty()) {
            return 1;
        }
        try {
            int p = Integer.parseInt(v);
            return p < 1 ? 1 : p;
        } catch (NumberFormatException e) {
            return 1;
        }
    }
}
