package com.campus.lab.web;

import com.campus.lab.entity.User;
import com.campus.lab.service.UserService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 用户管理（仅管理员） */
@WebServlet("/admin/user/*")
public class UserServlet extends BaseServlet {

    private final UserService userService = new UserService();

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, String action) throws Exception {
        if ("save".equals(action)) {
            save(req, resp);
        } else if ("status".equals(action)) {
            status(req, resp);
        } else if ("reset".equals(action)) {
            reset(req, resp);
        } else {
            list(req, resp);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        requireAdmin(req);
        String keyword = str(req, "keyword");
        String role = str(req, "role");
        int page = intParam(req, "page", 1);
        Long editId = longParam(req, "editId");
        req.setAttribute("pageBean", userService.page(keyword, role, page));
        req.setAttribute("keyword", keyword);
        req.setAttribute("role", role);
        if (editId != null) {
            req.setAttribute("editUser", userService.get(editId));
        }
        forward(req, resp, "user/list.jsp");
    }

    private void save(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        requireAdmin(req);
        Long id = longParam(req, "id");
        User form = new User();
        form.setId(id);
        form.setUsername(str(req, "username"));
        form.setRealName(str(req, "realName"));
        form.setRole(str(req, "role"));
        form.setStudentNo(str(req, "studentNo"));
        form.setPhone(str(req, "phone"));
        form.setEmail(str(req, "email"));
        userService.save(form, id == null, req.getParameter("password"));
        log(req, "用户管理", id == null ? "新增用户" : "编辑用户",
                form.getUsername() + " / " + form.getRealName());
        flash(req, "success", id == null ? "用户已新增，初始密码已生效" : "用户信息已更新");
        redirect(req, resp, "/admin/user/list");
    }

    private void status(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        requireAdmin(req);
        Long id = longParam(req, "id");
        int status = intParam(req, "status", 1);
        userService.updateStatus(id, status, currentUserId(req));
        log(req, "用户管理", status == 1 ? "启用用户" : "禁用用户", "用户ID " + id);
        flash(req, "success", status == 1 ? "账号已启用" : "账号已禁用");
        redirect(req, resp, "/admin/user/list");
    }

    private void reset(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        requireAdmin(req);
        Long id = longParam(req, "id");
        userService.resetPassword(id, req.getParameter("password"));
        log(req, "用户管理", "重置密码", "用户ID " + id);
        flash(req, "success", "密码已重置，请通知用户使用新密码登录");
        redirect(req, resp, "/admin/user/list");
    }
}
