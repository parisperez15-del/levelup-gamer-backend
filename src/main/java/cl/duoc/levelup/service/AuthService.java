package cl.duoc.levelup.service;

import cl.duoc.levelup.dto.AuthDtos.AuthResponse;
import cl.duoc.levelup.dto.AuthDtos.LoginRequest;
import cl.duoc.levelup.dto.UsuarioDtos.UsuarioRequest;
import cl.duoc.levelup.dto.UsuarioDtos.UsuarioResponse;
import cl.duoc.levelup.model.Rol;
import cl.duoc.levelup.model.Usuario;
import cl.duoc.levelup.repository.UsuarioRepository;
import cl.duoc.levelup.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final UsuarioService usuarioService;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UsuarioRepository usuarios, UsuarioService usuarioService, PasswordEncoder encoder, JwtService jwt) {
        this.usuarios = usuarios;
        this.usuarioService = usuarioService;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public AuthResponse login(LoginRequest req) {
        Usuario u = usuarios.findByCorreoIgnoreCase(req.correo().trim())
                .filter(x -> encoder.matches(req.contrasena(), x.getContrasena()))
                .orElseThrow(() -> new BadCredentialsException("credenciales"));
        return respuesta(u);
    }

    public AuthResponse renovar(String correo) {
        Usuario u = usuarios.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new BadCredentialsException("usuario"));
        return respuesta(u);
    }

    public AuthResponse registrar(UsuarioRequest req) {
        return respuesta(usuarioService.crear(req, Rol.CLIENTE));
    }

    private AuthResponse respuesta(Usuario u) {
        String token = jwt.generarToken(u);
        long expira = System.currentTimeMillis() + jwt.getExpiracionMs();
        return new AuthResponse(token, "Bearer", expira, UsuarioResponse.desde(u));
    }
}
