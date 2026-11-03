package com.campus.lab.entity;

import com.campus.lab.util.Constants;

import java.math.BigDecimal;
import java.util.Date;

/** 借用单（含审批、归还、逾期信息，联表字段用于展示） */
public class Borrow {

    private Long id;
    private String borrowNo;
    private Long userId;
    private Long deviceId;
    private Integer quantity;
    private String purpose;
    private Date borrowDate;
    private Date dueDate;
    private Date returnDate;
    private String status;
    private Long approveUserId;
    private Date approveTime;
    private String approveRemark;
    private String returnRemark;
    private boolean damaged;
    private Integer damageQty;
    private Integer overdueDays;
    private BigDecimal fine;
    private Date createTime;

    /** 联表冗余字段 */
    private String deviceName;
    private String assetNo;
    private String model;
    private String location;
    private String categoryName;
    private String realName;
    private String username;
    private String studentNo;
    private String phone;
    private String approveName;

    public String getStatusText() {
        return Constants.borrowStatusText(status);
    }

    public String getStatusCss() {
        if (Constants.BORROW_PENDING.equals(status)) {
            return "badge-warn";
        }
        if (Constants.BORROW_APPROVED.equals(status)) {
            return "badge-info";
        }
        if (Constants.BORROW_OVERDUE.equals(status)) {
            return "badge-danger";
        }
        if (Constants.BORROW_RETURNED.equals(status)) {
            return "badge-success";
        }
        return "badge-muted";
    }

    public boolean isOverdueFlag() {
        return Constants.BORROW_OVERDUE.equals(status) || (overdueDays != null && overdueDays > 0);
    }

    public boolean isCanCancel() {
        return Constants.BORROW_PENDING.equals(status);
    }

    public boolean isCanReturn() {
        return Constants.BORROW_APPROVED.equals(status) || Constants.BORROW_OVERDUE.equals(status);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBorrowNo() {
        return borrowNo;
    }

    public void setBorrowNo(String borrowNo) {
        this.borrowNo = borrowNo;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public Date getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(Date borrowDate) {
        this.borrowDate = borrowDate;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public Date getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(Date returnDate) {
        this.returnDate = returnDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getApproveUserId() {
        return approveUserId;
    }

    public void setApproveUserId(Long approveUserId) {
        this.approveUserId = approveUserId;
    }

    public Date getApproveTime() {
        return approveTime;
    }

    public void setApproveTime(Date approveTime) {
        this.approveTime = approveTime;
    }

    public String getApproveRemark() {
        return approveRemark;
    }

    public void setApproveRemark(String approveRemark) {
        this.approveRemark = approveRemark;
    }

    public String getReturnRemark() {
        return returnRemark;
    }

    public void setReturnRemark(String returnRemark) {
        this.returnRemark = returnRemark;
    }

    public boolean isDamaged() {
        return damaged;
    }

    public void setDamaged(boolean damaged) {
        this.damaged = damaged;
    }

    public Integer getDamageQty() {
        return damageQty;
    }

    public void setDamageQty(Integer damageQty) {
        this.damageQty = damageQty;
    }

    public Integer getOverdueDays() {
        return overdueDays;
    }

    public void setOverdueDays(Integer overdueDays) {
        this.overdueDays = overdueDays;
    }

    public BigDecimal getFine() {
        return fine;
    }

    public void setFine(BigDecimal fine) {
        this.fine = fine;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getAssetNo() {
        return assetNo;
    }

    public void setAssetNo(String assetNo) {
        this.assetNo = assetNo;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getApproveName() {
        return approveName;
    }

    public void setApproveName(String approveName) {
        this.approveName = approveName;
    }
}
