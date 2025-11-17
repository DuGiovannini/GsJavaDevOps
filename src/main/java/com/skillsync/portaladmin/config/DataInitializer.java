package com.skillsync.portaladmin.config;

import com.skillsync.portaladmin.model.Usuario;
import com.skillsync.portaladmin.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Inicializa dados padrão no banco de dados H2.
 * Cria um usuário admin para facilitar a demonstração.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Override
    public void run(String... args) throws Exception {
        // Verificar se já existe um usuário admin
        if (usuarioRepository.findByEmail("admin@skillsync.com").isEmpty()) {
            // Criar usuário admin padrão
            Usuario admin = new Usuario();
            admin.setId(1L);
            admin.setNome("Administrador");
            admin.setEmail("admin@skillsync.com");
            // Senha: admin123
            admin.setSenha(passwordEncoder.encode("admin123"));
            admin.setRole("ROLE_ADMIN");
            admin.setDataCriacao(LocalDateTime.now());
            
            usuarioRepository.save(admin);
            System.out.println("========================================");
            System.out.println("Usuário admin criado com sucesso!");
            System.out.println("Email: admin@skillsync.com");
            System.out.println("Senha: admin123");
            System.out.println("========================================");
        }
    }
}

