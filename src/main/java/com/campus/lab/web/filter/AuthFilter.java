package com.campus.lab.web.filter;

import com.campus.lab.entity.User;
import com.campus.lab.service.NoticeService;
import com.campus.lab.util.Constants;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录与角色鉴权：
 * /admin/** 仅管理员；/manage/** 管理员或教师；其余页面登录后即可访问。
 */
public class AuthFilter implements Filter {

    private final NoticeService noticeService = new NoticeService();

    @Override
    public void init(FilterConfig filterConfig) {
        // nothing
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String context = req.getContextPath();
        String uri = req.getRequestURI().substring(context.length());

        if (isPublic(uri)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("loginUser");
        if (user == null) {
            session = req.getSession(true);
            session.setAttribute("flashType", "warning");
            session.setAttribute("flashMsg", "请先登录后再访问该页面");
            resp.sendRedirect(context + "/login");
            return;
        }

        if (uri.startsWith("/admin/") && !Constants.ROLE_ADMIN.equals(user.getRole())) {
            session.setAttribute("flashType", "danger");
            session.setAttribute("flashMsg", "无权访问管理员页面");
            resp.sendRedirect(context + "/dashboard");
            return;
        }
        if (uri.startsWith("/manage/") && !Constants.ROLE_ADMIN.equals(user.getRole())
                && !Constants.ROLE_TEACHER.equals(user.getRole())) {
            session.setAttribute("flashType", "danger");
            session.setAttribute("flashMsg", "借用管理仅限管理员或教师访问");
            resp.sendRedirect(context + "/dashboard");
            return;
        }

        try {
            req.setAttribute("unreadCount", noticeService.unreadCount(user.getId()));
        } catch (Exception e) {
            req.setAttribute("unreadCount", 0);
        }
        chain.doFilter(request, response);
    }

    private boolean isPublic(String uri) {
        return uri.isEmpty() || "/".equals(uri) || "/index.jsp".equals(uri)
                || "/login".equals(uri) || "/register".equals(uri)
                || "/favicon.ico".equals(uri) || uri.startsWith("/static/");
    }

    @Override
    public void destroy() {
        // nothing
    }
}
