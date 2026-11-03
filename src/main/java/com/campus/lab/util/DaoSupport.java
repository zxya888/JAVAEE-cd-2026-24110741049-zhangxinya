package com.campus.lab.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DAO 公共父类：统一处理连接获取/释放、参数绑定、结果映射与事务连接复用。
 */
public abstract class DaoSupport {

    private static final Logger LOG = Logger.getLogger(DaoSupport.class.getName());

    protected <T> List<T> queryList(String sql, Class<T> type, Object... params) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        boolean tx = DBUtil.inTransaction();
        try {
            conn = DBUtil.getConnection();
            ps = prepare(conn, sql, params);
            rs = ps.executeQuery();
            List<T> list = new ArrayList<T>();
            while (rs.next()) {
                list.add(RowMapper.map(rs, type));
            }
            return list;
        } catch (Exception e) {
            throw dataError(sql, e);
        } finally {
            DBUtil.closeQuietly(rs, ps);
            if (!tx) {
                DBUtil.release(conn);
            }
        }
    }

    protected <T> T queryOne(String sql, Class<T> type, Object... params) {
        List<T> list = queryList(sql, type, params);
        return list.isEmpty() ? null : list.get(0);
    }

    protected List<Map<String, Object>> queryMaps(String sql, Object... params) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        boolean tx = DBUtil.inTransaction();
        try {
            conn = DBUtil.getConnection();
            ps = prepare(conn, sql, params);
            rs = ps.executeQuery();
            List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
            ResultSetMetaData md = rs.getMetaData();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<String, Object>();
                for (int i = 1; i <= md.getColumnCount(); i++) {
                    row.put(md.getColumnLabel(i), rs.getObject(i));
                }
                list.add(row);
            }
            return list;
        } catch (Exception e) {
            throw dataError(sql, e);
        } finally {
            DBUtil.closeQuietly(rs, ps);
            if (!tx) {
                DBUtil.release(conn);
            }
        }
    }

    protected Map<String, Object> queryMap(String sql, Object... params) {
        List<Map<String, Object>> list = queryMaps(sql, params);
        return list.isEmpty() ? new LinkedHashMap<String, Object>() : list.get(0);
    }

    protected long queryCount(String sql, Object... params) {
        Object v = queryScalar(sql, params);
        return v == null ? 0 : new java.math.BigDecimal(v.toString()).longValue();
    }

    protected Object queryScalar(String sql, Object... params) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        boolean tx = DBUtil.inTransaction();
        try {
            conn = DBUtil.getConnection();
            ps = prepare(conn, sql, params);
            rs = ps.executeQuery();
            return rs.next() ? rs.getObject(1) : null;
        } catch (Exception e) {
            throw dataError(sql, e);
        } finally {
            DBUtil.closeQuietly(rs, ps);
            if (!tx) {
                DBUtil.release(conn);
            }
        }
    }

    protected int execute(String sql, Object... params) {
        Connection conn = null;
        PreparedStatement ps = null;
        boolean tx = DBUtil.inTransaction();
        try {
            conn = DBUtil.getConnection();
            ps = prepare(conn, sql, params);
            return ps.executeUpdate();
        } catch (Exception e) {
            throw dataError(sql, e);
        } finally {
            DBUtil.closeQuietly(ps);
            if (!tx) {
                DBUtil.release(conn);
            }
        }
    }

    protected long insert(String sql, Object... params) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        boolean tx = DBUtil.inTransaction();
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            bind(ps, params);
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getLong(1) : 0L;
        } catch (Exception e) {
            throw dataError(sql, e);
        } finally {
            DBUtil.closeQuietly(rs, ps);
            if (!tx) {
                DBUtil.release(conn);
            }
        }
    }

    private PreparedStatement prepare(Connection conn, String sql, Object... params) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(sql);
        bind(ps, params);
        return ps;
    }

    private void bind(PreparedStatement ps, Object... params) throws SQLException {
        if (params == null) {
            return;
        }
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    private RuntimeException dataError(String sql, Exception e) {
        LOG.log(Level.SEVERE, "SQL 执行失败: " + sql, e);
        return new BizException("数据访问失败：" + e.getMessage());
    }
}
