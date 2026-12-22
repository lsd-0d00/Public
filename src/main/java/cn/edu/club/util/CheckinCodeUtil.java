package cn.edu.club.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/** 签到码生成与摘要工具：6 位数字，数据库仅保存 SHA-256(code + ":" + activityId) */
public final class CheckinCodeUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    private CheckinCodeUtil() {
    }

    public static String generateCode() {
        return String.format("%06d", RANDOM.nextInt(1_000_000));
    }

    public static String sha256(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                sb.append(Character.forDigit((b >>> 4) & 0x0F, 16));
                sb.append(Character.forDigit(b & 0x0F, 16));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("当前 JDK 不支持 SHA-256", e);
        }
    }

    public static String hashCode(String code, long activityId) {
        return sha256(code + ":" + activityId);
    }
}
