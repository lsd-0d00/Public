package cn.edu.club.web.listener;

import cn.edu.club.service.ActivityService;
import cn.edu.club.tx.TransactionManager;
import org.apache.commons.dbcp2.BasicDataSource;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;

/**
 * 应用生命周期监听：
 * 启动时读取 db.properties 并初始化 DBCP2 连接池，注册事务管理器，启动每分钟一次的到期结算任务；
 * 销毁时关闭调度线程与连接池。
 */
public class AppContextListener implements ServletContextListener {

    private BasicDataSource dataSource;
    private ScheduledExecutorService scheduler;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        final ServletContext context = sce.getServletContext();
        try {
            Properties props = loadProperties(context);
            BasicDataSource ds = new BasicDataSource();
            ds.setDriverClassName(props.getProperty("jdbc.driver", "com.mysql.cj.jdbc.Driver"));
            ds.setUrl(require(props, "jdbc.url"));
            ds.setUsername(require(props, "jdbc.username"));
            ds.setPassword(props.getProperty("jdbc.password", ""));
            ds.setInitialSize(intProp(props, "pool.initialSize", 5));
            ds.setMaxTotal(intProp(props, "pool.maxTotal", 20));
            ds.setMaxIdle(intProp(props, "pool.maxIdle", 10));
            ds.setMinIdle(intProp(props, "pool.minIdle", 2));
            ds.setMaxWaitMillis(intProp(props, "pool.maxWaitMillis", 5000));
            ds.setValidationQuery("SELECT 1");
            ds.setTestOnBorrow(true);
            ds.setDefaultAutoCommit(true);
            this.dataSource = ds;
            TransactionManager.init(ds);
            context.setAttribute("dataSource", ds);
            context.log("初始化数据源成功：" + props.getProperty("jdbc.url"));

            final ThreadFactory factory = r -> {
                Thread t = new Thread(r, "club-scheduled-task");
                t.setDaemon(true);
                return t;
            };
            scheduler = Executors.newSingleThreadScheduledExecutor(factory);
            scheduler.scheduleAtFixedRate(() -> {
                try {
                    new ActivityService().finalizeExpired();
                } catch (Exception e) {
                    context.log("定时结算任务执行失败", e);
                }
            }, 60, 60, TimeUnit.SECONDS);
            context.log("定时任务已启动：每 60 秒执行到期结束/关闭签到/缺席判定");
        } catch (Exception e) {
            throw new IllegalStateException("应用初始化失败：" + e.getMessage(), e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
        if (dataSource != null) {
            try {
                dataSource.close();
            } catch (Exception e) {
                sce.getServletContext().log("关闭连接池失败", e);
            }
        }
    }

    private Properties loadProperties(ServletContext context) throws Exception {
        InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream("db.properties");
        if (in == null) {
            in = context.getResourceAsStream("/WEB-INF/classes/db.properties");
        }
        if (in == null) {
            throw new IllegalStateException("未找到 db.properties，请参考 db.properties.example 在 src/main/resources 下创建");
        }
        Properties props = new Properties();
        try (InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            props.load(reader);
        }
        return props;
    }

    private String require(Properties props, String key) {
        String v = props.getProperty(key);
        if (v == null || v.trim().isEmpty()) {
            throw new IllegalStateException("db.properties 缺少配置项：" + key);
        }
        return v.trim();
    }

    private int intProp(Properties props, String key, int defaultValue) {
        String v = props.getProperty(key);
        if (v == null || v.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
