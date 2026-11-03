package com.campus.lab.dao;

import com.campus.lab.entity.Borrow;
import com.campus.lab.util.Constants;
import com.campus.lab.util.DaoSupport;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class BorrowDao extends DaoSupport {

    private static final String BASE_SELECT =
            "SELECT b.*, d.name AS device_name, d.asset_no AS asset_no, d.model AS model, d.location AS location, "
                    + "c.name AS category_name, u.real_name AS real_name, u.username AS username, "
                    + "IFNULL(u.student_no, '') AS student_no, IFNULL(u.phone, '') AS phone, "
                    + "a.real_name AS approve_name "
                    + "FROM borrow_record b "
                    + "LEFT JOIN device d ON b.device_id = d.id "
                    + "LEFT JOIN device_category c ON d.category_id = c.id "
                    + "LEFT JOIN lab_user u ON b.user_id = u.id "
                    + "LEFT JOIN lab_user a ON b.approve_user_id = a.id ";

    public long count(String tab, String keyword, String status, Long userId, String dateFrom, String dateTo) {
        List<Object> params = new ArrayList<Object>();
        String where = buildWhere(tab, keyword, status, userId, dateFrom, dateTo, params);
        return queryCount("SELECT COUNT(*) FROM borrow_record b "
                + "LEFT JOIN device d ON b.device_id = d.id "
                + "LEFT JOIN lab_user u ON b.user_id = u.id" + where, params.toArray());
    }

    public List<Borrow> page(String tab, String keyword, String status, Long userId,
                             String dateFrom, String dateTo, int offset, int pageSize) {
        List<Object> params = new ArrayList<Object>();
        String where = buildWhere(tab, keyword, status, userId, dateFrom, dateTo, params);
        params.add(offset);
        params.add(pageSize);
        return queryList(BASE_SELECT + where + " ORDER BY b.id DESC LIMIT ?, ?", Borrow.class, params.toArray());
    }

    private String buildWhere(String tab, String keyword, String status, Long userId,
                              String dateFrom, String dateTo, List<Object> params) {
        StringBuilder sb = new StringBuilder(" WHERE 1 = 1");
        if ("pending".equals(tab)) {
            sb.append(" AND b.status = 'PENDING'");
        } else if ("overdue".equals(tab)) {
            sb.append(" AND b.status = 'OVERDUE'");
        } else if (status != null && !status.isEmpty()) {
            sb.append(" AND b.status = ?");
            params.add(status);
        }
        if (userId != null) {
            sb.append(" AND b.user_id = ?");
            params.add(userId);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            String like = "%" + keyword.trim() + "%";
            sb.append(" AND (b.borrow_no LIKE ? OR d.name LIKE ? OR u.real_name LIKE ? "
                    + "OR IFNULL(u.student_no, '') LIKE ?)");
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (dateFrom != null && !dateFrom.isEmpty()) {
            sb.append(" AND b.create_time >= ?");
            params.add(dateFrom + " 00:00:00");
        }
        if (dateTo != null && !dateTo.isEmpty()) {
            sb.append(" AND b.create_time <= ?");
            params.add(dateTo + " 23:59:59");
        }
        return sb.toString();
    }

    public Borrow findById(Long id) {
        return queryOne(BASE_SELECT + " WHERE b.id = ?", Borrow.class, id);
    }

    public long insert(Borrow b) {
        return insert("INSERT INTO borrow_record (borrow_no, user_id, device_id, quantity, purpose, due_date, "
                        + "status, create_time) VALUES (?, ?, ?, ?, ?, ?, ?, NOW())",
                b.getBorrowNo(), b.getUserId(), b.getDeviceId(), b.getQuantity(),
                b.getPurpose(), b.getDueDate(), b.getStatus());
    }

    public int approve(Long id, String status, Long approveUserId, String remark) {
        String sql = "UPDATE borrow_record SET status = ?, approve_user_id = ?, approve_time = NOW(), "
                + "approve_remark = ?";
        if (Constants.BORROW_APPROVED.equals(status)) {
            sql += ", borrow_date = NOW()";
        }
        sql += " WHERE id = ? AND status = 'PENDING'";
        return execute(sql, status, approveUserId, remark, id);
    }

    public int cancel(Long id, Long userId) {
        return execute("UPDATE borrow_record SET status = 'CANCELLED' WHERE id = ? AND user_id = ? "
                + "AND status = 'PENDING'", id, userId);
    }

    public int doReturn(Long id, int overdueDays, BigDecimal fine, boolean damaged,
                        int damageQty, String remark) {
        return execute("UPDATE borrow_record SET status = 'RETURNED', return_date = NOW(), overdue_days = ?, "
                        + "fine = ?, damaged = ?, damage_qty = ?, return_remark = ? "
                        + "WHERE id = ? AND status IN ('APPROVED', 'OVERDUE')",
                overdueDays, fine, damaged, damageQty, remark, id);
    }

    public List<Borrow> listShouldBeOverdue() {
        return queryList(BASE_SELECT + " WHERE b.status = 'APPROVED' AND b.due_date < NOW()", Borrow.class);
    }

    public List<Borrow> listDueSoon() {
        return queryList(BASE_SELECT + " WHERE b.status = 'APPROVED' AND b.due_date > NOW() "
                + "AND b.due_date <= DATE_ADD(NOW(), INTERVAL " + Constants.DUE_SOON_HOURS + " HOUR)",
                Borrow.class);
    }

    public int markOverdue(Long id) {
        return execute("UPDATE borrow_record SET status = 'OVERDUE' WHERE id = ? AND status = 'APPROVED'", id);
    }

    /** 刷新所有逾期单据的逾期天数与预估罚金（每天每台 1 元） */
    public int refreshOverdue() {
        return execute("UPDATE borrow_record SET "
                + "overdue_days = GREATEST(DATEDIFF(NOW(), due_date), 1), "
                + "fine = GREATEST(DATEDIFF(NOW(), due_date), 1) * quantity * 1.00 "
                + "WHERE status = 'OVERDUE'");
    }

    public long countActiveByUser(Long userId) {
        return queryCount("SELECT COUNT(*) FROM borrow_record WHERE user_id = ? "
                + "AND status IN ('PENDING', 'APPROVED', 'OVERDUE')", userId);
    }

    public long countOverdueByUser(Long userId) {
        return queryCount("SELECT COUNT(*) FROM borrow_record WHERE user_id = ? AND status = 'OVERDUE'", userId);
    }

    public long countByStatus(String status) {
        return queryCount("SELECT COUNT(*) FROM borrow_record WHERE status = ?", status);
    }

    public List<Borrow> recent(int limit) {
        return queryList(BASE_SELECT + " ORDER BY b.id DESC LIMIT ?", Borrow.class, limit);
    }
}
