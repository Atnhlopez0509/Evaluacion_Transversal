package cl.duoc.consolafix.model;

/** Datos comunes de los equipos que ingresan al taller. */
public abstract class Dispositivo {
    public static final int ANIO_MINIMO = 1985;
    public static final int ANIO_MAXIMO = 2026;
    private String csi;
    private String marca;
    private String modelo;
    private Integer anio;

    protected Dispositivo() { }

    protected Dispositivo(String csi, String marca, String modelo, Integer anio) {
        setCsi(csi); setMarca(marca); setModelo(modelo); setAnio(anio);
    }

    public abstract String getTipo();
    public abstract double calcularCostoServicio();
    public String getCsi() { return csi; }
    public void setCsi(String csi) {
        String codigo = requerido(csi, "El CSI").toUpperCase(java.util.Locale.ROOT);
        String prefijo = switch (getTipo()) {
            case "Consola de sobremesa" -> "CS";
            case "Consola portátil" -> "CP";
            case "Control / mando" -> "CT";
            default -> throw new IllegalStateException("Tipo de dispositivo no reconocido.");
        };
        if (!codigo.matches(prefijo + "[0-9]{4}")) {
            throw new IllegalArgumentException("El CSI para " + getTipo() + " debe comenzar con " + prefijo
                    + " y tener exactamente cuatro dígitos (ejemplo: " + prefijo + "1234).");
        }
        this.csi = codigo;
    }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = requerido(marca, "La marca"); }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = requerido(modelo, "El modelo"); }
    public Integer getAnio() { return anio; }
    public void setAnio(Integer anio) {
        if (anio == null) throw new IllegalArgumentException("El año de lanzamiento es obligatorio.");
        if (anio < ANIO_MINIMO || anio > ANIO_MAXIMO) {
            throw new IllegalArgumentException("El año de lanzamiento debe estar entre 1985 y 2026.");
        }
        this.anio = anio;
    }
    private String requerido(String valor, String campo) {
        if (valor == null || valor.isBlank()) throw new IllegalArgumentException(campo + " no puede estar vacío.");
        return valor.trim();
    }
}
