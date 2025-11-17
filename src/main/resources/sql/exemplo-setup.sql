-- =====================================================
-- Script de Exemplo para Setup do Portal Admin
-- =====================================================
-- Este script demonstra como configurar um usuário ADMIN
-- IMPORTANTE: Ajuste conforme seu ambiente

-- 1. Criar Sequence para Dicas (se não existir)
CREATE SEQUENCE DICA_SEQ
    START WITH 1
    INCREMENT BY 1
    NOCACHE
    NOCYCLE;

-- 2. Criar Tabela de Dicas (se não existir)
-- Nota: Ajuste os tipos de dados conforme seu schema
CREATE TABLE T_GS_DICAS_IA (
    id_dica NUMBER PRIMARY KEY,
    ds_titulo VARCHAR2(500),
    ds_conteudo CLOB,
    dt_geracao DATE,
    id_usuario NUMBER,
    CONSTRAINT fk_dica_usuario FOREIGN KEY (id_usuario) REFERENCES GS_USUARIOS(id_usuario)
);

-- 3. Criar um usuário ADMIN de exemplo
-- IMPORTANTE: A senha abaixo é um exemplo. 
-- Você DEVE gerar o hash BCrypt real antes de inserir.
-- 
-- Para gerar o hash BCrypt, você pode:
-- 1. Usar um gerador online: https://bcrypt-generator.com/
-- 2. Executar este código Java:
--    PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
--    String hash = encoder.encode("suaSenha123");
--    System.out.println(hash);

-- Exemplo de INSERT (SUBSTITUA O HASH DA SENHA!)
/*
INSERT INTO GS_USUARIOS (
    id_usuario,
    nm_usuario,
    ds_email,
    ds_senha,
    fl_role,
    dt_criacao
) VALUES (
    999,  -- Ajuste o ID conforme necessário
    'Administrador',
    'admin@skillsync.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', -- SUBSTITUA com hash real!
    'ROLE_ADMIN',
    SYSDATE
);
*/

-- 4. Verificar usuários existentes
SELECT id_usuario, nm_usuario, ds_email, fl_role, dt_criacao
FROM GS_USUARIOS
WHERE fl_role LIKE '%ADMIN%';

-- 5. Verificar estrutura da tabela de dicas
SELECT * FROM T_GS_DICAS_IA;

-- =====================================================
-- NOTAS IMPORTANTES:
-- =====================================================
-- 1. As senhas devem estar em formato BCrypt
-- 2. O campo fl_role deve conter 'ROLE_ADMIN' (ou começar com ROLE_)
-- 3. Ajuste os tipos de dados conforme seu schema Oracle
-- 4. Este é apenas um script de exemplo - ajuste conforme necessário

