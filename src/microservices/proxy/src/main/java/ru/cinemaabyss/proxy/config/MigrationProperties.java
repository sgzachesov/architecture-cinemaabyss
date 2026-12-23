package ru.cinemaabyss.proxy.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "migration")
public class MigrationProperties {
    private boolean gradualMigration = true;
    private int moviesMigrationPercent = 50;
}