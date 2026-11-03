package com.campus.lab.dao;

import com.campus.lab.util.DaoSupport;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StatDao extends DaoSupport {

    /** 全局看板统计 */
    public Map<String, Object> overview() {
        String sql = "SELECT "
                + "(SELECT CAST(IFNULL(SUM(total_qty), 0) AS SIGNED) FROM device) AS deviceTotal, "
                + "(SELECT CAST(IFNULL(SUM(available_qty), 0) AS SIGNED) FROM device WHERE status = 'AVAILABLE') AS deviceAvailable, "
                + "(SELECT COUNT(*) FROM device) AS deviceKinds, "
                + "(SELECT COUNT(*) FROM borrow_record WHERE status IN ('APPROVED', 'OVERDUE')) AS borrowingCount, "
                + "(SELECT COUNT(*) FROM borrow_record WHERE status = 'OVERDUE') AS overdueCount, "
                + "(SELECT COUNT(*) FROM borrow_record WHERE status = 'PENDING') AS pendingCount, "
                + "(SELECT COUNT(*) FROM borrow_record WHERE DATE(create_time) = CURDATE()) AS todayApply, "
                + "(SELECT COUNT(*) FROM lab_user WHERE status = 1) AS userCount, "
                + "(SELECT COUNT(*) FROM device_category) AS categoryCount, "
                + "(SELECT IFNULL(SUM(fine), 0) FROM borrow_record) AS totalFine, "
                + "(SELECT IFNULL(SUM(fine), 0) FROM borrow_record WHERE DATE_FORMAT(return_date, '%Y-%m') "
                + "= DATE_FORMAT(CURDATE(), '%Y-%m')) AS monthFine";
        return queryMap(sql);
    }

    /** 当前登录用户的个人看板 */
    public Map<String, Object> myOverview(Long userId) {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM borrow_record WHERE user_id = ? AND status IN ('APPROVED', 'OVERDUE')) AS myBorrowing, "
                + "(SELECT COUNT(*) FROM borrow_record WHERE user_id = ? AND status = 'OVERDUE') AS myOverdue, "
                + "(SELECT COUNT(*) FROM borrow_record WHERE user_id = ? AND status = 'PENDING') AS myPending, "
                + "(SELECT COUNT(*) FROM borrow_record WHERE user_id = ?) AS myTotal, "
                + "(SELECT IFNULL(SUM(fine), 0) FROM borrow_record WHERE user_id = ?) AS myFine, "
                + "(SELECT COUNT(*) FROM notice WHERE user_id = ? AND read_status = 0) AS myUnread";
        return queryMap(sql, userId, userId, userId, userId, userId, userId);
    }

    /** 分类借用热度排行 */
    public List<Map<String, Object>> categoryRank() {
        String sql = "SELECT c.name AS name, COUNT(b.id) AS cnt "
                + "FROM device_category c "
                + "LEFT JOIN device d ON d.category_id = c.id "
                + "LEFT JOIN borrow_record b ON b.device_id = d.id "
                + "AND b.status IN ('APPROVED', 'OVERDUE', 'RETURNED') "
                + "GROUP BY c.id, c.name ORDER BY cnt DESC, c.id LIMIT 6";
        List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>(queryMaps(sql));
        long max = 0;
        for (Map<String, Object> row : rows) {
            Object v = row.get("cnt");
            long cnt = v == null ? 0 : Long.parseLong(v.toString());
            max = Math.max(max, cnt);
        }
        for (Map<String, Object> row : rows) {
            Object v = row.get("cnt");
            long cnt = v == null ? 0 : Long.parseLong(v.toString());
            row.put("percent", max == 0 ? 0 : Math.round(cnt * 100.0 / max));
        }
        return rows;
    }
}
