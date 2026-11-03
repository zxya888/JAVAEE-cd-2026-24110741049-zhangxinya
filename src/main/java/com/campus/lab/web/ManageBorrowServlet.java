package com.campus.lab.web;

import com.campus.lab.entity.Borrow;
import com.campus.lab.service.BorrowService;
import com.campus.lab.util.BizException;
import com.campus.lab.util.Constants;
import com.campus.lab.util.DateUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.Date;

/** 借用管理：待审批、全部记录、逾期清单、审批、归还登记 */
@WebServlet("/manage/borrow/*")
public class ManageBorrowServlet extends BaseServlet {

    private final BorrowService borrowService = new BorrowService();

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, String action) throws Exception {
        if ("approve".equals(action)) {
            approve(req, resp);
        } else if ("return".equals(action)) {
            returnDevice(req, resp);
        } else {
            list(req, resp);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        requireStaff(req);
        String tab = str(req, "tab");
        if (tab.isEmpty()) {
            tab = "pending";
        }
        String keyword = str(req, "keyword");
        String status = str(req, "status");
        String dateFrom = str(req, "dateFrom");
        String dateTo = str(req, "dateTo");
        int page = intParam(req, "page", 1);
        req.setAttribute("pageBean", borrowService.pageAll(tab, keyword, status, dateFrom, dateTo, page));
        req.setAttribute("tab", tab);
        req.setAttribute("keyword", keyword);
        req.setAttribute("status", status);
        req.setAttribute("dateFrom", dateFrom);
        req.setAttribute("dateTo", dateTo);
        forward(req, resp, "manage/borrow/list.jsp");
    }

    private void approve(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        requireStaff(req);
        Long id = longParam(req, "id");
        boolean pass = "1".equals(str(req, "pass"));
        String remark = str(req, "remark");
        Borrow borrow = id == null ? null : borrowService.get(id);
        if (borrow == null) {
            throw new BizException("借用单不存在");
        }
        borrowService.approve(id, currentUser(req), pass, remark);
        log(req, "借用管理", pass ? "审批通过" : "审批驳回",
                borrow.getBorrowNo() + " / " + borrow.getDeviceName());
        flash(req, "success", pass ? "已通过该借用申请，设备库存已扣减" : "已驳回该借用申请");
        redirect(req, resp, "/manage/borrow/list?tab=pending");
    }

    private void returnDevice(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        requireStaff(req);
        Long id = longParam(req, "id");
        if (id == null) {
            throw new BizException("缺少借用单编号");
        }
        Borrow borrow = borrowService.get(id);
        if (borrow == null) {
            throw new BizException("借用单不存在");
        }
        if (!"POST".equalsIgnoreCase(req.getMethod())) {
            if (!borrow.isCanReturn()) {
                throw new BizException("当前借用单状态为「" + borrow.getStatusText() + "」，无需归还");
            }
            Date now = new Date();
            int overdueDays = DateUtil.overdueDays(borrow.getDueDate(), now);
            req.setAttribute("borrow", borrow);
            req.setAttribute("now", now);
            req.setAttribute("overdueDays", overdueDays);
            req.setAttribute("estimatedFine", Constants.FINE_PER_DAY
                    .multiply(new BigDecimal(overdueDays * borrow.getQuantity())));
            forward(req, resp, "manage/borrow/return.jsp");
            return;
        }
        int damageQty = intParam(req, "damageQty", 0);
        String remark = str(req, "returnRemark");
        borrowService.returnBack(id, currentUser(req), damageQty, remark);
        log(req, "借用管理", "归还登记",
                borrow.getBorrowNo() + " / " + borrow.getDeviceName() + " / 损坏 " + damageQty + " 台");
        flash(req, "success", "归还登记完成，库存已回补");
        redirect(req, resp, "/manage/borrow/list?tab=all");
    }
}
