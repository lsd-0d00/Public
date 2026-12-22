package cn.edu.club.util;

import cn.edu.club.exception.BizException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** 日期时间格式转换工具：数据库 DATETIME <-> LocalDateTime <-> 页面字符串 */
public final class DateTimes {

    public static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    public static final DateTimeFormatter INPUT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter SECONDS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private DateTimes() {
    }

    public static String format(LocalDateTime t) {
        return t == null ? "" : t.format(DISPLAY);
    }

    /** 供 <input type="datetime-local"> 的 value 使用 */
    public static String formatInput(LocalDateTime t) {
        return t == null ? "" : t.format(INPUT);
    }

    /** 兼容浏览器 datetime-local 与人工输入的 "yyyy-MM-dd HH:mm" / 带秒格式 */
    public static LocalDateTime parse(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new BizException("时间不能为空");
        }
        String s = text.trim();
        try {
            return LocalDateTime.parse(s, INPUT);
        } catch (DateTimeParseException ignore) {
            // try next
        }
        try {
            return LocalDateTime.parse(s, DISPLAY);
        } catch (DateTimeParseException ignore) {
            // try next
        }
        try {
            return LocalDateTime.parse(s, SECONDS);
        } catch (DateTimeParseException e) {
            throw new BizException("时间格式不正确，应为 yyyy-MM-dd HH:mm");
        }
    }

    public static LocalDate parseDate(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim(), DATE);
        } catch (DateTimeParseException e) {
            throw new BizException("日期格式不正确，应为 yyyy-MM-dd");
        }
    }
}
