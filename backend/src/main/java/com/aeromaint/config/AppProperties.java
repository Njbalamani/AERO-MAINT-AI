package com.aeromaint.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private final Jwt jwt = new Jwt();
    private final Uploads uploads = new Uploads();
    private final Ml ml = new Ml();
    private final Seed seed = new Seed();

    public Jwt getJwt() { return jwt; }
    public Uploads getUploads() { return uploads; }
    public Ml getMl() { return ml; }
    public Seed getSeed() { return seed; }

    public static class Jwt {
        private String secret;
        private long expirationMs = 86400000;
        public String getSecret() { return secret; }
        public void setSecret(String secret) { this.secret = secret; }
        public long getExpirationMs() { return expirationMs; }
        public void setExpirationMs(long expirationMs) { this.expirationMs = expirationMs; }
    }

    public static class Uploads {
        private String dir = "./uploads";
        private long maxBytes = 10485760;
        public String getDir() { return dir; }
        public void setDir(String dir) { this.dir = dir; }
        public long getMaxBytes() { return maxBytes; }
        public void setMaxBytes(long maxBytes) { this.maxBytes = maxBytes; }
    }

    public static class Ml {
        private String baseUrl = "http://localhost:8000";
        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    }

    public static class Seed {
        private boolean enabled = true;
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
    }
}
