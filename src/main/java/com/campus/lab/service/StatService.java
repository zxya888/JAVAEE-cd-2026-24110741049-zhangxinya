package com.campus.lab.service;

import com.campus.lab.dao.BorrowDao;
import com.campus.lab.dao.LogDao;
import com.campus.lab.dao.StatDao;
import com.campus.lab.entity.Borrow;
import com.campus.lab.entity.OperationLog;

import java.util.List;
import java.util.Map;

public class StatService {

    private final StatDao statDao = new StatDao();
    private final BorrowDao borrowDao = new BorrowDao();
    private final LogDao logDao = new LogDao();

    public Map<String, Object> overview() {
        return statDao.overview();
    }

    public Map<String, Object> myOverview(Long userId) {
        return statDao.myOverview(userId);
    }

    public List<Map<String, Object>> categoryRank() {
        return statDao.categoryRank();
    }

    public List<Borrow> recentBorrows(int limit) {
        return borrowDao.recent(limit);
    }

    public List<OperationLog> recentLogs(int limit) {
        return logDao.recent(limit);
    }
}
