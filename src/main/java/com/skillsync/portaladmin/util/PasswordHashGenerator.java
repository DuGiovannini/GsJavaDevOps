package com.skillsync.portaladmin.util;

import org.springframework.security.crypto.factory.PasswordEncoderFactories;

/**
 * Classe utilitária para gerar hashes BCrypt de senhas.
 * 
 * USO:
 * Execute este método main para gerar o hash de uma senha.
 * Copie o hash gerado e use no INSERT do banco de dados.
 * 
 * Exemplo:
 * - Senha: "admin123"
 * - Hash gerado: "$2a$10$..."
 * - Use o hash no INSERT: INSERT INTO GS_USUARIOS (..., ds_senha, ...) VALUES (..., '$2a$10$...', ...);
 */
public class PasswordHashGenerator {

    public static void main(String[] args) {
        String senha = "admin123"; // Altere para a senha desejada
        
        var encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        String hash = encoder.encode(senha);
        
        System.out.println("========================================");
        System.out.println("SENHA: " + senha);
        System.out.println("HASH BCrypt: " + hash);
        System.out.println("========================================");
        System.out.println();
        System.out.println("Use este hash no INSERT do banco de dados:");
        System.out.println("ds_senha = '" + hash + "'");
        System.out.println();
        
        // Teste de verificação
        boolean matches = encoder.matches(senha, hash);
        System.out.println("Verificação: " + (matches ? "✓ OK" : "✗ ERRO"));
    }
}

