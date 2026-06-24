package com.voidg4.prreviewbot.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * Service responsible for verifying GitHub webhook HMAC-SHA256 signatures.
 */
@Slf4j
@Service
public class WebhookSignatureVerifier {

    private final String webhookSecret;

    public WebhookSignatureVerifier(@Value("${github.webhook-secret}") String webhookSecret) {
        this.webhookSecret = webhookSecret;
    }

    /**
     * Verifies that the payload was signed by GitHub using the configured secret.
     *
     * @param payload         the raw JSON request body
     * @param signatureHeader the X-Hub-Signature-256 header value
     * @return true if the signature is valid, false otherwise
     */
    public boolean verify(String payload, String signatureHeader) {
        if (webhookSecret == null || webhookSecret.isBlank()) {
            log.warn("Webhook secret is not configured in application.yml");
            return false;
        }

        if (signatureHeader == null || !signatureHeader.startsWith("sha256=")) {
            return false;
        }

        String actualSignature = signatureHeader.substring(7);
        String expectedSignature = calculateHmacSha256(payload, webhookSecret);

        return expectedSignature != null && expectedSignature.equals(actualSignature);
    }

    private String calculateHmacSha256(String payload, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hmacBytes = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder();
            for (byte b : hmacBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();

        } catch (Exception e) {
            log.error("Failed to calculate HMAC-SHA256: {}", e.getMessage());
            return null;
        }
    }
}