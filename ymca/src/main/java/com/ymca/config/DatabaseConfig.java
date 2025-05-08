/* CONTRIBUTERS: Claudia Rush */
package com.ymca.config;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

// Because Spring does not automatically configure SQLite, need to expose own datasource bean
@Configuration
public class DatabaseConfig {

    @Bean
    public DataSource dataSource() {
        final DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.sqlite.JDBC");
        dataSource.setUrl("jdbc:sqlite:db.db");
        return dataSource;
    }
}