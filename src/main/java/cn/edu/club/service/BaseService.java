package cn.edu.club.service;

import cn.edu.club.exception.BizException;
import cn.edu.club.exception.SystemException;
import cn.edu.club.tx.TransactionManager;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Service 基类：模板方法统一事务边界。
 * write() 内抛出 BizException 或任何运行时异常都会回滚；SQLException 包装为 SystemException。
 */
public abstract class BaseService {

    protected interface TxWork<T> {
        T run(Connection conn) throws SQLException;
    }

    protected <T> T read(String errorMessage, TxWork<T> work) {
        Connection conn = null;
        try {
            conn = TransactionManager.begin();
            T result = work.run(conn);
            TransactionManager.commit(conn);
            return result;
        } catch (SQLException e) {
            TransactionManager.rollback(conn);
            throw new SystemException(errorMessage, e);
        } catch (RuntimeException e) {
            TransactionManager.rollback(conn);
            throw e;
        } finally {
            TransactionManager.close(conn);
        }
    }

    protected <T> T write(String errorMessage, TxWork<T> work) {
        Connection conn = null;
        try {
            conn = TransactionManager.begin();
            T result = work.run(conn);
            TransactionManager.commit(conn);
            return result;
        } catch (SQLException e) {
            TransactionManager.rollback(conn);
            throw new SystemException(errorMessage, e);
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
}
