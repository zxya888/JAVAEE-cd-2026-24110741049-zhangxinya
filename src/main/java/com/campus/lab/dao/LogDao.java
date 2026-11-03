package com.campus.lab.dao;

import com.campus.lab.entity.OperationLog;
import com.campus.lab.util.DaoSupport;

import java.util.List;

public class LogDao extends DaoSupport {

    public long insert(OperationLog log) {
        return insert("INSERT INTO operation_log (user_id, real_name, module, action, detail, ip) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                log.getUserId(), log.getRealName(), log.getModule(), log.getAction(),
                log.getDetail(), log.getIp());
    }

    public List<OperationLog> recent(int limit) {
        return queryList("SELECT * FROM operation_log ORDER BY id DESC LIMIT ?", OperationLog.class, limit);
    }

    public long count() {
        return queryCount("SELECT COUNT(*) FROM operation_log");
    }
}
