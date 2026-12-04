package cl.duoc.levelup.dto;

import cl.duoc.levelup.model.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class UsuarioDtos {
    private UsuarioDtos() {}

    @Schema(description = "Datos para crear o editar un usuario")
    public record UsuarioRequest(
            @Schema(example = "19011029K") @NotBlank @Size(min = 7, max = 12) String run,
            @Schema(example = "Paris") @NotBlank @Size(max = 50) String nombre,
            @Schema(example = "Pérez") @NotBlank @Size(max = 100) String apellidos,
            @Schema(example = "cliente@gmail.com") @NotBlank @Email @Size(max = 100) String correo,
            @Schema(description = "Obligatoria al crear. Al editar, vacía = no cambiar", example = "clave1")
            @Size(max = 10) String contrasena,
            @Schema(description = "Administrador | Vendedor | Cliente", example = "Cliente") String tipoUsuario,
            @Schema(example = "Región Metropolitana de Santiago") @NotBlank @Size(max = 80) String region,
            @Schema(example = "Maipú") @NotBlank @Size(max = 80) String comuna,
            @Schema(example = "Av. Pajaritos 1234") @NotBlank @Size(max = 300) String direccion) {}

    @Schema(description = "Usuario sin datos sensibles")
    public record UsuarioResponse(
            Long id, String run, String nombre, String apellidos, String correo,
            @Schema(example = "Cliente") String tipoUsuario,
            String region, String comuna, String direccion) {

        public static UsuarioResponse desde(Usuario u) {
            return new UsuarioResponse(u.getId(), u.getRun(), u.getNombre(), u.getApellidos(), u.getCorreo(),
                    u.getRol().getEtiqueta(), u.getRegion(), u.getComuna(), u.getDireccion());
        }
    }
}
