package com.enterprise.ems.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.flywaydb.core.Flyway;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@WebListener
public class DatabaseManager implements ServletContextListener {

    private static HikariDataSource dataSource;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        String dbType = getEnv("DB_TYPE", "postgresql").toLowerCase();
        String host = getEnv("DB_HOST", "localhost");
        String port = getEnv("DB_PORT", "mysql".equals(dbType) ? "3306" : "5432");
        String dbName = getEnv("DB_NAME", "employee_db");
        String user = getEnv("DB_USER", "employee_user");
        String password = getEnv("DB_PASSWORD", "changeme");

        String jdbcUrl;
        String driverClass;
        if ("mysql".equals(dbType)) {
            jdbcUrl = String.format("jdbc:mysql://%s:%s/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC", host, port, dbName);
            driverClass = "com.mysql.cj.jdbc.Driver";
        } else {
            jdbcUrl = String.format("jdbc:postgresql://%s:%s/%s", host, port, dbName);
            driverClass = "org.postgresql.Driver";
        }

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(jdbcUrl);
        config.setDriverClassName(driverClass);
        config.setUsername(user);
        config.setPassword(password);
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(5000);
        config.setPoolName("EMS-HikariPool");

        dataSource = new HikariDataSource(config);

        Flyway flyway = Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration/" + dbType)
                .load();
        flyway.migrate();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }

    public static DataSource getDataSource() {
        return dataSource;
    }

    public static boolean isDatabaseHealthy() {
        if (dataSource == null) return false;
        try (Connection conn = dataSource.getConnection()) {
            return conn.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }

    private static String getEnv(String key, String defaultVal) {
        String val = System.getenv(key);
        return (val == null || val.trim().isEmpty()) ? defaultVal : val.trim();
    }
}
