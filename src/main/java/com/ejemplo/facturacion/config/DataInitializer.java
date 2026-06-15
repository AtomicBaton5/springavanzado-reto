package com.ejemplo.facturacion.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.ejemplo.facturacion.entities.Usuario;
import com.ejemplo.facturacion.repositories.UsuarioRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (usuarioRepository.count() == 0) {
            Usuario usuario = new Usuario();
            usuario.setId(1);
            usuario.setNombreUsuario("developer");
            usuario.setContrasena(passwordEncoder.encode("12345"));
            usuario.setAutoridad("ROLE_USER");
            usuarioRepository.save(usuario);
            System.out.println("Usuario developer creado correctamente.");
        }
    }
}