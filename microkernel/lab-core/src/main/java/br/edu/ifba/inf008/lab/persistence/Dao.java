package br.edu.ifba.inf008.lab.persistence;

import br.edu.ifba.inf008.lab.domain.TimeInterval;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

/** Código comum às classes que conversam com o banco. As colunas de data guardam UTC. */
abstract class Dao {
    /** Executa um SELECT e devolve um objeto para cada linha. Cada ? recebe um parâmetro, na ordem. */
    protected <T> List<T> find(Transaction transaction, String sql, RowReader<T> reader, Object... parameters) {
        List<T> found = new ArrayList<>();
        try (PreparedStatement statement = prepare(transaction, sql, parameters);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                found.add(reader.read(rows));
            }
            return found;
        } catch (SQLException e) {
            throw new PersistenceException(e);
        }
    }

    /** Executa um INSERT ou UPDATE. */
    protected void execute(Transaction transaction, String sql, Object... parameters) {
        try (PreparedStatement statement = prepare(transaction, sql, parameters)) {
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException(e);
        }
    }

    private PreparedStatement prepare(Transaction transaction, String sql, Object... parameters) throws SQLException {
        PreparedStatement statement = transaction.getConnection().prepareStatement(sql);
        for (int i = 0; i < parameters.length; i++) {
            statement.setObject(i + 1, parameters[i]);
        }
        return statement;
    }

    protected static TimeInterval readPeriod(ResultSet row) throws SQLException {
        return new TimeInterval(readInstant(row, "start_at"), readInstant(row, "end_at"));
    }

    private static Instant readInstant(ResultSet row, String column) throws SQLException {
        return row.getObject(column, LocalDateTime.class).toInstant(ZoneOffset.UTC);
    }

    protected static LocalDateTime toUtc(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
    }
}
