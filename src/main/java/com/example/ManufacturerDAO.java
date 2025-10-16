package com.example;

import java.sql.*;
import java.util.*;

public class ManufacturerDAO extends AbstractDAO<Manufacturer, Long> {

    @Override
    protected Manufacturer fromResultSet(ResultSet rs) throws SQLException {
        return new Manufacturer(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("country")
        );
    }

    @Override
    public Long create(Manufacturer manufacturer) throws SQLException {
        String sql = "INSERT INTO manufacturers (name, country) VALUES (?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, manufacturer.getName());
            ps.setString(2, manufacturer.getCountry());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    manufacturer.setId(rs.getLong(1));
                    return manufacturer.getId();
                }
            }
        }
        return null;
    }

    @Override
    public Optional<Manufacturer> getById(Long id) throws SQLException {
        String sql = "SELECT * FROM manufacturers WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(fromResultSet(rs));
        }
        return Optional.empty();
    }

    public Optional<Manufacturer> getByName(String name) throws SQLException {
        String sql = "SELECT * FROM manufacturers WHERE name = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(fromResultSet(rs));
        }
        return Optional.empty();
    }

    @Override
    public List<Manufacturer> getAll() throws SQLException {
        List<Manufacturer> list = new ArrayList<>();
        String sql = "SELECT * FROM manufacturers";
        try (PreparedStatement ps = getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(fromResultSet(rs));
        }
        return list;
    }

    @Override
    public boolean update(Manufacturer manufacturer) throws SQLException {
        String sql = "UPDATE manufacturers SET name=?, country=? WHERE id=?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, manufacturer.getName());
            ps.setString(2, manufacturer.getCountry());
            ps.setLong(3, manufacturer.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(Long id) throws SQLException {
        String sql = "DELETE FROM manufacturers WHERE id=?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteByName(String name) throws SQLException {
        String sql = "DELETE FROM manufacturers WHERE name = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, name);
            return ps.executeUpdate() > 0;
        }
    }
}
