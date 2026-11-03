package com.campus.lab.service;

import com.campus.lab.dao.NoticeDao;
import com.campus.lab.dao.UserDao;
import com.campus.lab.entity.Notice;
import com.campus.lab.entity.User;
import com.campus.lab.util.Constants;
import com.campus.lab.util.PageBean;

import java.util.List;

/**
 * 站内通知：审批结果、逾期提醒、到期预警。
 */
public class NoticeService {

    private final NoticeDao noticeDao = new NoticeDao();
    private final UserDao userDao = new UserDao();

    /**
     * 发送通知；dedup 为 true 时按 (类型 + 关联单据 + 接收人) 去重，避免定时任务重复提醒。
     */
    public void notify(Long userId, String title, String content, String type, Long relatedId, boolean dedup) {
        if (userId == null) {
            return;
        }
        if (dedup && relatedId != null && noticeDao.exists(type, relatedId, userId) > 0) {
            return;
        }
        Notice n = new Notice();
        n.setUserId(userId);
        n.setTitle(title);
        n.setContent(content);
        n.setType(type);
        n.setRelatedId(relatedId);
        n.setReadStatus(false);
        noticeDao.insert(n);
    }

    public void notifyAdmins(String title, String content, String type, Long relatedId) {
        List<User> admins = userDao.listAdmins();
        for (User admin : admins) {
            notify(admin.getId(), title, content, type, relatedId, false);
        }
    }

    public long unreadCount(Long userId) {
        return noticeDao.countUnread(userId);
    }

    public PageBean<Notice> page(Long userId, int pageNum) {
        PageBean<Notice> pb = new PageBean<Notice>(pageNum, Constants.PAGE_SIZE);
        long total = noticeDao.count(userId);
        pb.setTotal(total);
        if (total > 0 && pb.getOffset() >= total) {
            pb.setPageNum((int) pb.getTotalPages());
        }
        pb.setList(noticeDao.page(userId, pb.getOffset(), pb.getPageSize()));
        return pb;
    }

    public void markRead(Long id, Long userId) {
        noticeDao.markRead(id, userId);
    }

    public void markAllRead(Long userId) {
        noticeDao.markAllRead(userId);
    }
}
