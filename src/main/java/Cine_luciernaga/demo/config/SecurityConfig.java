package Cine_luciernaga.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
       http.authorizeHttpRequests(permisos -> permisos
        .requestMatchers("/", "/cartelera", "/contacto", "/registro",
                "/trailer.html", "/css/**", "/js/**", "/webjars/**").permitAll()
        .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
        .requestMatchers("/reservas", "/reservas/**").hasRole("USUARIO")
        .anyRequest().authenticated()
);
                http.formLogin(login -> login
        .loginPage("/login")
        .loginProcessingUrl("/login")
        .failureUrl("/login?error")

  
                .successHandler((solicitud, respuesta, autenticacion) -> {
                    boolean esAdministrador = autenticacion.getAuthorities()
                            .stream()
                            .anyMatch(autoridad ->
                                    autoridad.getAuthority().equals("ROLE_ADMIN"));

                    String destino = esAdministrador ? "/admin" : "/cartelera";
                    respuesta.sendRedirect(solicitud.getContextPath() + destino);
                })
                .permitAll()
        );

        http.logout(salida -> salida.logoutSuccessUrl("/").permitAll());
http.headers(encabezados ->
        encabezados.frameOptions(marcos -> marcos.sameOrigin()));
        return http.build();
    }
}