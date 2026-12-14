package com.example.farmacia.dao;

import com.example.farmacia.database.DatabaseConnection;
import com.example.farmacia.model.HierbaEspiritual;
import com.example.farmacia.model.PildoraElixir;
import com.example.farmacia.model.Producto;
import com.example.farmacia.model.TesoroUsoExterno;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProductoMysqlDao implements ProductoDao {
    @Override
    public List<Producto> listarProductos() {
        List<Producto> productos = new ArrayList<>();
        String sql = "SELECT * FROM producto ORDER BY codigo";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String tipo = rs.getString("tipo");
                if ("Hierba".equals(tipo)) {
                    productos.add(new HierbaEspiritual(
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getDouble("pureza"),
                            rs.getDouble("precio_base"),
                            rs.getInt("stock"),
                            rs.getDate("fecha_caducidad").toLocalDate(),
                            rs.getString("elemento"),
                            rs.getInt("edad"),
                            true
                    ));
                } else if ("Pildora".equals(tipo)) {
                    productos.add(new PildoraElixir(
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getDouble("pureza"),
                            rs.getDouble("precio_base"),
                            rs.getInt("stock"),
                            rs.getDate("fecha_caducidad").toLocalDate(),
                            rs.getInt("grado"),
                            rs.getString("reino_minimo"),
                            true
                    ));
                } else if ("Tesoro".equals(tipo)) {
                    productos.add(new TesoroUsoExterno(
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getDouble("pureza"),
                            rs.getDouble("precio_base"),
                            rs.getInt("stock"),
                            rs.getDate("fecha_caducidad").toLocalDate(),
                            rs.getString("tipo_tesoro"),
                            rs.getString("bestia_origen"),
                            true
                    ));
                } else {
                    throw new SQLException("Tipo de producto desconocido para " + rs.getString("codigo"));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo listar los productos: " + e.getMessage(), e);
        }
        return productos;
    }

    @Override
    public void insertar(Producto producto) {
        String sql = """
                INSERT INTO producto (tipo, nombre, pureza, precio_base, stock, fecha_caducidad,
                    elemento, edad, grado, reino_minimo, tipo_tesoro, bestia_origen, codigo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            asignarDatosProducto(ps, producto);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Ya existe un producto con ese código.", e);
            }
            throw new IllegalStateException("No se pudo guardar el producto: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) {
        String sql = "DELETE FROM producto WHERE codigo = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() != 1) {
                throw new IllegalArgumentException("Seleccione un producto registrado.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo eliminar el producto: " + e.getMessage(), e);
        }
    }

    @Override
    public void editar(Producto producto, int stockOriginal) {
        String sql = """
                UPDATE producto SET tipo = ?, nombre = ?, pureza = ?, precio_base = ?, stock = ?,
                    fecha_caducidad = ?, elemento = ?, edad = ?, grado = ?, reino_minimo = ?,
                    tipo_tesoro = ?, bestia_origen = ? WHERE codigo = ? AND stock = ?
                    AND ? + (SELECT COALESCE(SUM(cantidad), 0) FROM encargo
                        WHERE codigo_producto = producto.codigo AND estado NOT IN ('Entregado', 'Cancelado')) <= 999
                """;
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            asignarDatosProducto(ps, producto);
            ps.setInt(14, stockOriginal);
            ps.setInt(15, producto.getStock());
            if (ps.executeUpdate() != 1) {
                throw new IllegalStateException("No se pudo actualizar el producto. Cierre el formulario y revise el stock y las unidades reservadas.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo editar el producto: " + e.getMessage(), e);
        }
    }

    private void asignarDatosProducto(PreparedStatement ps, Producto producto) throws SQLException {
        ps.setString(2, producto.getNombre());
        ps.setDouble(3, producto.getPureza());
        ps.setDouble(4, producto.getPrecioBase());
        ps.setInt(5, producto.getStock());
        ps.setDate(6, Date.valueOf(producto.getFechaCaducidad()));
        ps.setNull(7, Types.VARCHAR);
        ps.setNull(8, Types.INTEGER);
        ps.setNull(9, Types.INTEGER);
        ps.setNull(10, Types.VARCHAR);
        ps.setNull(11, Types.VARCHAR);
        ps.setNull(12, Types.VARCHAR);
        ps.setString(13, producto.getCodigo());

        if (producto instanceof HierbaEspiritual hierba) {
            ps.setString(1, "Hierba");
            ps.setString(7, hierba.getElemento());
            ps.setInt(8, hierba.getEdad());
        } else if (producto instanceof PildoraElixir pildora) {
            ps.setString(1, "Pildora");
            ps.setInt(9, pildora.getGrado());
            ps.setString(10, pildora.getReinoMinimo());
        } else if (producto instanceof TesoroUsoExterno tesoro) {
            ps.setString(1, "Tesoro");
            ps.setString(11, tesoro.getTipo());
            ps.setString(12, tesoro.getBestiaOrigen());
        } else {
            throw new IllegalArgumentException("Tipo de producto desconocido.");
        }
    }

    @Override
    public Producto buscar(String codigo) {
        try (Connection con = DatabaseConnection.getConnection()) {
            return buscar(con, codigo);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo buscar el producto: " + e.getMessage(), e);
        }
    }

    static Producto leerProducto(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo");
        String nombre = rs.getString("nombre");
        double pureza = rs.getDouble("pureza");
        double precio = rs.getDouble("precio_base");
        int stock = rs.getInt("stock");
        LocalDate fecha = rs.getDate("fecha_caducidad").toLocalDate();
        String tipo = rs.getString("tipo");
        if ("Hierba".equals(tipo)) {
            return new HierbaEspiritual(codigo, nombre, pureza, precio, stock, fecha,
                    rs.getString("elemento"), rs.getInt("edad"), true);
        } else if ("Pildora".equals(tipo)) {
            return new PildoraElixir(codigo, nombre, pureza, precio, stock, fecha,
                    rs.getInt("grado"), rs.getString("reino_minimo"), true);
        } else if ("Tesoro".equals(tipo)) {
            return new TesoroUsoExterno(codigo, nombre, pureza, precio, stock, fecha,
                    rs.getString("tipo_tesoro"), rs.getString("bestia_origen"), true);
        }
        throw new SQLException("Tipo de producto desconocido para " + codigo);
    }

    static Producto buscar(Connection con, String codigo) throws SQLException {
        String sql = "SELECT * FROM producto WHERE codigo = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leerProducto(rs) : null;
            }
        }
    }
}
