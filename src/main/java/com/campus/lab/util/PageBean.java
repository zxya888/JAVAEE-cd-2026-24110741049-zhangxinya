package com.campus.lab.util;

import java.util.ArrayList;
import java.util.List;

/** 通用分页对象 */
public class PageBean<T> {

    private int pageNum = 1;
    private int pageSize = Constants.PAGE_SIZE;
    private long total;
    private List<T> list = new ArrayList<T>();

    public PageBean() {
    }

    public PageBean(int pageNum, int pageSize) {
        this.pageNum = pageNum < 1 ? 1 : pageNum;
        this.pageSize = pageSize < 1 ? Constants.PAGE_SIZE : pageSize;
    }

    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }

    public long getTotalPages() {
        if (total <= 0) {
            return 1;
        }
        long pages = total / pageSize;
        return total % pageSize == 0 ? pages : pages + 1;
    }

    public boolean isHasPrev() {
        return pageNum > 1;
    }

    public boolean isHasNext() {
        return pageNum < getTotalPages();
    }

    public long getStartRow() {
        return total == 0 ? 0 : getOffset() + 1L;
    }

    public long getEndRow() {
        return Math.min((long) getOffset() + pageSize, total);
    }

    public int getPageNum() {
        return pageNum;
    }

    public void setPageNum(int pageNum) {
        this.pageNum = pageNum < 1 ? 1 : pageNum;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize < 1 ? Constants.PAGE_SIZE : pageSize;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list == null ? new ArrayList<T>() : list;
    }
}
