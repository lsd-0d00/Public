package cn.edu.club.exception;

/** 业务异常：表示可预期的业务校验失败，消息可直接展示给用户 */
public class BizException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public BizException(String message) {
        super(message);
    }
}
