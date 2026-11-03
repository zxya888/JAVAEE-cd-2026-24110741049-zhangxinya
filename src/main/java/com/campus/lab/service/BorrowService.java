package com.campus.lab.service;

import com.campus.lab.dao.BorrowDao;
import com.campus.lab.dao.DeviceDao;
import com.campus.lab.dao.UserDao;
import com.campus.lab.entity.Borrow;
import com.campus.lab.entity.Device;
import com.campus.lab.entity.User;
import com.campus.lab.util.BizException;
import com.campus.lab.util.Constants;
import com.campus.lab.util.DBUtil;
import com.campus.lab.util.DateUtil;
import com.campus.lab.util.PageBean;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 借用核心业务：申请、审批、取消、归还、逾期扫描提醒。
 */
public class BorrowService {

    private final BorrowDao borrowDao = new BorrowDao();
    private final DeviceDao deviceDao = new DeviceDao();
    private final UserDao userDao = new UserDao();
    private final NoticeService noticeService = new NoticeService();

    /* ------------------------------ 申请与查询 ------------------------------ */

    public void apply(Long userId, Long deviceId, Integer quantity, String dueDateText, String purpose) {
        if (deviceId == null) {
            throw new BizException("请选择要借用的设备");
        }
        int qty = quantity == null ? 1 : quantity;
        if (qty < 1 || qty > Constants.MAX_QTY_PER_BORROW) {
            throw new BizException("单次借用数量应为 1 ~ " + Constants.MAX_QTY_PER_BORROW + " 台");
        }
        if (purpose == null || purpose.trim().isEmpty()) {
            throw new BizException("请填写借用用途，便于实验室审核");
        }
        Device device = deviceDao.findById(deviceId);
        if (device == null) {
            throw new BizException("设备不存在");
        }
        if (!Constants.DEVICE_AVAILABLE.equals(device.getStatus())) {
            throw new BizException("该设备当前" + device.getStatusText() + "，暂不可借用");
        }
        if (device.getAvailableQty() == null || device.getAvailableQty() < qty) {
            throw new BizException("设备可借数量不足，当前仅剩 " + (device.getAvailableQty() == null ? 0 : device.getAvailableQty()) + " 台");
        }
        Date dueDate = DateUtil.parse(dueDateText);
        if (dueDate == null) {
            throw new BizException("请选择预计归还时间");
        }
        Date now = new Date();
        if (!dueDate.after(now)) {
            throw new BizException("预计归还时间必须晚于当前时间");
        }
        if (dueDate.getTime() - now.getTime() > Constants.MAX_BORROW_DAYS * 86400000L) {
            throw new BizException("单次借用期限不能超过 " + Constants.MAX_BORROW_DAYS + " 天");
        }
        if (borrowDao.countOverdueByUser(userId) > 0) {
            throw new BizException("您存在逾期未归还的设备，请先归还后再申请");
        }
        if (borrowDao.countActiveByUser(userId) >= Constants.MAX_ACTIVE_BORROWS) {
            throw new BizException("同时未结清的借用单不能超过 " + Constants.MAX_ACTIVE_BORROWS + " 条");
        }

        Borrow b = new Borrow();
        b.setBorrowNo(generateBorrowNo());
        b.setUserId(userId);
        b.setDeviceId(deviceId);
        b.setQuantity(qty);
        b.setPurpose(purpose.trim());
        b.setDueDate(dueDate);
        b.setStatus(Constants.BORROW_PENDING);
        long id = borrowDao.insert(b);
        b.setId(id);

        User applicant = userDao.findById(userId);
        String who = applicant == null ? "用户" : applicant.getRealName();
        noticeService.notifyAdmins("新的借用申请",
                who + " 申请借用「" + device.getName() + "」×" + qty + "，用途：" + b.getPurpose()
                        + "，请及时审批。", Constants.NOTICE_APPLY, id);
    }

    public PageBean<Borrow> pageMine(Long userId, String status, int pageNum) {
        return pageAll(null, null, status, null, null, pageNum, userId);
    }

    public PageBean<Borrow> pageAll(String tab, String keyword, String status, String dateFrom,
                                    String dateTo, int pageNum) {
        return pageAll(tab, keyword, status, dateFrom, dateTo, pageNum, null);
    }

    private PageBean<Borrow> pageAll(String tab, String keyword, String status, String dateFrom,
                                     String dateTo, int pageNum, Long userId) {
        PageBean<Borrow> pb = new PageBean<Borrow>(pageNum, Constants.PAGE_SIZE);
        long total = borrowDao.count(tab, keyword, status, userId, dateFrom, dateTo);
        pb.setTotal(total);
        if (total > 0 && pb.getOffset() >= total) {
            pb.setPageNum((int) pb.getTotalPages());
        }
        pb.setList(borrowDao.page(tab, keyword, status, userId, dateFrom, dateTo,
                pb.getOffset(), pb.getPageSize()));
        return pb;
    }

    public Borrow get(Long id) {
        return borrowDao.findById(id);
    }

    public Borrow getForUser(Long id, Long userId) {
        Borrow b = borrowDao.findById(id);
        if (b == null) {
            throw new BizException("借用单不存在");
        }
        if (!b.getUserId().equals(userId)) {
            throw new BizException("无权查看该借用单");
        }
        return b;
    }

    /* ------------------------------ 取消 / 审批 ------------------------------ */

    public void cancel(Long borrowId, Long userId) {
        Borrow b = borrowDao.findById(borrowId);
        if (b == null || !b.getUserId().equals(userId)) {
            throw new BizException("借用单不存在");
        }
        if (borrowDao.cancel(borrowId, userId) == 0) {
            throw new BizException("只有待审批的申请可以取消");
        }
    }

    public void approve(Long borrowId, User operator, boolean pass, String remark) {
        try {
            DBUtil.begin();
            Borrow b = borrowDao.findById(borrowId);
            if (b == null) {
                throw new BizException("借用单不存在");
            }
            if (!Constants.BORROW_PENDING.equals(b.getStatus())) {
                throw new BizException("该申请已处理，请勿重复审批");
            }
            if (pass) {
                int updated = deviceDao.decreaseAvailable(b.getDeviceId(), b.getQuantity());
                if (updated == 0) {
                    throw new BizException("设备库存不足，无法通过审批，请驳回或先补充库存");
                }
            }
            String status = pass ? Constants.BORROW_APPROVED : Constants.BORROW_REJECTED;
            if (borrowDao.approve(borrowId, status, operator.getId(), remark) == 0) {
                throw new BizException("审批失败，请刷新后重试");
            }
            String title = pass ? "借用申请已通过" : "借用申请被驳回";
            String content;
            if (pass) {
                content = "您申请的「" + b.getDeviceName() + "」×" + b.getQuantity()
                        + " 已通过审批，请到 " + safe(b.getLocation()) + " 领取，并于 "
                        + DateUtil.format(b.getDueDate()) + " 前归还。";
            } else {
                content = "您申请的「" + b.getDeviceName() + "」×" + b.getQuantity() + " 未通过审批。"
                        + (remark == null || remark.trim().isEmpty() ? "如有疑问请联系实验室管理员。" : "原因：" + remark);
            }
            noticeService.notify(b.getUserId(), title, content,
                    pass ? Constants.NOTICE_APPROVE : Constants.NOTICE_REJECT, borrowId, false);
            DBUtil.commit();
        } catch (RuntimeException e) {
            DBUtil.rollback();
            throw e;
        } catch (Exception e) {
            DBUtil.rollback();
            throw new BizException("审批失败：" + e.getMessage(), e);
        } finally {
            DBUtil.end();
        }
    }

    /* ------------------------------ 归还 ------------------------------ */

    public void returnBack(Long borrowId, User operator, Integer damageQty, String returnRemark) {
        try {
            DBUtil.begin();
            Borrow b = borrowDao.findById(borrowId);
            if (b == null) {
                throw new BizException("借用单不存在");
            }
            if (!Constants.BORROW_APPROVED.equals(b.getStatus())
                    && !Constants.BORROW_OVERDUE.equals(b.getStatus())) {
                throw new BizException("当前借用单状态为「" + b.getStatusText() + "」，不可归还");
            }
            int damaged = damageQty == null ? 0 : damageQty;
            if (damaged < 0 || damaged > b.getQuantity()) {
                throw new BizException("损坏/丢失数量应在 0 ~ " + b.getQuantity() + " 之间");
            }
            int goodQty = b.getQuantity() - damaged;
            Date now = new Date();
            int overdueDays = DateUtil.overdueDays(b.getDueDate(), now);
            BigDecimal fine = Constants.FINE_PER_DAY.multiply(new BigDecimal(overdueDays * b.getQuantity()));
            int updated = borrowDao.doReturn(borrowId, overdueDays, fine, damaged > 0, damaged, returnRemark);
            if (updated == 0) {
                throw new BizException("归还失败，请刷新后重试");
            }
            deviceDao.restoreAvailable(b.getDeviceId(), goodQty, damaged);

            StringBuilder content = new StringBuilder();
            content.append("「").append(b.getDeviceName()).append("」×").append(b.getQuantity())
                    .append(" 已完成归还。");
            if (overdueDays > 0) {
                content.append("本次逾期 ").append(overdueDays).append(" 天，产生罚金 ")
                        .append(fine.setScale(2, BigDecimal.ROUND_HALF_UP)).append(" 元。");
            }
            if (damaged > 0) {
                content.append("其中 ").append(damaged).append(" 台损坏或丢失，已从设备台账中扣减，请按学校规定赔偿。");
            }
            noticeService.notify(b.getUserId(), "设备归还完成", content.toString(),
                    Constants.NOTICE_RETURN, borrowId, false);
            DBUtil.commit();
        } catch (RuntimeException e) {
            DBUtil.rollback();
            throw e;
        } catch (Exception e) {
            DBUtil.rollback();
            throw new BizException("归还失败：" + e.getMessage(), e);
        } finally {
            DBUtil.end();
        }
    }

    /* ------------------------------ 逾期扫描 ------------------------------ */

    /**
     * 定时任务入口：把到期未还的单据置为逾期并推送提醒，同时对即将到期的单据发送预警。
     *
     * @return 本次新标记为逾期的单据数量
     */
    public int scanOverdue() {
        int changed = 0;
        try {
            DBUtil.begin();
            List<Borrow> overdueList = borrowDao.listShouldBeOverdue();
            for (Borrow b : overdueList) {
                if (borrowDao.markOverdue(b.getId()) == 0) {
                    continue;
                }
                changed++;
                int days = DateUtil.overdueDays(b.getDueDate(), new Date());
                String base = "「" + b.getDeviceName() + "」×" + b.getQuantity();
                noticeService.notify(b.getUserId(), "设备逾期未还提醒",
                        "您的借用单 " + b.getBorrowNo() + " " + base + " 已超过应还时间 "
                                + DateUtil.format(b.getDueDate()) + "，当前逾期 " + Math.max(days, 1)
                                + " 天。请尽快归还，逾期将按每天每台 "
                                + Constants.FINE_PER_DAY.setScale(2, BigDecimal.ROUND_HALF_UP)
                                + " 元计收罚金。",
                        Constants.NOTICE_OVERDUE, b.getId(), true);
                noticeService.notifyAdmins("逾期设备待处理",
                        "借用单 " + b.getBorrowNo() + "（" + safe(b.getRealName()) + " / " + base
                                + "）已逾期 " + Math.max(days, 1) + " 天，请跟进催还。",
                        Constants.NOTICE_OVERDUE, b.getId());
            }

            List<Borrow> dueSoonList = borrowDao.listDueSoon();
            for (Borrow b : dueSoonList) {
                noticeService.notify(b.getUserId(), "设备即将到期提醒",
                        "您的借用单 " + b.getBorrowNo() + " 「" + b.getDeviceName() + "」应于 "
                                + DateUtil.format(b.getDueDate()) + " 归还，请合理安排实验进度。",
                        Constants.NOTICE_DUE_SOON, b.getId(), true);
            }
            // 逾期天数与预估罚金按当前时间刷新，便于逾期清单展示
            borrowDao.refreshOverdue();
            DBUtil.commit();
        } catch (RuntimeException e) {
            DBUtil.rollback();
            throw e;
        } catch (Exception e) {
            DBUtil.rollback();
            throw new BizException("逾期扫描失败：" + e.getMessage(), e);
        } finally {
            DBUtil.end();
        }
        return changed;
    }

    private String generateBorrowNo() {
        return "JY" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date())
                + String.format("%03d", ThreadLocalRandom.current().nextInt(1000));
    }

    private String safe(String s) {
        return s == null || s.trim().isEmpty() ? "实验室" : s;
    }
}
