package com.campus.lab.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/** 日期解析：兼容 datetime-local 控件与常见字符串格式 */
public final class DateUtil {

    private static final String[] PATTERNS = {
            "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm",
            "yyyy-MM-dd'T'HH:mm:ss", "yyyy-MM-dd'T'HH:mm", "yyyy-MM-dd"
    };

    private DateUtil() {
    }

    public static Date parse(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        String s = text.trim();
        for (String p : PATTERNS) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(p);
                sdf.setLenient(false);
                return sdf.parse(s);
            } catch (ParseException ignored) {
                // try next
            }
        }
        throw new BizException("日期格式不正确：" + s);
    }

    public static String format(Date date) {
        return format(date, "yyyy-MM-dd HH:mm");
    }

    public static String format(Date date, String pattern) {
        return date == null ? "" : new SimpleDateFormat(pattern).format(date);
    }

    /**
     * 逾期天数：按自然日计算，与 MySQL 的 DATEDIFF 保持一致；
     * 已过应还时间但不足一天按 1 天计。
     */
    public static int overdueDays(Date dueDate, Date returnDate) {
        if (dueDate == null || returnDate == null) {
            return 0;
        }
        if (returnDate.getTime() <= dueDate.getTime()) {
            return 0;
        }
        long dueDay = startOfDay(dueDate);
        long returnDay = startOfDay(returnDate);
        long days = (returnDay - dueDay) / (24L * 60 * 60 * 1000);
        return (int) Math.max(days, 1L);
    }

    private static long startOfDay(Date date) {
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }
}
