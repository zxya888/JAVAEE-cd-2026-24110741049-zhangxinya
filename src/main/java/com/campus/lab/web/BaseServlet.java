package com.campus.lab.web;

import com.campus.lab.dao.LogDao;
import com.campus.lab.entity.OperationLog;
import com.campus.lab.entity.User;
import com.campus.lab.util.BizException;
import com.campus.lab.util.Constants;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet 基类：动作分发、视图转发、消息提示、权限校验、操作日志。
 */
public abstract class BaseServlet extends HttpServlet {

    protected static final Logger LOG = Logger.getLogger(BaseServlet.class.getName());

    /** 子类实现具体动作，action 由 URL 路径或 action 参数得出 */
    protected abstract void handle(HttpServletRequest req, HttpServletResponse resp, String action)
            throws Exception;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        dispatch(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        dispatch(req, resp);
    }

    private void dispatch(HttpServletRequest req, HttpServletResponse resp) {
        try {
            handle(req, resp, parseAction(req));
        } catch (BizException e) {
            renderError(req, resp, e.getMessage());
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "请求处理异常：" + req.getRequestURI(), e);
            renderError(req, resp, "系统异常：" + e.getMessage());
        }
    }

    protected String parseAction(HttpServletRequest req) {
        String path = req.getPathInfo();
        if (path != null && path.length() > 1) {
            String p = path.substring(1);
            int idx = p.indexOf('/');
            return idx >= 0 ? p.substring(0, idx) : p;
        }
        String action = req.getParameter("action");
        if (action != null && !action.trim().isEmpty()) {
            return action.trim();
        }
        String servletPath = req.getServletPath();
        return servletPath.substring(servletPath.lastIndexOf('/') + 1);
    }

    protected void forward(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + view).forward(req, resp);
    }

    protected void redirect(HttpServletRequest req, HttpServletResponse resp, String path)
            throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    /** 一次性提示消息，由页面头部渲染并清除 */
    protected void flash(HttpServletRequest req, String type, String message) {
        HttpSession session = req.getSession();
        session.setAttribute("flashType", type);
        session.setAttribute("flashMsg", message);
    }

    protected void renderError(HttpServletRequest req, HttpServletResponse resp, String message) {
        try {
            req.setAttribute("msg", message);
            forward(req, resp, "error.jsp");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "错误页渲染失败", e);
            try {
                resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, message);
            } catch (IOException ignored) {
                // ignore
            }
        }
    }

    protected User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute("loginUser");
    }

    protected Long currentUserId(HttpServletRequest req) {
        User user = currentUser(req);
        return user == null ? null : user.getId();
    }

    protected boolean isAdmin(HttpServletRequest req) {
        User user = currentUser(req);
        return user != null && Constants.ROLE_ADMIN.equals(user.getRole());
    }

    protected boolean isStaff(HttpServletRequest req) {
        User user = currentUser(req);
        if (user == null) {
            return false;
        }
        return Constants.ROLE_ADMIN.equals(user.getRole())
                || Constants.ROLE_TEACHER.equals(user.getRole());
    }

    protected void requireAdmin(HttpServletRequest req) {
        if (!isAdmin(req)) {
            throw new BizException("该操作仅限管理员执行");
        }
    }

    protected void requireStaff(HttpServletRequest req) {
        if (!isStaff(req)) {
            throw new BizException("该操作需要管理员或教师权限");
        }
    }

    protected String str(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    protected Long longParam(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        if (v == null || v.trim().isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(v.trim());
        } catch (NumberFormatException e) {
            throw new BizException("参数 " + name + " 格式不正确");
        }
    }

    protected int intParam(HttpServletRequest req, String name, int defaultValue) {
        String v = req.getParameter(name);
        if (v == null || v.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    protected String clientIp(HttpServletRequest req) {
        String ip = req.getHeader("X-Forwarded-For");
        if (ip != null && !ip.trim().isEmpty()) {
            int idx = ip.indexOf(',');
            return idx > 0 ? ip.substring(0, idx).trim() : ip.trim();
        }
        return req.getRemoteAddr();
    }

    /** 写操作日志 */
    protected void log(HttpServletRequest req, String module, String action, String detail) {
        try {
            User user = currentUser(req);
            OperationLog log = new OperationLog();
            log.setUserId(user == null ? null : user.getId());
            log.setRealName(user == null ? "匿名" : user.getRealName());
            log.setModule(module);
            log.setAction(action);
            log.setDetail(detail != null && detail.length() > 480 ? detail.substring(0, 480) : detail);
            log.setIp(clientIp(req));
            new LogDao().insert(log);
        } catch (Exception e) {
            LOG.log(Level.WARNING, "操作日志写入失败", e);
        }
    }
}
