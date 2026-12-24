package br.edu.ifba.inf008.lab.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Uma conexão com o banco em que tudo é gravado junto ou nada é gravado.
 * Usada com try-with-resources: se o bloco terminar sem commit(), close() desfaz tudo.
 */
public class Transaction implements AutoCloseable {
    private final Connection connection;

    public Transaction() {
        String port = readSetting("INF008_DB_PORT", "3310");
        String password = readSetting("INF008_DB_PASSWORD", "inf008_local");
        String url = "jdbc:mariadb://127.0.0.1:" + port + "/lab_reservations?connectTimeout=3000";
        try {
            connection = DriverManager.getConnection(url, "inf008", password);
            connection.setAutoCommit(false);
        } catch (SQLException e) {
            throw new PersistenceException(e);
        }
    }

    private static String readSetting(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }

    Connection getConnection() {
        return connection;
    }

    public void commit() {
        try {
            connection.commit();
        } catch (SQLException e) {
            throw new PersistenceException(e);
        }
    }

    @Override
    public void close() {
        // Depois de um commit(), o rollback() não tem mais nada para desfazer.
        try (connection) {
            connection.rollback();
        } catch (SQLException e) {
            throw new PersistenceException(e);
        }
    }
}
