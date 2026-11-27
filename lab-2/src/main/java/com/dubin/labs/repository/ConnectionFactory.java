package com.dubin.labs.repository;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

public class ConnectionFactory {

    private final HikariDataSource dataSource;

    public ConnectionFactory(String url, String user, String password, String schema) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(user);
        config.setPassword(password);
        config.setDriverClassName("org.postgresql.Driver");

        config.setMaximumPoolSize(10);
        config.setMinimumIdle(5);
        config.setIdleTimeout(300000);
        config.setMaxLifetime(1800000);
        config.setConnectionTimeout(30000);

        config.setSchema(schema);

        this.dataSource = new HikariDataSource(config);

        Runtime.getRuntime().addShutdownHook(new Thread(this::closeDataSource));
    }

    public DataSource getDataSource() {
        return dataSource;
    }

    public void closeDataSource() {
        if (dataSource != null && dataSource instanceof HikariDataSource hikariDataSource) {
            hikariDataSource.close();
        }
    }
}
