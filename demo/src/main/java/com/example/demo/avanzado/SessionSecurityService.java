package com.example.demo.avanzado;

import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SessionSecurityService {

    private final UsuarioRepository usuarioRepository;

    public String createSessionToken(Usuario user) {
        // Permitir inicio de sesión múltiple o re-inicio limpiando la sesión anterior

        String token = UUID.randomUUID().toString();
        user.setSesionActiva(token);
        usuarioRepository.save(user);
        return token;
    }

    public void clearSessionToken(Long userId) {
        usuarioRepository.findById(userId).ifPresent(user -> {
            user.setSesionActiva(null);
            usuarioRepository.save(user);
        });
    }
}
