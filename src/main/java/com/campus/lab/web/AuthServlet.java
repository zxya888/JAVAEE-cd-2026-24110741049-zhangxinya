package com.campus.lab.web;

import com.campus.lab.entity.User;
import com.campus.lab.service.UserService;
import com.campus.lab.util.BizException;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/** 登录、注册、退出 */
@WebServlet(urlPatterns = {"/login", "/register", "/logout"})
public class AuthServlet extends BaseServlet {

    private final UserService userService = new UserService();

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, String action) throws Exception {
        if ("logout".equals(action)) {
            doLogout(req, resp);
        } else if ("register".equals(action)) {
            doRegister(req, resp);
        } else {
            doLogin(req, resp);
        }
    }

    private void doLogin(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        if (!"POST".equalsIgnoreCase(req.getMethod())) {
            forward(req, resp, "login.jsp");
            return;
        }
        String username = str(req, "username");
        String password = req.getParameter("password");
        try {
            User user = userService.login(username, password);
            HttpSession session = req.getSession(true);
            session.setAttribute("loginUser", user);
            session.removeAttribute("flashMsg");
            session.removeAttribute("flashType");
            flash(req, "success", "欢迎回来，" + user.getRealName() + "（" + user.getRoleText() + "）");
            log(req, "认证", "登录系统", "账号：" + user.getUsername());
            redirect(req, resp, "/dashboard");
        } catch (BizException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("username", username);
            forward(req, resp, "login.jsp");
        }
    }

    private void doRegister(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        if (!"POST".equalsIgnoreCase(req.getMethod())) {
            forward(req, resp, "register.jsp");
            return;
        }
        String username = str(req, "username");
        String realName = str(req, "realName");
        String studentNo = str(req, "studentNo");
        String phone = str(req, "phone");
        String email = str(req, "email");
        try {
            userService.register(username, req.getParameter("password"), req.getParameter("confirmPassword"),
                    realName, studentNo, phone, email);
            flash(req, "success", "注册成功，请使用新账号登录");
            redirect(req, resp, "/login");
        } catch (BizException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("username", username);
            req.setAttribute("realName", realName);
            req.setAttribute("studentNo", studentNo);
            req.setAttribute("phone", phone);
            req.setAttribute("email", email);
            forward(req, resp, "register.jsp");
        }
    }

    private void doLogout(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        HttpSession newSession = req.getSession(true);
        newSession.setAttribute("flashType", "success");
        newSession.setAttribute("flashMsg", "您已安全退出系统");
        redirect(req, resp, "/login");
    }
}
