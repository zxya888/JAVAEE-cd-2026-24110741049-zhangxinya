package com.campus.lab.dao;

import com.campus.lab.entity.Category;
import com.campus.lab.util.DaoSupport;

import java.util.List;

public class CategoryDao extends DaoSupport {

    public List<Category> listAll() {
        return queryList("SELECT c.*, (SELECT COUNT(*) FROM device d WHERE d.category_id = c.id) AS device_count "
                + "FROM device_category c ORDER BY c.id", Category.class);
    }

    public Category findById(Long id) {
        return queryOne("SELECT * FROM device_category WHERE id = ?", Category.class, id);
    }

    public Category findByName(String name) {
        return queryOne("SELECT * FROM device_category WHERE name = ?", Category.class, name);
    }

    public long insert(Category c) {
        return insert("INSERT INTO device_category (name, description) VALUES (?, ?)", c.getName(), c.getDescription());
    }

    public int update(Category c) {
        return execute("UPDATE device_category SET name = ?, description = ? WHERE id = ?",
                c.getName(), c.getDescription(), c.getId());
    }

    public int delete(Long id) {
        return execute("DELETE FROM device_category WHERE id = ?", id);
    }

    public long countDevices(Long categoryId) {
        return queryCount("SELECT COUNT(*) FROM device WHERE category_id = ?", categoryId);
    }
}
