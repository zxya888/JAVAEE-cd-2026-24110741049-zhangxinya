package com.campus.lab.dao;

import com.campus.lab.entity.Notice;
import com.campus.lab.util.DaoSupport;

import java.util.List;

public class NoticeDao extends DaoSupport {

    public long insert(Notice n) {
        return insert("INSERT INTO notice (user_id, title, content, type, related_id, read_status) "
                        + "VALUES (?, ?, ?, ?, ?, 0)",
                n.getUserId(), n.getTitle(), n.getContent(), n.getType(), n.getRelatedId());
    }

    public long countUnread(Long userId) {
        return queryCount("SELECT COUNT(*) FROM notice WHERE user_id = ? AND read_status = 0", userId);
    }

    public long count(Long userId) {
        return queryCount("SELECT COUNT(*) FROM notice WHERE user_id = ?", userId);
    }

    public List<Notice> page(Long userId, int offset, int pageSize) {
        return queryList("SELECT * FROM notice WHERE user_id = ? "
                + "ORDER BY read_status ASC, id DESC LIMIT ?, ?", Notice.class, userId, offset, pageSize);
    }

    public int markRead(Long id, Long userId) {
        return execute("UPDATE notice SET read_status = 1 WHERE id = ? AND user_id = ?", id, userId);
    }

    public int markAllRead(Long userId) {
        return execute("UPDATE notice SET read_status = 1 WHERE user_id = ? AND read_status = 0", userId);
    }

    public long exists(String type, Long relatedId, Long userId) {
        return queryCount("SELECT COUNT(*) FROM notice WHERE type = ? AND related_id = ? AND user_id = ?",
                type, relatedId, userId);
    }

    public Notice findById(Long id, Long userId) {
        return queryOne("SELECT * FROM notice WHERE id = ? AND user_id = ?", Notice.class, id, userId);
    }
}
