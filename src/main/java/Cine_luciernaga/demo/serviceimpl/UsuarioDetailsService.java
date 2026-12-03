package Cine_luciernaga.demo.serviceimpl;

import Cine_luciernaga.demo.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        var cuenta = usuarioRepository.findByEmailAndActivoTrue(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Cuenta activa no encontrada"));

        return User.withUsername(cuenta.getEmail())
                .password(cuenta.getPassword())
                .roles(cuenta.getRol().getNombre())
                .build();
    }
}