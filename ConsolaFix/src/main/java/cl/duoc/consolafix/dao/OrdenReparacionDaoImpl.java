package cl.duoc.consolafix.dao;

import cl.duoc.consolafix.conexion.ConexionBD;
import cl.duoc.consolafix.model.ConsolaPortatil;
import cl.duoc.consolafix.model.ConsolaSobreMesa;
import cl.duoc.consolafix.model.Dispositivo;
import cl.duoc.consolafix.model.Control;
import cl.duoc.consolafix.model.OrdenReparacion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Implementación JDBC del acceso a órdenes, clientes y dispositivos. */
public class OrdenReparacionDaoImpl implements OrdenReparacionDAO {
    private static final String SELECT = "SELECT o.id, d.csi, d.tipo, d.marca, d.modelo, d.anio_lanzamiento, "
            + "d.almacenamiento_gb, d.edicion, d.lector_discos, d.pantalla_pulgadas, d.estado_bateria, "
            + "d.controles_desmontables, d.tipo_conexion, d.falla_drift, d.haptica_avanzada, "
            + "c.rut, c.nombre_completo, c.correo, c.telefono, o.falla_reportada, o.estado "
            + "FROM ordenes_reparacion o JOIN dispositivos d ON d.id=o.dispositivo_id "
            + "JOIN clientes c ON c.id=o.cliente_id";

    @Override public List<OrdenReparacion> obtenerTodos() throws PersistenciaException {
        List<OrdenReparacion> resultado = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection(); Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(SELECT + " ORDER BY o.id DESC")) {
            while (rs.next()) resultado.add(mapear(rs));
            return resultado;
        } catch (SQLException e) { throw error("No se pudieron cargar las órdenes", e); }
    }

    @Override public void insertar(OrdenReparacion orden) throws PersistenciaException {
        transaccion(orden, false);
    }

    @Override public void actualizar(OrdenReparacion orden) throws PersistenciaException {
        transaccion(orden, true);
    }

    private void transaccion(OrdenReparacion o, boolean actualizar) throws PersistenciaException {
        try (Connection cn = ConexionBD.getConnection()) {
            cn.setAutoCommit(false);
            try {
                long clienteId = guardarCliente(cn, o);
                long dispositivoId = guardarDispositivo(cn, o);
                if (actualizar) {
                    try (PreparedStatement ps = cn.prepareStatement("UPDATE ordenes_reparacion SET cliente_id=?, dispositivo_id=?, falla_reportada=?, estado=? WHERE id=?")) {
                        ps.setLong(1, clienteId); ps.setLong(2, dispositivoId); ps.setString(3, o.getFalla());
                        ps.setString(4, estadoDb(o.getEstado())); ps.setLong(5, o.getId());
                        if (ps.executeUpdate() == 0) throw new SQLException("La orden ya no existe.");
                    }
                } else {
                    try (PreparedStatement ps = cn.prepareStatement("INSERT INTO ordenes_reparacion (dispositivo_id, cliente_id, falla_reportada, estado) VALUES (?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                        ps.setLong(1, dispositivoId); ps.setLong(2, clienteId); ps.setString(3, o.getFalla()); ps.setString(4, estadoDb(o.getEstado()));
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) { if (keys.next()) o.setId(keys.getLong(1)); }
                    }
                }
                cn.commit();
            } catch (SQLException e) {
                cn.rollback(); throw e;
            } finally { cn.setAutoCommit(true); }
        } catch (SQLException e) { throw error("No se pudo guardar la orden", e); }
    }

    private long guardarCliente(Connection cn, OrdenReparacion o) throws SQLException {
        String sql = "INSERT INTO clientes (rut,nombre_completo,correo,telefono) VALUES (?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE nombre_completo=VALUES(nombre_completo), correo=VALUES(correo), telefono=VALUES(telefono)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, o.getRut()); ps.setString(2, o.getNombreCliente()); ps.setString(3, o.getCorreo()); ps.setString(4, o.getTelefono()); ps.executeUpdate();
        }
        try (PreparedStatement ps = cn.prepareStatement("SELECT id FROM clientes WHERE rut=?")) {
            ps.setString(1, o.getRut()); try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getLong(1); }
        }
    }
