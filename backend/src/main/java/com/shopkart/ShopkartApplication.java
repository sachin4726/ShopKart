package com.shopkart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.stream.Collectors;

@SpringBootApplication
public class ShopkartApplication {

    public static void main(String[] args) {
        configurePostgresFromEnv();
        SpringApplication.run(ShopkartApplication.class, args);
    }

    private static void configurePostgresFromEnv() {
        if (System.getenv("SPRING_DATASOURCE_URL") != null && !System.getenv("SPRING_DATASOURCE_URL").isBlank()) {
            return;
        }
        String dbUrl = firstNonBlank(
                System.getenv("DATABASE_URL"),
                System.getenv("POSTGRES_URL"),
                System.getenv("POSTGRES_URL_NON_POOLING")
        );
        if (dbUrl == null || (!dbUrl.startsWith("postgres://") && !dbUrl.startsWith("postgresql://"))) {
            return;
        }
        try {
            URI uri = URI.create(dbUrl);
            String host = uri.getHost();
            int port = uri.getPort() > 0 ? uri.getPort() : 5432;
            String path = uri.getRawPath();
            String rawQuery = uri.getRawQuery();
            String query = "";
            if (rawQuery != null && !rawQuery.isBlank()) {
                query = Arrays.stream(rawQuery.split("&"))
                        .filter(p -> !p.toLowerCase().startsWith("channel_binding="))
                        .filter(p -> !p.toLowerCase().startsWith("pgbouncer="))
                        .collect(Collectors.joining("&"));
            }
            if (host != null && host.contains("-pooler.") && !query.contains("prepareThreshold=")) {
                query = query.isEmpty() ? "prepareThreshold=0" : query + "&prepareThreshold=0";
            }
            String jdbcUrl = "jdbc:postgresql://" + host + ":" + port + path
                    + (query.isEmpty() ? "" : "?" + query);

            System.setProperty("spring.datasource.url", jdbcUrl);
            String userInfo = uri.getRawUserInfo();
            if (userInfo != null && !userInfo.isBlank()) {
                String[] parts = userInfo.split(":", 2);
                System.setProperty("spring.datasource.username", URLDecoder.decode(parts[0], StandardCharsets.UTF_8));
                if (parts.length > 1) {
                    System.setProperty("spring.datasource.password", URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
                }
            }
            System.setProperty("spring.datasource.hikari.maximum-pool-size", "5");
            System.setProperty("spring.datasource.hikari.minimum-idle", "0");
            System.setProperty("spring.datasource.hikari.idle-timeout", "30000");
        } catch (Exception e) {
            System.err.println("Failed to parse DATABASE_URL for PostgreSQL: " + e.getMessage());
        }
    }

    private static String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) {
                return v.trim();
            }
        }
        return null;
    }
}
