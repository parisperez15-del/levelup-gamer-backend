package cl.duoc.levelup.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() {}

    @Schema(description = "Credenciales para iniciar sesión")
    public record LoginRequest(
            @Schema(example = "admin@duoc.cl") @NotBlank @Email String correo,
            @Schema(example = "admin123") @NotBlank @Size(min = 4, max = 10) String contrasena) {}

    @Schema(description = "Respuesta del login/registro: token JWT y datos del usuario")
    public record AuthResponse(
            @Schema(description = "Token JWT para el header Authorization: Bearer <token>") String token,
            @Schema(example = "Bearer") String tipo,
            @Schema(description = "Momento de expiración en milisegundos (epoch)") long expiraEn,
            UsuarioDtos.UsuarioResponse usuario) {}
}
