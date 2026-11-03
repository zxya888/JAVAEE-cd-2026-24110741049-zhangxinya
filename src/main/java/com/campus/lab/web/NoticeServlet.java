package com.campus.lab.web;

import com.campus.lab.service.NoticeService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 站内消息：列表、标记已读 */
@WebServlet("/notice/*")
public class NoticeServlet extends BaseServlet {

    private final NoticeService noticeService = new NoticeService();

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, String action) throws Exception {
        if ("read".equals(action)) {
            read(req, resp);
        } else if ("readAll".equals(action)) {
            readAll(req, resp);
        } else {
            list(req, resp);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        int page = intParam(req, "page", 1);
        req.setAttribute("pageBean", noticeService.page(currentUserId(req), page));
        forward(req, resp, "notice/list.jsp");
    }

    private void read(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        Long id = longParam(req, "id");
        if (id != null) {
            noticeService.markRead(id, currentUserId(req));
        }
        redirect(req, resp, "/notice/list");
    }

    private void readAll(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        noticeService.markAllRead(currentUserId(req));
        flash(req, "success", "全部消息已标记为已读");
        redirect(req, resp, "/notice/list");
    }
}
