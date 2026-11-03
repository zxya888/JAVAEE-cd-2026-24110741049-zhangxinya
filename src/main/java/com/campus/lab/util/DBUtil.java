package com.campus.lab.util;

import com.alibaba.druid.pool.DruidDataSource;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 数据源与事务管理：Druid 连接池 + ThreadLocal 绑定事务连接。
 */
public final class DBUtil {

    private static final Logger LOG = Logger.getLogger(DBUtil.class.getName());
    private static final DruidDataSource DS = new DruidDataSource();
    private static final ThreadLocal<Connection> HOLDER = new ThreadLocal<Connection>();

    static {
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("classpath 下缺少 db.properties 配置文件");
            }
            Properties p = new Properties();
            p.load(in);
            DS.setDriverClassName(p.getProperty("jdbc.driver"));
            DS.setUrl(p.getProperty("jdbc.url"));
            DS.setUsername(p.getProperty("jdbc.username"));
            DS.setPassword(p.getProperty("jdbc.password"));
            DS.setInitialSize(intProp(p, "pool.initialSize", 3));
            DS.setMinIdle(intProp(p, "pool.minIdle", 3));
            DS.setMaxActive(intProp(p, "pool.maxActive", 20));
            DS.setMaxWait(10000);
            DS.setValidationQuery("SELECT 1");
            DS.setTestWhileIdle(true);
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DBUtil() {
    }

    private static int intProp(Properties p, String key, int def) {
        try {
            return Integer.parseInt(p.getProperty(key, String.valueOf(def)));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    /** 事务内返回绑定连接，非事务返回池中连接（调用方需自行释放） */
    public static Connection getConnection() throws SQLException {
        Connection c = HOLDER.get();
        return c != null ? c : DS.getConnection();
    }

    public static boolean inTransaction() {
        return HOLDER.get() != null;
    }

    public static void begin() throws SQLException {
        if (HOLDER.get() != null) {
            throw new IllegalStateException("事务已开启，禁止嵌套 begin()");
        }
        Connection c = DS.getConnection();
        c.setAutoCommit(false);
        HOLDER.set(c);
    }

    public static void commit() throws SQLException {
        Connection c = HOLDER.get();
        if (c != null) {
            c.commit();
        }
    }

    public static void rollback() {
        Connection c = HOLDER.get();
        if (c != null) {
            try {
                c.rollback();
            } catch (SQLException e) {
                LOG.log(Level.WARNING, "事务回滚失败", e);
            }
        }
    }

    /** 结束事务并释放连接，必须放在 finally 中调用 */
    public static void end() {
        Connection c = HOLDER.get();
        HOLDER.remove();
        if (c != null) {
            try {
                c.setAutoCommit(true);
            } catch (SQLException ignored) {
                // ignore
            }
            try {
                c.close();
            } catch (SQLException e) {
                LOG.log(Level.WARNING, "连接归还失败", e);
            }
        }
    }

    /** 释放非事务连接；事务连接由 end() 统一关闭 */
    public static void release(Connection c) {
        if (c == null || HOLDER.get() == c) {
            return;
        }
        try {
            c.close();
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "连接关闭失败", e);
        }
    }

    public static void closeQuietly(AutoCloseable... resources) {
        for (AutoCloseable r : resources) {
            if (r != null) {
                try {
                    r.close();
                } catch (Exception ignored) {
                    // ignore
                }
            }
        }
    }
}
