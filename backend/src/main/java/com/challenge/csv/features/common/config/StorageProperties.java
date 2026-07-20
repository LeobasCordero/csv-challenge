package com.challenge.csv.features.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties class mapping app.storage properties from application.yml.
 */
@Component
@ConfigurationProperties(prefix = "app.storage")
public class StorageProperties {

    private String tempDir = ".temp_storage";
    private String logsDir = ".temp_storage/logs";

    public String getTempDir() {
        return tempDir;
    }

    public void setTempDir(String tempDir) {
        this.tempDir = tempDir;
    }

    public String getLogsDir() {
        return logsDir;
    }

    public void setLogsDir(String logsDir) {
        this.logsDir = logsDir;
    }
}
