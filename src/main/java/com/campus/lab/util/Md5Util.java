package com.campus.lab.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** 密码摘要工具，与 MySQL 的 MD5() 函数结果一致（小写十六进制） */
public final class Md5Util {

    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private Md5Util() {
    }

    public static String md5(String text) {
        if (text == null) {
            return null;
        }
        try {
            byte[] bytes = MessageDigest.getInstance("MD5").digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                sb.append(HEX[(b >> 4) & 0x0f]).append(HEX[b & 0x0f]);
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("JVM 不支持 MD5", e);
        }
    }
}
