package com.campus.lab.listener;

import com.campus.lab.service.BorrowService;
import com.campus.lab.util.Constants;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import java.util.Date;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;

/**
 * 应用启动后开启后台逾期扫描线程：
 * 1. 到期未还 -> 标记 OVERDUE 并推送逾期提醒；
 * 2. 24 小时内到期 -> 推送到期预警。
 * 扫描结果通过 (类型 + 借用单 + 接收人) 去重，重复启动不会产生重复消息。
 */
public class OverdueReminderListener implements ServletContextListener {

    private ScheduledExecutorService scheduler;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        final ServletContext ctx = sce.getServletContext();
        scheduler = Executors.newSingleThreadScheduledExecutor(new ThreadFactory() {
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "lab-overdue-reminder");
                t.setDaemon(true);
                return t;
            }
        });
        scheduler.scheduleWithFixedDelay(new Runnable() {
            @Override
            public void run() {
                try {
                    int changed = new BorrowService().scanOverdue();
                    ctx.log("[逾期提醒] 扫描完成，新标记逾期 " + changed + " 条，时间 " + new Date());
                } catch (Throwable e) {
                    ctx.log("[逾期提醒] 扫描失败：" + e.getMessage(), e);
                }
            }
        }, 10, Constants.REMINDER_INTERVAL_SECONDS, TimeUnit.SECONDS);
        ctx.log("逾期提醒定时任务已启动，扫描间隔 " + Constants.REMINDER_INTERVAL_SECONDS + " 秒");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
    }
}
