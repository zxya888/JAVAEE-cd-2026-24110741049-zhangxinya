package com.campus.lab.util;

import java.math.BigDecimal;

/** 系统常量与业务规则配置 */
public final class Constants {

    private Constants() {
    }

    public static final int PAGE_SIZE = 10;

    /** 单次最长借用天数 */
    public static final int MAX_BORROW_DAYS = 30;
    /** 单次最多借用数量 */
    public static final int MAX_QTY_PER_BORROW = 3;
    /** 每人最多未结清单据 */
    public static final int MAX_ACTIVE_BORROWS = 3;
    /** 逾期罚金：每天每台（元） */
    public static final BigDecimal FINE_PER_DAY = new BigDecimal("1.00");
    /** 到期前提醒的提前小时数 */
    public static final int DUE_SOON_HOURS = 24;
    /** 逾期扫描周期（秒），Listener 启动时 10 秒后首次执行 */
    public static final long REMINDER_INTERVAL_SECONDS = 1800;

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_TEACHER = "TEACHER";
    public static final String ROLE_STUDENT = "STUDENT";

    public static final String DEVICE_AVAILABLE = "AVAILABLE";
    public static final String DEVICE_MAINTENANCE = "MAINTENANCE";
    public static final String DEVICE_SCRAPPED = "SCRAPPED";

    public static final String BORROW_PENDING = "PENDING";
    public static final String BORROW_APPROVED = "APPROVED";
    public static final String BORROW_REJECTED = "REJECTED";
    public static final String BORROW_CANCELLED = "CANCELLED";
    public static final String BORROW_OVERDUE = "OVERDUE";
    public static final String BORROW_RETURNED = "RETURNED";

    public static final String NOTICE_SYSTEM = "SYSTEM";
    public static final String NOTICE_APPLY = "APPLY";
    public static final String NOTICE_APPROVE = "APPROVE";
    public static final String NOTICE_REJECT = "REJECT";
    public static final String NOTICE_OVERDUE = "OVERDUE";
    public static final String NOTICE_DUE_SOON = "DUE_SOON";
    public static final String NOTICE_RETURN = "RETURN";

    public static String roleText(String role) {
        if (ROLE_ADMIN.equals(role)) {
            return "管理员";
        }
        if (ROLE_TEACHER.equals(role)) {
            return "教师";
        }
        return "学生";
    }

    public static String userStatusText(Integer status) {
        return status != null && status == 1 ? "启用" : "已禁用";
    }

    public static String deviceStatusText(String status) {
        if (DEVICE_MAINTENANCE.equals(status)) {
            return "维修中";
        }
        if (DEVICE_SCRAPPED.equals(status)) {
            return "已报废";
        }
        return "可借用";
    }

    public static String borrowStatusText(String status) {
        if (BORROW_PENDING.equals(status)) {
            return "待审批";
        }
        if (BORROW_APPROVED.equals(status)) {
            return "借出中";
        }
        if (BORROW_REJECTED.equals(status)) {
            return "已驳回";
        }
        if (BORROW_CANCELLED.equals(status)) {
            return "已取消";
        }
        if (BORROW_OVERDUE.equals(status)) {
            return "逾期未还";
        }
        if (BORROW_RETURNED.equals(status)) {
            return "已归还";
        }
        return status == null ? "" : status;
    }

    public static String noticeTypeText(String type) {
        if (NOTICE_OVERDUE.equals(type)) {
            return "逾期提醒";
        }
        if (NOTICE_DUE_SOON.equals(type)) {
            return "到期预警";
        }
        if (NOTICE_APPLY.equals(type)) {
            return "借用申请";
        }
        if (NOTICE_APPROVE.equals(type)) {
            return "审批通过";
        }
        if (NOTICE_REJECT.equals(type)) {
            return "审批驳回";
        }
        if (NOTICE_RETURN.equals(type)) {
            return "归还通知";
        }
        return "系统消息";
    }
}
