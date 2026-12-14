package com.example.farmacia.dao;

import com.example.farmacia.database.DatabaseConnection;
import com.example.farmacia.model.Cultivador;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CultivadorMysqlDao implements CultivadorDao {
    @Override
    public List<Cultivador> listarCultivadores() {
        List<Cultivador> cultivadores = new ArrayList<>();
        String sql = "SELECT * FROM cultivador ORDER BY jade";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cultivadores.add(new Cultivador(
                        rs.getString("nombre_completo"),
                        rs.getString("reino"),
                        rs.getString("secta"),
                        rs.getString("jade")
                ));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo listar los cultivadores: " + e.getMessage(), e);
        }
        return cultivadores;
    }

    @Override
    public void insertar(Cultivador cultivador) {
        String sql = "INSERT INTO cultivador (nombre_completo, reino, secta, jade) VALUES (?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cultivador.getNombreCompleto());
            ps.setString(2, cultivador.getReino());
            ps.setString(3, cultivador.getSecta());
            ps.setString(4, cultivador.getJadeTransmision());
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Ese jade ya está registrado.", e);
            }
            throw new IllegalStateException("No se pudo guardar el cultivador: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String jade) {
        String sql = "DELETE FROM cultivador WHERE jade = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, jade);
            if (ps.executeUpdate() != 1) {
                throw new IllegalArgumentException("Seleccione un cultivador registrado.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo eliminar el cultivador: " + e.getMessage(), e);
        }
    }

    @Override
    public void editar(Cultivador cultivador) {
        String sql = "UPDATE cultivador SET nombre_completo = ?, reino = ?, secta = ? WHERE jade = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cultivador.getNombreCompleto());
            ps.setString(2, cultivador.getReino());
            ps.setString(3, cultivador.getSecta());
            ps.setString(4, cultivador.getJadeTransmision());
            if (ps.executeUpdate() != 1) {
                throw new IllegalArgumentException("Seleccione un cultivador registrado.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo editar el cultivador: " + e.getMessage(), e);
        }
    }

    @Override
    public Cultivador buscar(String jade) {
        String sql = "SELECT * FROM cultivador WHERE jade = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, jade);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leerCultivador(rs) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo buscar el cultivador: " + e.getMessage(), e);
        }
    }

    static Cultivador leerCultivador(ResultSet rs) throws SQLException {
        return new Cultivador(rs.getString("nombre_completo"), rs.getString("reino"),
                rs.getString("secta"), rs.getString("jade"));
    }
}
