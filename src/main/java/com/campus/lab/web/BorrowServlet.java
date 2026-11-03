package com.campus.lab.web;

import com.campus.lab.entity.Borrow;
import com.campus.lab.service.BorrowService;
import com.campus.lab.service.DeviceService;
import com.campus.lab.util.BizException;
import com.campus.lab.util.DateUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Date;

/** 我的借用：申请、列表、详情、取消 */
@WebServlet("/borrow/*")
public class BorrowServlet extends BaseServlet {

    private final BorrowService borrowService = new BorrowService();
    private final DeviceService deviceService = new DeviceService();

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, String action) throws Exception {
        if ("apply".equals(action)) {
            apply(req, resp);
        } else if ("detail".equals(action)) {
            detail(req, resp);
        } else if ("cancel".equals(action)) {
            cancel(req, resp);
        } else {
            my(req, resp);
        }
    }

    private void apply(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        Long deviceId = longParam(req, "deviceId");
        if (!"POST".equalsIgnoreCase(req.getMethod())) {
            showApplyForm(req, resp, deviceId);
            return;
        }
        try {
            borrowService.apply(currentUserId(req), deviceId, intParam(req, "quantity", 1),
                    str(req, "dueDate"), str(req, "purpose"));
            flash(req, "success", "借用申请已提交，请等待实验室审批");
            redirect(req, resp, "/borrow/my");
        } catch (BizException e) {
            req.setAttribute("error", e.getMessage());
            showApplyForm(req, resp, deviceId);
        }
    }

    private void showApplyForm(HttpServletRequest req, HttpServletResponse resp, Long deviceId) throws Exception {
        req.setAttribute("devices", deviceService.listAvailable());
        req.setAttribute("selectedDeviceId", deviceId);
        if (req.getAttribute("quantity") == null) {
            req.setAttribute("quantity", intParam(req, "quantity", 1));
        }
        String dueDateValue = str(req, "dueDate");
        if (dueDateValue.isEmpty()) {
            dueDateValue = DateUtil.format(new Date(System.currentTimeMillis() + 7L * 24 * 3600 * 1000),
                    "yyyy-MM-dd'T'HH:mm");
        }
        req.setAttribute("dueDateValue", dueDateValue);
        req.setAttribute("purposeValue", str(req, "purpose"));
        forward(req, resp, "borrow/apply.jsp");
    }

    private void my(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String status = str(req, "status");
        int page = intParam(req, "page", 1);
        req.setAttribute("pageBean", borrowService.pageMine(currentUserId(req), status, page));
        req.setAttribute("status", status);
        forward(req, resp, "borrow/my.jsp");
    }

    private void detail(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        Long id = longParam(req, "id");
        if (id == null) {
            throw new BizException("缺少借用单编号");
        }
        Borrow borrow = isStaff(req) ? borrowService.get(id)
                : borrowService.getForUser(id, currentUserId(req));
        if (borrow == null) {
            throw new BizException("借用单不存在");
        }
        req.setAttribute("borrow", borrow);
        req.setAttribute("manageMode", isStaff(req));
        forward(req, resp, "borrow/detail.jsp");
    }

    private void cancel(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        Long id = longParam(req, "id");
        borrowService.cancel(id, currentUserId(req));
        log(req, "我的借用", "取消申请", "借用单ID " + id);
        flash(req, "success", "申请已取消");
        redirect(req, resp, "/borrow/my");
    }
}
