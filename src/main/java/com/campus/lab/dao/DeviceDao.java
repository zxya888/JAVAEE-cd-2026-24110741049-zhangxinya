package com.campus.lab.dao;

import com.campus.lab.entity.Device;
import com.campus.lab.util.DaoSupport;

import java.util.ArrayList;
import java.util.List;

public class DeviceDao extends DaoSupport {

    private static final String BASE_SELECT =
            "SELECT d.*, c.name AS category_name FROM device d LEFT JOIN device_category c ON d.category_id = c.id";

    public long count(String keyword, Long categoryId, String status) {
        List<Object> params = new ArrayList<Object>();
        String where = buildWhere(keyword, categoryId, status, params);
        return queryCount("SELECT COUNT(*) FROM device d" + where, params.toArray());
    }

    public List<Device> page(String keyword, Long categoryId, String status, int offset, int pageSize) {
        List<Object> params = new ArrayList<Object>();
        String where = buildWhere(keyword, categoryId, status, params);
        params.add(offset);
        params.add(pageSize);
        return queryList(BASE_SELECT + where + " ORDER BY d.id DESC LIMIT ?, ?", Device.class, params.toArray());
    }

    private String buildWhere(String keyword, Long categoryId, String status, List<Object> params) {
        StringBuilder sb = new StringBuilder(" WHERE 1 = 1");
        if (keyword != null && !keyword.trim().isEmpty()) {
            String like = "%" + keyword.trim() + "%";
            sb.append(" AND (d.name LIKE ? OR d.asset_no LIKE ? OR IFNULL(d.model, '') LIKE ?)");
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (categoryId != null && categoryId > 0) {
            sb.append(" AND d.category_id = ?");
            params.add(categoryId);
        }
        if (status != null && !status.isEmpty()) {
            sb.append(" AND d.status = ?");
            params.add(status);
        }
        return sb.toString();
    }

    public Device findById(Long id) {
        return queryOne(BASE_SELECT + " WHERE d.id = ?", Device.class, id);
    }

    public Device findByAssetNo(String assetNo) {
        return queryOne("SELECT * FROM device WHERE asset_no = ?", Device.class, assetNo);
    }

    public List<Device> listAvailable() {
        return queryList(BASE_SELECT + " WHERE d.status = 'AVAILABLE' AND d.available_qty > 0 ORDER BY d.name",
                Device.class);
    }

    public long insert(Device d) {
        return insert("INSERT INTO device (asset_no, name, category_id, model, location, total_qty, available_qty, "
                        + "status, purchase_date, price, description) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                d.getAssetNo(), d.getName(), d.getCategoryId(), d.getModel(), d.getLocation(),
                d.getTotalQty(), d.getAvailableQty(), d.getStatus(), d.getPurchaseDate(), d.getPrice(),
                d.getDescription());
    }

    public int update(Device d) {
        return execute("UPDATE device SET asset_no = ?, name = ?, category_id = ?, model = ?, location = ?, "
                        + "total_qty = ?, available_qty = ?, purchase_date = ?, price = ?, description = ? WHERE id = ?",
                d.getAssetNo(), d.getName(), d.getCategoryId(), d.getModel(), d.getLocation(),
                d.getTotalQty(), d.getAvailableQty(), d.getPurchaseDate(), d.getPrice(), d.getDescription(),
                d.getId());
    }

    public int delete(Long id) {
        return execute("DELETE FROM device WHERE id = ?", id);
    }

    public int changeStatus(Long id, String status) {
        return execute("UPDATE device SET status = ? WHERE id = ?", status, id);
    }

    /** 借出扣减库存：条件更新保证并发下不会超借 */
    public int decreaseAvailable(Long id, int qty) {
        return execute("UPDATE device SET available_qty = available_qty - ? WHERE id = ? AND available_qty >= ?",
                qty, id, qty);
    }

    /** 归还回补：总量扣除损坏数量，可借数量回补完好数量 */
    public int restoreAvailable(Long id, int goodQty, int damageQty) {
        return execute("UPDATE device SET total_qty = total_qty - ?, available_qty = available_qty + ? WHERE id = ?",
                damageQty, goodQty, id);
    }

    public long countBorrowing(Long deviceId) {
        return queryCount("SELECT COUNT(*) FROM borrow_record WHERE device_id = ? "
                + "AND status IN ('PENDING', 'APPROVED', 'OVERDUE')", deviceId);
    }
}
