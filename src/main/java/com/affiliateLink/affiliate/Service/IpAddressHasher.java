package com.affiliateLink.affiliate.Service;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class IpAddressHasher {

    private static final String ALGORITHM = "HmacSHA256";
    private final SecretKeySpec key;

    public IpAddressHasher(@Value("${affiliate.ip-hash-secret}") String secret) {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalArgumentException(
                    "affiliate.ip-hash-secret doit contenir au moins 32 octets.");
        }
        this.key = new SecretKeySpec(keyBytes, ALGORITHM);
    }

    public String hash(String ipAddress) {
        if (ipAddress == null || ipAddress.isBlank()) {
            throw new IllegalArgumentException("L'adresse IP est obligatoire.");
        }

        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(key);
            return HexFormat.of().formatHex(
                    mac.doFinal(ipAddress.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Impossible de hacher l'adresse IP.", ex);
        }
    }
}