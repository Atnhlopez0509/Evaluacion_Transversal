package cl.duoc.consolafix.model;

/** Datos de una orden junto con su cliente y dispositivo asociados. */
public class OrdenReparacion {
    private long id;
    private Dispositivo dispositivo;
    private String rut, nombreCliente, correo, telefono;
    private String falla, estado;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public Dispositivo getDispositivo() { return dispositivo; }
    public void setDispositivo(Dispositivo dispositivo) { this.dispositivo = dispositivo; }
    public String getCsi() { return dispositivo.getCsi(); }
    public String getTipo() { return dispositivo.getTipo(); }
    public String getMarca() { return dispositivo.getMarca(); }
    public String getModelo() { return dispositivo.getModelo(); }
    public String getRut() { return rut; }
    public void setRut(String rut) { this.rut = rut; }
    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getCliente() { return nombreCliente + " (" + rut + ")"; }
    public String getFalla() { return falla; }
    public void setFalla(String falla) { this.falla = falla; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getCosto() {
        return String.format(java.util.Locale.forLanguageTag("es-CL"), "$%,.0f", dispositivo.calcularCostoServicio());
    }
    public Integer getAnio() { return dispositivo.getAnio(); }
    public Integer getAlmacenamiento() { return dispositivo instanceof ConsolaSobreMesa c ? c.getAlmacenamiento() : null; }
    public String getEdicion() { return dispositivo instanceof ConsolaSobreMesa c ? c.getEdicion() : null; }
    public Double getPantalla() { return dispositivo instanceof ConsolaPortatil c ? c.getPantalla() : null; }
    public String getBateria() { return dispositivo instanceof ConsolaPortatil c ? c.getBateria() : null; }
    public boolean isLectorDiscos() { return dispositivo instanceof ConsolaSobreMesa c && c.isLectorDiscos(); }
    public boolean isControlesDesmontables() { return dispositivo instanceof ConsolaPortatil c && c.isControlesDesmontables(); }
    public String getConexion() { return dispositivo instanceof Conectable c ? c.getConexion() : null; }
    public boolean isFallaDrift() { return dispositivo instanceof Control c && c.isFallaDrift(); }
    public boolean isHaptica() { return dispositivo instanceof Control c && c.isHaptica(); }
}
