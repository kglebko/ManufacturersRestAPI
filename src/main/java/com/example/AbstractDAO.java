package com.example;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public abstract class AbstractDAO<T extends Entity, ID> {

    protected abstract T fromResultSet(java.sql.ResultSet rs) throws java.sql.SQLException;

    public abstract ID create(T entity) throws SQLException;
    public abstract Optional<T> getById(ID id) throws SQLException;
    public abstract List<T> getAll() throws SQLException;
    public abstract boolean update(T entity) throws SQLException;
    public abstract boolean delete(ID id) throws SQLException;

    protected Connection getConnection() throws SQLException {
        return DBConnection.getConnection();
    }
}
