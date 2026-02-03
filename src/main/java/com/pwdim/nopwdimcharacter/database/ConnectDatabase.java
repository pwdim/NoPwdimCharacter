package com.pwdim.nopwdimcharacter.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class ConnectDatabase {

    private HikariDataSource dataSource;

    public void setup() {
        HikariConfig config = new HikariConfig();

        // Configurações
        config.setJdbcUrl("");
        config.setUsername("");
        config.setPassword("");

        // Otimizações recomendadas para MariaDB/MySQL
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        this.dataSource = new HikariDataSource(config);
        createTables();
    }

    private void createTables() {
        final String sql = "CREATE TABLE IF NOT EXISTS npcs(" +
                "id INT PRIMARY KEY AUTO_INCREMENT," +
                "uuid VARCHAR(36), " +
                "name VARCHAR(16) NOT NULL," +
                "mensagem TEXT, " +
                "location_world VARCHAR(255) NOT NULL, " +
                "location_x DOUBLE NOT NULL, " +
                "location_y DOUBLE NOT NULL, " +
                "location_z DOUBLE NOT NULL, " +
                "location_pitch FLOAT NOT NULL, " +
                "location_yaw FLOAT NOT NULL);";

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }
}