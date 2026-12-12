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

    private long guardarDispositivo(Connection cn, OrdenReparacion o) throws SQLException {
        String sql = "INSERT INTO dispositivos (csi,tipo,marca,modelo,anio_lanzamiento,almacenamiento_gb,edicion,lector_discos,pantalla_pulgadas,estado_bateria,controles_desmontables,tipo_conexion,falla_drift,haptica_avanzada) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE tipo=VALUES(tipo),marca=VALUES(marca),modelo=VALUES(modelo),anio_lanzamiento=VALUES(anio_lanzamiento),almacenamiento_gb=VALUES(almacenamiento_gb),edicion=VALUES(edicion),lector_discos=VALUES(lector_discos),pantalla_pulgadas=VALUES(pantalla_pulgadas),estado_bateria=VALUES(estado_bateria),controles_desmontables=VALUES(controles_desmontables),tipo_conexion=VALUES(tipo_conexion),falla_drift=VALUES(falla_drift),haptica_avanzada=VALUES(haptica_avanzada)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            int i=1; ps.setString(i++, o.getCsi()); ps.setString(i++, tipoDb(o.getTipo())); ps.setString(i++, o.getMarca()); ps.setString(i++, o.getModelo());
            nullableInt(ps,i++,o.getAnio()); nullableInt(ps,i++,o.getAlmacenamiento()); ps.setString(i++,o.getEdicion()); ps.setBoolean(i++,o.isLectorDiscos());
            if (o.getPantalla()==null) ps.setNull(i++,Types.DECIMAL); else ps.setDouble(i++,o.getPantalla());
            ps.setString(i++, enumDb(o.getBateria())); ps.setBoolean(i++,o.isControlesDesmontables()); ps.setString(i++,enumDb(o.getConexion()));
            ps.setBoolean(i++,o.isFallaDrift()); ps.setBoolean(i,o.isHaptica()); ps.executeUpdate();
        }
        try (PreparedStatement ps = cn.prepareStatement("SELECT id FROM dispositivos WHERE csi=?")) {
            ps.setString(1,o.getCsi()); try (ResultSet rs=ps.executeQuery()) { rs.next(); return rs.getLong(1); }
        }
    }

    private void nullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) ps.setNull(index, Types.SMALLINT); else ps.setInt(index,value);
    }
    private String enumDb(String value) { return value == null ? null : value.toUpperCase().replace(' ', '_').replace('Á','A').replace('Ó','O'); }
    private String tipoDb(String tipo) {
        if (tipo.startsWith("Consola de sobremesa")) return "SOBREMESA";
        if (tipo.startsWith("Consola portátil")) return "PORTATIL";
        return "CONTROL";
    }
    private String estadoDb(String estado) {
        return switch (estado) { case "En diagnóstico" -> "EN_DIAGNOSTICO"; case "En reparación" -> "EN_REPARACION"; case "Lista para retiro" -> "LISTA_PARA_RETIRO"; default -> "RECIBIDA"; };
    }
    private String estadoUi(String estado) {
        return switch (estado) { case "EN_DIAGNOSTICO" -> "En diagnóstico"; case "EN_REPARACION" -> "En reparación"; case "LISTA_PARA_RETIRO" -> "Lista para retiro"; default -> "Recibida"; };
    }
    private String tipoUi(String tipo) {
        return switch (tipo) { case "SOBREMESA" -> "Consola de sobremesa"; case "PORTATIL" -> "Consola portátil"; default -> "Control / mando"; };
    }

    private OrdenReparacion mapear(ResultSet rs) throws SQLException {
        OrdenReparacion o = new OrdenReparacion(); o.setId(rs.getLong("id"));
        String tipo = rs.getString("tipo");
        int anioValor = rs.getInt("anio_lanzamiento"); Integer anio = rs.wasNull() ? null : anioValor;
        String csi = rs.getString("csi"), marca = rs.getString("marca"), modelo = rs.getString("modelo");
        Dispositivo dispositivo;
        switch (tipo) {
            case "SOBREMESA" -> {
                int valor = rs.getInt("almacenamiento_gb"); Integer almacenamiento = rs.wasNull() ? null : valor;
                dispositivo = new ConsolaSobreMesa(csi, marca, modelo, anio, almacenamiento,
                        rs.getString("edicion"), rs.getBoolean("lector_discos"));
            }
            case "PORTATIL" -> {
                double valor = rs.getDouble("pantalla_pulgadas"); Double pantalla = rs.wasNull() ? null : valor;
                dispositivo = new ConsolaPortatil(csi, marca, modelo, anio, pantalla,
                        bateriaUi(rs.getString("estado_bateria")), rs.getBoolean("controles_desmontables"));
            }
            default -> dispositivo = new Control(csi, marca, modelo, anio,
                    conexionUi(rs.getString("tipo_conexion")), rs.getBoolean("falla_drift"), rs.getBoolean("haptica_avanzada"));
        }
        o.setDispositivo(dispositivo);
        o.setRut(rs.getString("rut")); o.setNombreCliente(rs.getString("nombre_completo")); o.setCorreo(rs.getString("correo")); o.setTelefono(rs.getString("telefono"));
        o.setFalla(rs.getString("falla_reportada")); o.setEstado(estadoUi(rs.getString("estado")));
        return o;
    }

    private String bateriaUi(String valor) { return "OPTIMA".equals(valor) ? "Óptima" : valor; }
    private String conexionUi(String valor) {
        return "ALAMBRICO".equals(valor) ? "Alámbrico" : "INALAMBRICO".equals(valor) ? "Inalámbrico" : null;
    }

    @Override public void actualizarEstado(long id, String estado) throws PersistenciaException {
        try (Connection cn=ConexionBD.getConnection(); PreparedStatement ps=cn.prepareStatement("UPDATE ordenes_reparacion SET estado=? WHERE id=?")) {
            ps.setString(1,estadoDb(estado)); ps.setLong(2,id); if(ps.executeUpdate()==0) throw new SQLException("La orden ya no existe.");
        } catch(SQLException e) { throw error("No se pudo actualizar el estado",e); }
    }
    @Override public void eliminar(long id) throws PersistenciaException {
        try(Connection cn=ConexionBD.getConnection(); PreparedStatement ps=cn.prepareStatement("DELETE FROM ordenes_reparacion WHERE id=?")) {
            ps.setLong(1,id); if(ps.executeUpdate()==0) throw new SQLException("La orden ya no existe.");
        } catch(SQLException e) { throw error("No se pudo eliminar la orden",e); }
    }
    private PersistenciaException error(String message, SQLException e) { return new PersistenciaException(message + ": " + e.getMessage(), e); }
}
