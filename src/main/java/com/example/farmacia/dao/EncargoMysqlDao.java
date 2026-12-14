package com.example.farmacia.dao;

import com.example.farmacia.database.DatabaseConnection;
import com.example.farmacia.model.Cultivador;
import com.example.farmacia.model.Encargo;
import com.example.farmacia.model.Producto;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EncargoMysqlDao implements EncargoDao {
    private static final String SELECT_ENCARGOS = """
            SELECT e.codigo AS codigo_encargo, e.cantidad, e.precio_unitario, e.estado,
                   p.*, c.jade, c.nombre_completo, c.reino, c.secta
            FROM encargo e
            JOIN producto p ON p.codigo = e.codigo_producto
            JOIN cultivador c ON c.jade = e.jade_cultivador
            """;

    @Override
    public List<Encargo> listarEncargos() {
        List<Encargo> encargos = new ArrayList<>();
        String sql = SELECT_ENCARGOS + " ORDER BY e.codigo";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Producto producto = ProductoMysqlDao.leerProducto(rs);
                Cultivador cultivador = CultivadorMysqlDao.leerCultivador(rs);
                encargos.add(Encargo.recuperar(
                        rs.getString("codigo_encargo"),
                        producto,
                        cultivador,
                        rs.getInt("cantidad"),
                        rs.getDouble("precio_unitario"),
                        rs.getString("estado")
                ));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron listar los encargos: " + e.getMessage(), e);
        }
        return encargos;
    }

    @Override
    public Encargo insertar(Encargo datos, double precioConfirmado) {
        String sql = """
                INSERT INTO encargo (codigo_producto, jade_cultivador, cantidad, precio_unitario, estado, codigo)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection con = DatabaseConnection.getConnection()) {
            iniciarTransaccion(con);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                Encargo nuevo = prepararReserva(con, datos);
                verificarPrecio(nuevo, precioConfirmado);
                nuevo.confirmarReserva();

                ps.setString(1, nuevo.getProducto().getCodigo());
                ps.setString(2, nuevo.getCultivador().getJadeTransmision());
                ps.setInt(3, nuevo.getCantidad());
                ps.setDouble(4, nuevo.getPrecioUnitario());
                ps.setString(5, nuevo.getEstado());
                ps.setString(6, nuevo.getCodigo());
                ps.executeUpdate();

                actualizarStock(con, nuevo.getProducto());
                con.commit();
                return nuevo;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Ya se usó ese código de encargo.", e);
            }
            throw new IllegalStateException("No se pudo registrar el encargo: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) {
        String sql = "UPDATE encargo SET estado = ? WHERE codigo = ?";
        try (Connection con = DatabaseConnection.getConnection()) {
            iniciarTransaccion(con);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                Encargo encargo = exigirEncargo(con, codigo);
                encargo.cancelar();

                ps.setString(1, encargo.getEstado());
                ps.setString(2, encargo.getCodigo());
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("El encargo ya no está disponible.");
                }

                actualizarStock(con, encargo.getProducto());
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo cancelar el encargo: " + e.getMessage(), e);
        }
    }

    @Override
    public void editar(Encargo datos, Double precioConfirmado) {
        String sql = """
                UPDATE encargo SET codigo_producto = ?, jade_cultivador = ?, cantidad = ?,
                    precio_unitario = ?, estado = ? WHERE codigo = ?
                """;
        try (Connection con = DatabaseConnection.getConnection()) {
            iniciarTransaccion(con);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                Encargo actual = exigirEncargo(con, datos.getCodigo());
                Producto anterior = actual.getProducto();
                Encargo nuevo = prepararReserva(con, datos);
                actual.actualizarReserva(nuevo);
                if (precioConfirmado != null) {
                    verificarPrecio(actual, precioConfirmado);
                }

                ps.setString(1, actual.getProducto().getCodigo());
                ps.setString(2, actual.getCultivador().getJadeTransmision());
                ps.setInt(3, actual.getCantidad());
                ps.setDouble(4, actual.getPrecioUnitario());
                ps.setString(5, actual.getEstado());
                ps.setString(6, actual.getCodigo());
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("El encargo ya no está disponible.");
                }

                if (!anterior.getCodigo().equals(actual.getProducto().getCodigo())) {
                    actualizarStock(con, anterior);
                }
                actualizarStock(con, actual.getProducto());
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo editar el encargo: " + e.getMessage(), e);
        }
    }

    @Override
    public void avanzarEstado(String codigo) {
        String sql = "UPDATE encargo SET estado = ? WHERE codigo = ?";
        try (Connection con = DatabaseConnection.getConnection()) {
            iniciarTransaccion(con);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                Encargo encargo = exigirEncargo(con, codigo);
                encargo.avanzarEstado();

                ps.setString(1, encargo.getEstado());
                ps.setString(2, encargo.getCodigo());
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("El encargo ya no está disponible.");
                }

                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo avanzar el encargo: " + e.getMessage(), e);
        }
    }

    @Override
    public Encargo buscar(String codigo) {
        try (Connection con = DatabaseConnection.getConnection()) {
            return buscar(con, codigo);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo buscar el encargo: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Encargo> buscarEncargos(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return listarEncargos();
        }
        List<Encargo> encargos = new ArrayList<>();
        String sql = SELECT_ENCARGOS + """
                WHERE LOCATE(LOWER(?), LOWER(e.codigo)) > 0 OR LOCATE(LOWER(?), LOWER(p.codigo)) > 0
                   OR LOCATE(LOWER(?), LOWER(c.nombre_completo)) > 0 OR LOCATE(?, c.jade) > 0
                ORDER BY e.codigo
                """;
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, filtro.strip());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    encargos.add(leerEncargo(rs));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron buscar los encargos: " + e.getMessage(), e);
        }
        return encargos;
    }

    private Encargo leerEncargo(ResultSet rs) throws SQLException {
        return Encargo.recuperar(rs.getString("codigo_encargo"), ProductoMysqlDao.leerProducto(rs),
                CultivadorMysqlDao.leerCultivador(rs), rs.getInt("cantidad"),
                rs.getDouble("precio_unitario"), rs.getString("estado"));
    }

    private Encargo buscar(Connection con, String codigo) throws SQLException {
        String sql = SELECT_ENCARGOS + " WHERE e.codigo = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leerEncargo(rs) : null;
            }
        }
    }

    private Encargo prepararReserva(Connection con, Encargo datos) throws SQLException {
        Producto producto = ProductoMysqlDao.buscar(con, datos.getProducto().getCodigo());
        if (producto == null || !producto.getFechaCaducidad().isAfter(LocalDate.now())) {
            throw new IllegalStateException("Seleccione un producto registrado y vigente.");
        }
        String sql = """
                SELECT COUNT(CASE WHEN e.jade_cultivador = ? THEN 1 END) AS del_cliente,
                       COUNT(CASE WHEN p.tipo = elegido.tipo THEN 1 END) AS del_tipo
                FROM encargo e JOIN producto p ON p.codigo = e.codigo_producto
                JOIN producto elegido ON elegido.codigo = ?
                WHERE e.estado NOT IN ('Entregado', 'Cancelado') AND e.codigo <> ?
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, datos.getCultivador().getJadeTransmision());
            ps.setString(2, producto.getCodigo());
            ps.setString(3, datos.getCodigo());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt("del_cliente") >= 5) {
                    throw new IllegalStateException("El cultivador ya tiene 5 encargos pendientes.");
                }
                if (rs.getInt("del_tipo") >= producto.getLimitePendiente()) {
                    throw new IllegalStateException("Este tipo de producto ya alcanzó su límite de encargos pendientes.");
                }
            }
        }
        return new Encargo(datos.getCodigo(), producto, datos.getCultivador(), datos.getCantidad());
    }

    private Encargo exigirEncargo(Connection con, String codigo) throws SQLException {
        Encargo encargo = buscar(con, codigo);
        if (encargo == null) {
            throw new IllegalArgumentException("Ingrese el código de un encargo existente.");
        }
        return encargo;
    }

    private void actualizarStock(Connection con, Producto producto) throws SQLException {
        String sql = "UPDATE producto SET stock = ? WHERE codigo = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, producto.getStock());
            ps.setString(2, producto.getCodigo());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("El producto ya no está disponible.");
            }
        }
    }

    private void verificarPrecio(Encargo encargo, double precioConfirmado) {
        if (encargo.getPrecioUnitario() != precioConfirmado) {
            throw new IllegalStateException("El precio cambió durante el guardado. Pulsa Guardar para revisar el nuevo total.");
        }
    }

    private void iniciarTransaccion(Connection con) throws SQLException {
        con.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        con.setAutoCommit(false);
    }
}
