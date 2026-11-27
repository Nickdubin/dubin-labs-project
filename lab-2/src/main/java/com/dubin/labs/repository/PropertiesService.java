package com.dubin.labs.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class PropertiesService {

    private static final Logger log = LoggerFactory.getLogger(PropertiesService.class);

    private final Properties properties;

    public PropertiesService() {
        this.properties = new Properties();
        try (InputStream in = PropertiesService.class.getResourceAsStream("/application.properties")) {
            if (in == null) {
                throw new IOException("application.properties not found on classpath");
            }
            properties.load(in);
        } catch (IOException e) {
            log.error("Failed to load application.properties", e);
            throw new IllegalStateException("Failed to load application.properties", e);
        }
    }

    public String get(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            log.error("Missing key in application.properties {}", key);
            throw new IllegalStateException("Missing key in application.properties " + key);
        }
        return value;
    }
}
