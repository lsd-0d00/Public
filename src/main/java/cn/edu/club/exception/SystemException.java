package cn.edu.club.exception;

/** 系统异常：数据库、IO 等不可预期错误，对外统一显示友好提示，详细堆栈记录到服务器日志 */
public class SystemException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public SystemException(String message, Throwable cause) {
        super(message, cause);
    }
}
