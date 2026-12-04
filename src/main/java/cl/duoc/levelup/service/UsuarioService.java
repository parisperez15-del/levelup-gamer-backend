package cl.duoc.levelup.service;

import cl.duoc.levelup.dto.UsuarioDtos.UsuarioRequest;
import cl.duoc.levelup.dto.UsuarioDtos.UsuarioResponse;
import cl.duoc.levelup.exception.ApiException;
import cl.duoc.levelup.model.Rol;
import cl.duoc.levelup.model.Usuario;
import cl.duoc.levelup.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return repo.findAll().stream().map(UsuarioResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorRun(String run) {
        return repo.findByRun(Validaciones.limpiarRun(run))
                .orElseThrow(() -> ApiException.noEncontrado("Usuario no encontrado"));
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorCorreo(String correo) {
        return repo.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> ApiException.noEncontrado("Usuario no encontrado"));
    }

    @Transactional
    public Usuario crear(UsuarioRequest req, Rol rolForzado) {
        String run = Validaciones.limpiarRun(req.run());
        validarComunes(req, run);
        if (!Validaciones.contrasenaValida(req.contrasena()))
            throw ApiException.invalido("La contraseña debe tener entre 4 y 10 caracteres");
        if (repo.existsByRun(run)) throw ApiException.conflicto("El RUN ya está registrado");
        if (repo.existsByCorreoIgnoreCase(req.correo())) throw ApiException.conflicto("El correo ya está registrado");

        Usuario u = new Usuario();
        u.setRun(run);
        copiarDatos(req, u);
        u.setRol(rolForzado != null ? rolForzado : Rol.desdeTexto(req.tipoUsuario()));
        u.setContrasena(encoder.encode(req.contrasena()));
        return repo.save(u);
    }

    @Transactional
    public Usuario actualizar(String runRuta, UsuarioRequest req, String correoActual) {
        Usuario u = buscarPorRun(runRuta);
        validarComunes(req, u.getRun());
        repo.findByCorreoIgnoreCase(req.correo())
                .filter(otro -> !otro.getId().equals(u.getId()))
                .ifPresent(otro -> { throw ApiException.conflicto("El correo ya está registrado"); });

        Rol nuevoRol = Rol.desdeTexto(req.tipoUsuario());
        if (u.getCorreo().equalsIgnoreCase(correoActual) && nuevoRol != Rol.ADMINISTRADOR)
            throw ApiException.invalido("No puedes quitarte tu propio rol de Administrador");

        copiarDatos(req, u);
        u.setRol(nuevoRol);
        if (req.contrasena() != null && !req.contrasena().isBlank()) {
            if (!Validaciones.contrasenaValida(req.contrasena()))
                throw ApiException.invalido("La contraseña debe tener entre 4 y 10 caracteres");
            u.setContrasena(encoder.encode(req.contrasena()));
        }
        return repo.save(u);
    }

    @Transactional
    public void eliminar(String run, String correoActual) {
        Usuario u = buscarPorRun(run);
        if (u.getCorreo().equalsIgnoreCase(correoActual))
            throw ApiException.invalido("No puedes eliminar tu propia cuenta");
        repo.delete(u);
    }

    private void validarComunes(UsuarioRequest req, String run) {
        if (!Validaciones.runValido(run)) throw ApiException.invalido("RUN inválido");
        if (!Validaciones.correoPermitido(req.correo()))
            throw ApiException.invalido("Solo se permiten correos @duoc.cl, @profesor.duoc.cl o @gmail.com");
    }

    private void copiarDatos(UsuarioRequest req, Usuario u) {
        u.setNombre(req.nombre().trim());
        u.setApellidos(req.apellidos().trim());
        u.setCorreo(req.correo().trim().toLowerCase());
        u.setRegion(req.region());
        u.setComuna(req.comuna());
        u.setDireccion(req.direccion().trim());
    }
}
