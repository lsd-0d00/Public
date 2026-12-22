package cn.edu.club.service;

import cn.edu.club.dao.AuditLogDao;
import cn.edu.club.dao.UserDao;
import cn.edu.club.domain.User;
import cn.edu.club.enums.Role;
import cn.edu.club.exception.BizException;
import cn.edu.club.exception.SystemException;
import cn.edu.club.tx.TransactionManager;
import cn.edu.club.util.PasswordUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.regex.Pattern;

/** 登录认证与学生自助注册 */
public class AuthService extends BaseService {

    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_]{4,20}$");
    private static final Pattern PASSWORD = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{8,32}$");

    private final UserDao userDao = new UserDao();
    private final AuditLogDao auditDao = new AuditLogDao();

    /** 登录：账号或密码错误统一提示，不泄露账号是否存在；停用账号拒绝登录 */
    public User login(String username, String password, String ip) {
        Connection conn = null;
        try {
            conn = TransactionManager.begin();
            User user = userDao.findByUsername(conn, username);
            if (user == null || !PasswordUtil.verify(password, user.getPasswordHash())) {
                throw new BizException("账号或密码错误");
            }
            if (!user.isEnabled()) {
                throw new BizException("账号已停用，请联系管理员");
            }
            userDao.updateLastLogin(conn, user.getUserId());
            auditDao.insert(conn, user.getUserId(), user.getRole().name(), "LOGIN", "USER",
                    user.getUserId(), "用户登录", ip);
            TransactionManager.commit(conn);
            user.setPasswordHash(null);
            return user;
        } catch (SQLException e) {
            TransactionManager.rollback(conn);
            throw new SystemException("登录失败，请稍后重试", e);
        } catch (BizException e) {
            TransactionManager.rollback(conn);
            throw e;
        } catch (RuntimeException e) {
            TransactionManager.rollback(conn);
            throw e;
        } finally {
            TransactionManager.close(conn);
        }
    }

    /** 学生自助注册：账号唯一、密码强度与两次输入一致由服务端校验 */
    public long registerStudent(String username, String realName, String password, String confirmPassword, String ip) {
        if (!USERNAME.matcher(username == null ? "" : username).matches()) {
            throw new BizException("账号须为 4-20 位字母、数字或下划线");
        }
        if (realName == null || realName.length() < 2 || realName.length() > 20) {
            throw new BizException("姓名长度须为 2-20 个字符");
        }
        if (password == null || !PASSWORD.matcher(password).matches()) {
            throw new BizException("密码长度 8-32 位，且必须同时包含字母和数字");
        }
        if (!password.equals(confirmPassword)) {
            throw new BizException("两次输入的密码不一致");
        }
        return write("注册失败，请稍后重试", conn -> {
            if (userDao.existsUsername(conn, username)) {
                throw new BizException("该账号已被占用，请更换账号");
            }
            long userId = userDao.insert(conn, username, PasswordUtil.hash(password), realName, Role.STUDENT);
            auditDao.insert(conn, userId, Role.STUDENT.name(), "REGISTER", "USER", userId, "学生自助注册", ip);
            return userId;
        });
    }
}
