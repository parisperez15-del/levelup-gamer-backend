package cl.duoc.levelup.controller;

import cl.duoc.levelup.dto.AuthDtos.AuthResponse;
import cl.duoc.levelup.dto.AuthDtos.LoginRequest;
import cl.duoc.levelup.dto.UsuarioDtos.UsuarioRequest;
import cl.duoc.levelup.dto.UsuarioDtos.UsuarioResponse;
import cl.duoc.levelup.service.AuthService;
import cl.duoc.levelup.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "1. Autenticación", description = "Login, registro, validación y renovación del token JWT")
public class AuthController {

    private final AuthService auth;
    private final UsuarioService usuarios;

    public AuthController(AuthService auth, UsuarioService usuarios) {
        this.auth = auth;
        this.usuarios = usuarios;
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Iniciar sesión", description = "Devuelve un JWT válido por 8 horas y los datos del usuario.")
    @ApiResponse(responseCode = "200", description = "Login correcto")
    @ApiResponse(responseCode = "401", description = "Correo o contraseña incorrectos")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return auth.login(req);
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirements
    @Operation(summary = "Registrar cliente", description = "Crea una cuenta con rol Cliente y la deja con sesión iniciada (devuelve JWT).")
    @ApiResponse(responseCode = "201", description = "Cuenta creada")
    @ApiResponse(responseCode = "409", description = "RUN o correo ya registrados")
    public AuthResponse registrar(@Valid @RequestBody UsuarioRequest req) {
        return auth.registrar(req);
    }

    @PostMapping("/renovar")
    @Operation(summary = "Renovar token", description = "Con un JWT todavía vigente entrega uno nuevo con 8 horas más. El frontend lo llama solo cuando quedan menos de 10 minutos.")
    @ApiResponse(responseCode = "200", description = "Token renovado")
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o ya expirado")
    public AuthResponse renovar(Authentication authentication) {
        return auth.renovar(authentication.getName());
    }

    @GetMapping("/me")
    @Operation(summary = "Usuario del token", description = "Valida el JWT y devuelve el usuario actual. El frontend lo usa al recargar la página.")
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado")
    public UsuarioResponse yo(Authentication authentication) {
        return UsuarioResponse.desde(usuarios.buscarPorCorreo(authentication.getName()));
    }
}
