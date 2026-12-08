package cl.duoc.consolafix.model;

/** Comportamiento de los dispositivos cuyo tipo de conexión se puede indicar. */
public interface Conectable {

    /** @return tipo de conexión del dispositivo (alámbrica o inalámbrica). */
    String getConexion();

    /** @param conexion tipo de conexión del dispositivo. */
    void setConexion(String conexion);
}
