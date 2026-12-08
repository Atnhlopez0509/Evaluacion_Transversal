package cl.duoc.consolafix.model;

/** Control o mando y sus características específicas. */
public class Control extends Dispositivo implements Conectable {
    private static final double COSTO_BASE = 15000;
    private static final double RECARGO_DRIFT = 8000;
    private static final double RECARGO_HAPTICA = 4000;
    private String conexion;
    private boolean fallaDrift;
    private boolean haptica;

    public Control() { }
    public Control(String csi, String marca, String modelo, Integer anio,
                 String conexion, boolean fallaDrift, boolean haptica) {
        super(csi, marca, modelo, anio); this.conexion = conexion;
        this.fallaDrift = fallaDrift; this.haptica = haptica;
    }
    @Override public String getTipo() { return "Control / mando"; }
    @Override public double calcularCostoServicio() {
        double costo = COSTO_BASE;
        if (fallaDrift) costo += RECARGO_DRIFT;
        if (haptica) costo += RECARGO_HAPTICA;
        return costo;
    }
    @Override public String getConexion() { return conexion; }
    @Override public void setConexion(String conexion) { this.conexion = conexion; }
    public boolean isFallaDrift() { return fallaDrift; }
    public void setFallaDrift(boolean fallaDrift) { this.fallaDrift = fallaDrift; }
    public boolean isHaptica() { return haptica; }
    public void setHaptica(boolean haptica) { this.haptica = haptica; }
}
