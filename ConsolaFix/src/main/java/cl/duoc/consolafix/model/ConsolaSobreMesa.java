package cl.duoc.consolafix.model;

/** Consola de sobremesa y sus características específicas. */
public class ConsolaSobreMesa extends Dispositivo {
    private static final double COSTO_BASE = 35000;
    private static final double RECARGO_LECTOR = 12000;
    private static final double RECARGO_VERSION_ESPECIAL = 8000;
    private Integer almacenamiento;
    private String edicion;
    private boolean lectorDiscos;

    public ConsolaSobreMesa() { }
    public ConsolaSobreMesa(String csi, String marca, String modelo, Integer anio,
                            Integer almacenamiento, String edicion, boolean lectorDiscos) {
        super(csi, marca, modelo, anio); setAlmacenamiento(almacenamiento);
        this.edicion = edicion; this.lectorDiscos = lectorDiscos;
    }
    @Override public String getTipo() { return "Consola de sobremesa"; }
    @Override public double calcularCostoServicio() {
        double costo = COSTO_BASE;
        if (lectorDiscos) costo += RECARGO_LECTOR;
        if (edicion != null && (edicion.equalsIgnoreCase("Pro") || edicion.equalsIgnoreCase("Especial"))) {
            costo += RECARGO_VERSION_ESPECIAL;
        }
        return costo;
    }
    public Integer getAlmacenamiento() { return almacenamiento; }
    public void setAlmacenamiento(Integer valor) {
        if (valor != null && (valor < 0 || valor > 4000)) throw new IllegalArgumentException("El almacenamiento debe estar entre 0 y 4000 GB.");
        almacenamiento = valor;
    }
    public String getEdicion() { return edicion; }
    public void setEdicion(String edicion) { this.edicion = edicion; }
    public boolean isLectorDiscos() { return lectorDiscos; }
    public void setLectorDiscos(boolean lectorDiscos) { this.lectorDiscos = lectorDiscos; }
}
