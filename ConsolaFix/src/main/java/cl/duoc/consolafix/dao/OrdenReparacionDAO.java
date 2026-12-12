package cl.duoc.consolafix.dao;

import cl.duoc.consolafix.model.OrdenReparacion;
import java.util.List;

/**
 * Operaciones de almacenamiento que utiliza la ventana del taller.
 * Si una operación no puede completarse, lanza PersistenciaException con un
 * mensaje que indique qué operación falló.
 */
public interface OrdenReparacionDAO {

    /**
     * @return todas las órdenes almacenadas, incluyendo los datos de su cliente
     *         y dispositivo asociados.
     */
    List<OrdenReparacion> obtenerTodos() throws PersistenciaException;

    /** Inserta una orden nueva junto con sus datos de cliente y dispositivo. */
    void insertar(OrdenReparacion orden) throws PersistenciaException;

    /** Actualiza la orden y los datos asociados usando su identificador. */
    void actualizar(OrdenReparacion orden) throws PersistenciaException;

    /** Cambia el estado de la orden indicada. */
    void actualizarEstado(long id, String estado) throws PersistenciaException;

    /** Elimina la orden con el identificador indicado. */
    void eliminar(long id) throws PersistenciaException;
}
