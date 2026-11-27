package com.dubin.labs.repository;

import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DatabaseMigrator {

    private static final Logger log = LoggerFactory.getLogger(DatabaseMigrator.class);

    private final String url;
    private final String user;
    private final String password;
    private final String schema;

    public DatabaseMigrator(String url, String user, String password, String schema) {
        this.url = url;
        this.user = user;
        this.password = password;
        this.schema = schema;
    }

    public void runMigrations() {
        try {
            Flyway flyway = Flyway.configure()
                    .dataSource(url, user, password)
                    .schemas(schema)
                    .defaultSchema(schema)
                    .locations("classpath:db/migration")
                    .load();

            flyway.migrate();
            log.info("Migration successful (schema={})", schema);
        } catch (Exception e) {
            log.error("Error during migration", e);
            throw new RuntimeException("Error during migration", e);
        }
    }
}
