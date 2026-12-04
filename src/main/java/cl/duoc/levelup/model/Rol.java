package cl.duoc.levelup.model;

public enum Rol {
    ADMINISTRADOR("Administrador"),
    VENDEDOR("Vendedor"),
    CLIENTE("Cliente");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static Rol desdeTexto(String texto) {
        if (texto == null || texto.isBlank()) return CLIENTE;
        for (Rol r : values()) {
            if (r.name().equalsIgnoreCase(texto) || r.etiqueta.equalsIgnoreCase(texto)) return r;
        }
        throw new IllegalArgumentException("Rol no válido: " + texto);
    }
}
