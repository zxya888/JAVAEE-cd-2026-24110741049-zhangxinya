package com.campus.lab.util;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * 结果集到 POJO 的反射映射，支持下划线列名与驼峰字段名、父类字段。
 */
public final class RowMapper {

    private RowMapper() {
    }

    public static <T> T map(ResultSet rs, Class<T> type) throws Exception {
        T obj = type.getDeclaredConstructor().newInstance();
        ResultSetMetaData md = rs.getMetaData();
        for (int i = 1; i <= md.getColumnCount(); i++) {
            Object value = rs.getObject(i);
            if (value == null) {
                continue;
            }
            Field field = findField(type, toCamel(md.getColumnLabel(i)));
            if (field == null) {
                continue;
            }
            Object converted = convert(value, field.getType());
            if (converted != null) {
                field.setAccessible(true);
                field.set(obj, converted);
            }
        }
        return obj;
    }

    private static Field findField(Class<?> type, String name) {
        Class<?> c = type;
        while (c != null && c != Object.class) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                c = c.getSuperclass();
            }
        }
        return null;
    }

    private static String toCamel(String column) {
        if (column == null || column.isEmpty()) {
            return column;
        }
        if (!column.contains("_")) {
            return Character.toLowerCase(column.charAt(0)) + column.substring(1);
        }
        StringBuilder sb = new StringBuilder();
        boolean upper = false;
        for (char ch : column.toCharArray()) {
            if (ch == '_') {
                upper = true;
                continue;
            }
            sb.append(upper ? Character.toUpperCase(ch) : Character.toLowerCase(ch));
            upper = false;
        }
        return sb.toString();
    }

    private static Object convert(Object v, Class<?> t) {
        if (t == String.class) {
            return v.toString();
        }
        if (t == int.class || t == Integer.class) {
            return number(v).intValue();
        }
        if (t == long.class || t == Long.class) {
            return number(v).longValue();
        }
        if (t == double.class || t == Double.class) {
            return number(v).doubleValue();
        }
        if (t == BigDecimal.class) {
            return number(v);
        }
        if (t == boolean.class || t == Boolean.class) {
            return bool(v);
        }
        if (t == Date.class) {
            if (v instanceof Date) {
                return new Date(((Date) v).getTime());
            }
            if (v instanceof LocalDateTime) {
                return Date.from(((LocalDateTime) v).atZone(ZoneId.systemDefault()).toInstant());
            }
            if (v instanceof LocalDate) {
                return Date.from(((LocalDate) v).atStartOfDay(ZoneId.systemDefault()).toInstant());
            }
            return null;
        }
        if (t == Timestamp.class) {
            if (v instanceof Timestamp) {
                return v;
            }
            if (v instanceof Date) {
                return new Timestamp(((Date) v).getTime());
            }
            return null;
        }
        if (t == LocalDateTime.class) {
            if (v instanceof Timestamp) {
                return ((Timestamp) v).toLocalDateTime();
            }
            return null;
        }
        return t.isInstance(v) ? v : null;
    }

    private static BigDecimal number(Object v) {
        try {
            return new BigDecimal(v.toString());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private static boolean bool(Object v) {
        if (v instanceof Boolean) {
            return (Boolean) v;
        }
        if (v instanceof Number) {
            return ((Number) v).intValue() != 0;
        }
        String s = v.toString();
        return "1".equals(s) || "true".equalsIgnoreCase(s) || "y".equalsIgnoreCase(s) || "yes".equalsIgnoreCase(s);
    }
}
