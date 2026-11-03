package com.campus.lab.entity;

import com.campus.lab.util.Constants;

import java.util.Date;

/** 站内通知 / 逾期提醒 */
public class Notice {

    private Long id;
    private Long userId;
    private String title;
    private String content;
    private String type;
    private Long relatedId;
    private boolean readStatus;
    private Date createTime;

    public String getTypeText() {
        return Constants.noticeTypeText(type);
    }

    public String getTypeCss() {
        if (Constants.NOTICE_OVERDUE.equals(type)) {
            return "badge-danger";
        }
        if (Constants.NOTICE_DUE_SOON.equals(type)) {
            return "badge-warn";
        }
        if (Constants.NOTICE_APPROVE.equals(type) || Constants.NOTICE_RETURN.equals(type)) {
            return "badge-success";
        }
        if (Constants.NOTICE_APPLY.equals(type)) {
            return "badge-info";
        }
        return "badge-muted";
    }

    public boolean isUrgent() {
        return Constants.NOTICE_OVERDUE.equals(type) || Constants.NOTICE_DUE_SOON.equals(type);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getRelatedId() {
        return relatedId;
    }

    public void setRelatedId(Long relatedId) {
        this.relatedId = relatedId;
    }

    public boolean isReadStatus() {
        return readStatus;
    }

    public void setReadStatus(boolean readStatus) {
        this.readStatus = readStatus;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
