package com.mucraft;

import com.mucraft.modelo.Usuario;
import com.mucraft.modelo.UsuarioId;
import com.mucraft.repositorio.EstadoUsuarioRepository;
import com.mucraft.repositorio.GeneroRepository;
import com.mucraft.repositorio.RolRepository;
import com.mucraft.repositorio.TipoDocumentoRepository;
import com.mucraft.repositorio.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class MucraftApplication {

    public static void main(String[] args) {
        SpringApplication.run(MucraftApplication.class, args);
    }

    @Bean
    CommandLineRunner crearAdminInicial(
            UsuarioRepository usuarioRepo,
            TipoDocumentoRepository tipoDocRepo,
            GeneroRepository generoRepo,
            RolRepository rolRepo,
            EstadoUsuarioRepository estadoRepo,
            PasswordEncoder passwordEncoder) {
        return args -> {
            UsuarioId idAdmin = new UsuarioId(1, "1095933861");
            if (usuarioRepo.findById(idAdmin).isEmpty()) {
                Usuario admin = new Usuario();
                admin.setId(idAdmin);
                admin.setTipoDocumento(tipoDocRepo.findById(1).orElseThrow());
                admin.setPrimerNombre("Juan");
                admin.setSegundoNombre("David");
                admin.setPrimerApellido("Bernal");
                admin.setSegundoApellido("Sanabria");
                admin.setGenero(generoRepo.findById(1).orElseThrow());
                admin.setCorreo("admin@mucraft.com");
                admin.setTelefono("3000000000");
                admin.setContrasenaHash(passwordEncoder.encode("Mucraft2026*"));
                admin.setRol(rolRepo.findById(1).orElseThrow());
                admin.setEstado(estadoRepo.findById(1).orElseThrow());
                usuarioRepo.save(admin);
            }
        };
    }
}