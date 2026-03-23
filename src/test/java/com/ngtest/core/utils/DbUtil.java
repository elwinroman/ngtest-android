package com.ngtest.core.utils;

import com.ngtest.core.config.EnvironmentConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class DbUtil {

    private static final Logger logger = LogManager.getLogger(DbUtil.class);

    private DbUtil() {}

    public static Connection getConnection() throws SQLException {
        EnvironmentConfig env = EnvironmentConfig.getInstance();
        return DriverManager.getConnection(env.getDbUrl(), env.getDbUser(), env.getDbPassword());
    }

    public static ResultSet executeQuery(String sql, Object... params) {
        try {
            Connection conn = getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            return stmt.executeQuery();
        } catch (SQLException e) {
            logger.error("Error ejecutando query: {}", e.getMessage());
            throw new RuntimeException("Error en consulta DB", e);
        }
    }
}
