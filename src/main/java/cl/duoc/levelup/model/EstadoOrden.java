package cl.duoc.levelup.model;

public enum EstadoOrden {
    PAGADA("Pagada"),
    RECHAZADA("Rechazada");

    private final String etiqueta;

    EstadoOrden(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
