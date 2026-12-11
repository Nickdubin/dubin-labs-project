package com.dubin.labs.config;

import com.dubin.labs.repository.ConnectionFactory;
import com.dubin.labs.repository.DatabaseMigrator;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;

import javax.sql.DataSource;

@Configuration
@EnableConfigurationProperties(DatabaseProperties.class)
public class DatabaseConfig {

    @Bean(initMethod = "runMigrations")
    public DatabaseMigrator databaseMigrator(DatabaseProperties properties) {
        return new DatabaseMigrator(
                properties.url(), properties.username(), properties.password(), properties.schema());
    }

    @Bean(destroyMethod = "closeDataSource")
    @DependsOn("databaseMigrator")
    public ConnectionFactory connectionFactory(DatabaseProperties properties) {
        return new ConnectionFactory(
                properties.url(), properties.username(), properties.password(), properties.schema());
    }

    @Bean(destroyMethod = "")
    public DataSource dataSource(ConnectionFactory connectionFactory) {
        return connectionFactory.getDataSource();
    }
}