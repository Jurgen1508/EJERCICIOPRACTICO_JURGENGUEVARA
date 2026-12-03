package Cine_luciernaga.demo.serviceimpl;

import Cine_luciernaga.demo.domain.Rol;
import Cine_luciernaga.demo.domain.Usuario;
import Cine_luciernaga.demo.repository.RolRepository;
import Cine_luciernaga.demo.repository.UsuarioRepository;
import Cine_luciernaga.demo.service.UsuarioService;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository,
            RolRepository rolRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Rol> listarRoles() {
        return rolRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> consultarUsuario(Long id) {
        return usuarioRepository.findById(id);
    }

    @Override
    @Transactional
    public void guardarUsuario(Long id, String nombre, String email,
            String clave, Long rolId) {
        if (rolId == null) {
            throw new IllegalArgumentException("Seleccioná un rol.");
        }

        Rol rol = rolRepository.findById(rolId)
                .orElseThrow(() -> new IllegalArgumentException("El rol seleccionado no existe."));

        Usuario cuenta = id == null ? new Usuario() : buscarUsuario(id);
        guardarCuenta(cuenta, nombre, email, clave, rol);
    }

    @Override
    @Transactional
    public void desactivarUsuario(Long id) {
        Usuario cuenta = buscarUsuario(id);
        cuenta.setActivo(false);
        usuarioRepository.save(cuenta);
    }

    @Override
    @Transactional
    public void registrarUsuario(String nombre, String email, String clave) {
        Rol rolUsuario = rolRepository.findByNombre("USUARIO")
                .orElseThrow(() -> new IllegalStateException(
                        "No se encontró el rol USUARIO."));

        guardarCuenta(new Usuario(), nombre, email, clave, rolUsuario);
    }

    private void guardarCuenta(Usuario cuenta, String nombre, String email,
            String clave, Rol rol) {
        if (nombre == null || nombre.isBlank() || nombre.strip().length() > 150) {
            throw new IllegalArgumentException("Ingresá un nombre de hasta 150 caracteres.");
        }

        if (email == null || email.strip().length() > 200
                || !email.strip().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException("Ingresá un correo válido.");
        }

        String correo = email.strip().toLowerCase(Locale.ROOT);
        boolean cambiaCorreo = cuenta.getEmail() == null
                || !correo.equalsIgnoreCase(cuenta.getEmail());

        if (cambiaCorreo && usuarioRepository.existsByEmail(correo)) {
            throw new IllegalArgumentException("Ese correo ya está registrado.");
        }

        boolean hayClaveNueva = clave != null && !clave.isBlank();

        if (cuenta.getId() == null && !hayClaveNueva) {
            throw new IllegalArgumentException("Ingresá una contraseña.");
        }

        if (hayClaveNueva) {
            if (clave.getBytes(StandardCharsets.UTF_8).length > 72) {
                throw new IllegalArgumentException("La contraseña es demasiado larga.");
            }
            cuenta.setPassword(passwordEncoder.encode(clave));
        }

        cuenta.setNombre(nombre.strip());
        cuenta.setEmail(correo);
        cuenta.setRol(rol);
        usuarioRepository.save(cuenta);
    }

    private Usuario buscarUsuario(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el usuario solicitado."));
    }
}