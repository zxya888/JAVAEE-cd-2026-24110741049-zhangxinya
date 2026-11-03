package com.campus.lab.entity;

import com.campus.lab.util.Constants;

import java.math.BigDecimal;
import java.util.Date;

/** 实验室设备台账 */
public class Device {

    private Long id;
    private String assetNo;
    private String name;
    private Long categoryId;
    private String model;
    private String location;
    private Integer totalQty;
    private Integer availableQty;
    private String status;
    private Date purchaseDate;
    private BigDecimal price;
    private String description;
    private Date createTime;
    private Date updateTime;
    /** 联表字段 */
    private String categoryName;

    public String getStatusText() {
        return Constants.deviceStatusText(status);
    }

    public String getStatusCss() {
        if (Constants.DEVICE_AVAILABLE.equals(status)) {
            return "badge-success";
        }
        if (Constants.DEVICE_MAINTENANCE.equals(status)) {
            return "badge-warn";
        }
        return "badge-muted";
    }

    /** 已借出数量 = 总量 - 可借量 */
    public int getBorrowedQty() {
        int total = totalQty == null ? 0 : totalQty;
        int available = availableQty == null ? 0 : availableQty;
        return Math.max(0, total - available);
    }

    public boolean isCanBorrow() {
        return Constants.DEVICE_AVAILABLE.equals(status)
                && availableQty != null && availableQty > 0;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAssetNo() {
        return assetNo;
    }

    public void setAssetNo(String assetNo) {
        this.assetNo = assetNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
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

    public Integer getTotalQty() {
        return totalQty;
    }

    public void setTotalQty(Integer totalQty) {
        this.totalQty = totalQty;
    }

    public Integer getAvailableQty() {
        return availableQty;
    }

    public void setAvailableQty(Integer availableQty) {
        this.availableQty = availableQty;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(Date purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
}
