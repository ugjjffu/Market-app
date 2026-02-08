package com.example.plantmarket.Utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class ShaUtil {
    public static String generateSHA256Signature(String toSign) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(toSign.getBytes());
            byte[] encodedhash = digest.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : encodedhash) {
                sb.append(String.format("%02x", b));
            }
            System.out.println("Sha生成消息摘要是"+sb.toString());
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }
    }
}
