package com.campus.lab.dao;

import com.campus.lab.entity.User;
import com.campus.lab.util.DaoSupport;

import java.util.ArrayList;
import java.util.List;

public class UserDao extends DaoSupport {

    public User findByUsername(String username) {
        return queryOne("SELECT * FROM lab_user WHERE username = ?", User.class, username);
    }

    public User findById(Long id) {
        return queryOne("SELECT * FROM lab_user WHERE id = ?", User.class, id);
    }

    public List<User> listAdmins() {
        return queryList("SELECT * FROM lab_user WHERE role = 'ADMIN' AND status = 1 ORDER BY id", User.class);
    }

    public long count(String keyword, String role) {
        List<Object> params = new ArrayList<Object>();
        String where = buildWhere(keyword, role, params);
        return queryCount("SELECT COUNT(*) FROM lab_user" + where, params.toArray());
    }

    public List<User> page(String keyword, String role, int offset, int pageSize) {
        List<Object> params = new ArrayList<Object>();
        String where = buildWhere(keyword, role, params);
        params.add(offset);
        params.add(pageSize);
        return queryList("SELECT * FROM lab_user" + where + " ORDER BY id DESC LIMIT ?, ?",
                User.class, params.toArray());
    }

    private String buildWhere(String keyword, String role, List<Object> params) {
        StringBuilder sb = new StringBuilder(" WHERE 1 = 1");
        if (keyword != null && !keyword.trim().isEmpty()) {
            String like = "%" + keyword.trim() + "%";
            sb.append(" AND (username LIKE ? OR real_name LIKE ? OR IFNULL(student_no, '') LIKE ?)");
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (role != null && !role.isEmpty()) {
            sb.append(" AND role = ?");
            params.add(role);
        }
        return sb.toString();
    }

    public long insert(User u) {
        return insert("INSERT INTO lab_user (username, password, real_name, role, student_no, phone, email, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                u.getUsername(), u.getPassword(), u.getRealName(), u.getRole(),
                u.getStudentNo(), u.getPhone(), u.getEmail(),
                u.getStatus() == null ? 1 : u.getStatus());
    }

    public int update(User u) {
        return execute("UPDATE lab_user SET real_name = ?, role = ?, student_no = ?, phone = ?, email = ? WHERE id = ?",
                u.getRealName(), u.getRole(), u.getStudentNo(), u.getPhone(), u.getEmail(), u.getId());
    }

    public int updateStatus(Long id, int status) {
        return execute("UPDATE lab_user SET status = ? WHERE id = ?", status, id);
    }

    public int updatePassword(Long id, String password) {
        return execute("UPDATE lab_user SET password = ? WHERE id = ?", password, id);
    }

    public int updateLastLogin(Long id) {
        return execute("UPDATE lab_user SET last_login_time = NOW() WHERE id = ?", id);
    }
}
