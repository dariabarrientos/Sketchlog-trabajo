package com.sketchlog.service;

import com.sketchlog.dto.AuthResponse;
import com.sketchlog.dto.LoginRequest;
import com.sketchlog.dto.RegisterRequest;
import com.sketchlog.entity.Usuario;
import com.sketchlog.exception.ConflictoException;
import com.sketchlog.exception.RecursoNoEncontradoException;
import com.sketchlog.repository.UsuarioRepository;
import com.sketchlog.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public AuthResponse registrar(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();

        if (usuarioRepository.existsByEmail(email)) {
            throw new ConflictoException("Ya existe un usuario registrado con ese email");
        }

        Usuario usuario = new Usuario(
                request.nombre().trim(),
                email,
                passwordEncoder.encode(request.password()) // se guarda encriptada
        );
        usuarioRepository.save(usuario);

        return new AuthResponse(jwtService.generarToken(email), "Bearer", usuario.getNombre(), email);
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        // Si las credenciales son incorrectas lanza BadCredentialsException (-> 401)
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password()));

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        return new AuthResponse(jwtService.generarToken(email), "Bearer", usuario.getNombre(), email);
    }
}
