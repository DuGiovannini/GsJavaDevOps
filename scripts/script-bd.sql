-- =============================================================================
-- Script de Banco de Dados - Portal Admin
-- Azure SQL Database
-- =============================================================================
-- 
-- Este script contém exemplos de estruturas de tabelas para o Portal Admin.
-- Execute este script no banco de dados criado pelo script-infra.sh
-- 
-- IMPORTANTE: 
-- - O Spring Boot com JPA pode criar as tabelas automaticamente se 
--   SPRING_JPA_HIBERNATE_DDL_AUTO=update estiver configurado
-- - Este script serve como referência e para casos onde você queira 
--   criar manualmente as estruturas
-- =============================================================================

-- Exemplo de tabela de Usuários
-- (Ajuste conforme suas entidades JPA)
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[usuario]') AND type in (N'U'))
BEGIN
    CREATE TABLE usuario (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        username NVARCHAR(100) NOT NULL UNIQUE,
        password NVARCHAR(255) NOT NULL,
        email NVARCHAR(255),
        enabled BIT NOT NULL DEFAULT 1,
        created_at DATETIME2 DEFAULT GETDATE(),
        updated_at DATETIME2 DEFAULT GETDATE()
    );
    
    PRINT 'Tabela usuario criada com sucesso';
END
ELSE
BEGIN
    PRINT 'Tabela usuario já existe';
END
GO

-- Exemplo de tabela de Dicas
-- (Ajuste conforme suas entidades JPA)
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[dica]') AND type in (N'U'))
BEGIN
    CREATE TABLE dica (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        titulo NVARCHAR(255) NOT NULL,
        conteudo NVARCHAR(MAX),
        categoria NVARCHAR(100),
        status NVARCHAR(50) DEFAULT 'PENDENTE',
        created_at DATETIME2 DEFAULT GETDATE(),
        updated_at DATETIME2 DEFAULT GETDATE()
    );
    
    PRINT 'Tabela dica criada com sucesso';
END
ELSE
BEGIN
    PRINT 'Tabela dica já existe';
END
GO

-- =============================================================================
-- NOTAS:
-- =============================================================================
-- 
-- 1. O Spring Boot JPA pode criar automaticamente as tabelas se você usar:
--    spring.jpa.hibernate.ddl-auto=update
-- 
-- 2. Para executar este script no Azure SQL Database:
--    - Use Azure Portal > SQL Database > Query Editor
--    - Ou use Azure Data Studio
--    - Ou use sqlcmd via linha de comando
-- 
-- 3. Ajuste as estruturas conforme suas entidades JPA (@Entity)
-- 
-- =============================================================================

