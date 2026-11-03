package com.campus.lab.web;

import com.campus.lab.entity.User;
import com.campus.lab.service.BorrowService;
import com.campus.lab.service.StatService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 首页数据看板 */
@WebServlet("/dashboard")
public class DashboardServlet extends BaseServlet {

    private final StatService statService = new StatService();
    private final BorrowService borrowService = new BorrowService();

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, String action) throws Exception {
        User user = currentUser(req);
        req.setAttribute("stats", statService.overview());
        req.setAttribute("my", statService.myOverview(user.getId()));
        req.setAttribute("rank", statService.categoryRank());
        req.setAttribute("recentBorrows", statService.recentBorrows(8));
        if (isStaff(req)) {
            req.setAttribute("pendingPage", borrowService.pageAll("pending", null, null, null, null, 1));
            req.setAttribute("overduePage", borrowService.pageAll("overdue", null, null, null, null, 1));
            req.setAttribute("recentLogs", statService.recentLogs(6));
        }
        forward(req, resp, "dashboard.jsp");
    }
}
