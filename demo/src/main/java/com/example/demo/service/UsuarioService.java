package com.example.demo.service;

import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    @PostConstruct
    public void init() {
        if (usuarioRepository.count() == 0) {
            Usuario admin = new Usuario();
            admin.setUsername("admin");
            admin.setPassword("123");
            admin.setRole("admin");
            admin.setName("Administrador del Sistema");
            usuarioRepository.save(admin);
        }
    }

    public List<Usuario> getAllUsuarios() {
        return usuarioRepository.findAll();
    }

    public Usuario createUsuario(Usuario usuario) {
        if (usuarioRepository.findByUsername(usuario.getUsername()).isPresent()) {
            throw new RuntimeException("El nombre de usuario ya existe.");
        }
        return usuarioRepository.save(usuario);
    }

    public Usuario updateUsuario(Long id, Usuario usuarioParams) {
        Usuario existing = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!existing.getUsername().equals(usuarioParams.getUsername()) &&
                usuarioRepository.findByUsername(usuarioParams.getUsername()).isPresent()) {
            throw new RuntimeException("El nombre de usuario ya está tomado.");
        }

        existing.setUsername(usuarioParams.getUsername());
        if (usuarioParams.getPassword() != null && !usuarioParams.getPassword().isEmpty()) {
            existing.setPassword(usuarioParams.getPassword());
        }
        existing.setRole(usuarioParams.getRole());
        existing.setName(usuarioParams.getName());
        existing.setPhone(usuarioParams.getPhone());

        return usuarioRepository.save(existing);
    }

    public void deleteUsuario(Long id) {
        usuarioRepository.deleteById(id);
    }

    public Optional<Usuario> login(String username, String password) {
        return usuarioRepository.findByUsername(username)
                .filter(u -> u.getPassword().equals(password));
    }
}
