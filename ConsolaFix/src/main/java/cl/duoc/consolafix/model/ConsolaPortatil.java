package cl.duoc.consolafix.model;

/** Consola portátil y sus características específicas. */
public class ConsolaPortatil extends Dispositivo {
    private static final double COSTO_BASE = 28000;
    private static final double RECARGO_BATERIA_HINCHADA = 15000;
    private static final double RECARGO_BATERIA_DEGRADADA = 7000;
    private Double pantalla;
    private String bateria;
    private boolean controlesDesmontables;

    public ConsolaPortatil() { }
    public ConsolaPortatil(String csi, String marca, String modelo, Integer anio,
                           Double pantalla, String bateria, boolean controlesDesmontables) {
        super(csi, marca, modelo, anio); setPantalla(pantalla); this.bateria = bateria;
        this.controlesDesmontables = controlesDesmontables;
    }
    @Override public String getTipo() { return "Consola portátil"; }
    @Override public double calcularCostoServicio() {
        double costo = COSTO_BASE;
        if ("Hinchada".equalsIgnoreCase(bateria)) costo += RECARGO_BATERIA_HINCHADA;
        else if ("Degradada".equalsIgnoreCase(bateria)) costo += RECARGO_BATERIA_DEGRADADA;
        return costo;
    }
    public Double getPantalla() { return pantalla; }
    public void setPantalla(Double valor) {
        if (valor != null && (valor < 2.5 || valor > 8.5)) throw new IllegalArgumentException("La pantalla debe estar entre 2,5 y 8,5 pulgadas.");
        pantalla = valor;
    }
    public String getBateria() { return bateria; }
    public void setBateria(String bateria) { this.bateria = bateria; }
    public boolean isControlesDesmontables() { return controlesDesmontables; }
    public void setControlesDesmontables(boolean value) { controlesDesmontables = value; }
}
