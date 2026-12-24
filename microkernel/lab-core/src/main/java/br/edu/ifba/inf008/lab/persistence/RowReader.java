package br.edu.ifba.inf008.lab.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;

/** Ensina como transformar uma linha do banco em um objeto. */
interface RowReader<T> {
    T read(ResultSet row) throws SQLException;
}
