# Configuração Azure - Portal Admin

Este documento explica como configurar a aplicação Java Spring Boot para funcionar com os recursos Azure provisionados pelo `script-infra.sh`.

## 📋 Índice

1. [Configuração do application.yml](#configuração-do-applicationyml)
2. [Dependências do pom.xml](#dependências-do-pomxml)
3. [Variáveis de Ambiente no Azure](#variáveis-de-ambiente-no-azure)
4. [Executando o Script de Infraestrutura](#executando-o-script-de-infraestrutura)
5. [Configurando a Pipeline CI/CD](#configurando-a-pipeline-cicd)

---

## 🔧 Configuração do application.yml

Como sua aplicação usa `application.yml` (não `application.properties`), você deve configurar da seguinte forma para ler variáveis de ambiente do Azure:

### Opção 1: Usar Variáveis de Ambiente (Recomendado)

O script `script-infra.sh` já configura as variáveis de ambiente no Azure Web App. Você precisa ajustar seu `application.yml` para usar essas variáveis:

```yaml
spring:
  datasource:
    # Azure SQL Database - lê das variáveis de ambiente configuradas no Web App
    url: ${SPRING_DATASOURCE_URL}
    username: ${SPRING_DATASOURCE_USERNAME}
    password: ${SPRING_DATASOURCE_PASSWORD}
    driver-class-name: ${SPRING_DATASOURCE_DRIVER_CLASS_NAME:com.microsoft.sqlserver.jdbc.SQLServerDriver}
    hikari:
      maximum-pool-size: 10
      minimum-idle: 2
      connection-timeout: 30000

  jpa:
    hibernate:
      # Use 'update' para produção (cria/atualiza tabelas automaticamente)
      # Use 'validate' se preferir criar tabelas manualmente
      ddl-auto: ${SPRING_JPA_HIBERNATE_DDL_AUTO:update}
    properties:
      hibernate:
        dialect: ${SPRING_JPA_PROPERTIES_HIBERNATE_DIALECT:org.hibernate.dialect.SQLServerDialect}
        format_sql: true
        show_sql: false
    open-in-view: false

server:
  port: ${SERVER_PORT:8080}
```

### Opção 2: Configuração Híbrida (Desenvolvimento + Produção)

Você pode manter o H2 para desenvolvimento local e usar Azure SQL em produção:

```yaml
spring:
  datasource:
    # Em desenvolvimento: usa H2 (quando variáveis não estão definidas)
    # Em produção (Azure): usa variáveis de ambiente
    url: ${SPRING_DATASOURCE_URL:jdbc:h2:mem:skillsync;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE}
    username: ${SPRING_DATASOURCE_USERNAME:sa}
    password: ${SPRING_DATASOURCE_PASSWORD:}
    driver-class-name: ${SPRING_DATASOURCE_DRIVER_CLASS_NAME:org.h2.Driver}
    hikari:
      maximum-pool-size: 10
      minimum-idle: 2
      connection-timeout: 30000

  jpa:
    hibernate:
      ddl-auto: ${SPRING_JPA_HIBERNATE_DDL_AUTO:create-drop}
    properties:
      hibernate:
        dialect: ${SPRING_JPA_PROPERTIES_HIBERNATE_DIALECT:org.hibernate.dialect.H2Dialect}
        format_sql: true
        show_sql: false
    open-in-view: false

  # H2 Console (apenas em desenvolvimento)
  h2:
    console:
      enabled: ${H2_CONSOLE_ENABLED:true}
      path: /h2-console
```

**Nota:** O Spring Boot usa a sintaxe `${VAR_NAME:default_value}` onde:
- `VAR_NAME` é o nome da variável de ambiente
- `default_value` é o valor usado se a variável não existir

---

## 📦 Dependências do pom.xml

Para usar **Azure SQL Database** (SQL Server), você precisa adicionar a dependência do driver JDBC do SQL Server.

### Driver JDBC para Azure SQL Database (SQL Server)

Adicione a seguinte dependência no seu `pom.xml`:

```xml
<!-- Microsoft SQL Server JDBC Driver (para Azure SQL Database) -->
<dependency>
    <groupId>com.microsoft.sqlserver</groupId>
    <artifactId>mssql-jdbc</artifactId>
    <scope>runtime</scope>
</dependency>
```

**Localização no pom.xml:** Adicione dentro da seção `<dependencies>`, por exemplo, após a dependência do H2:

```xml
<dependencies>
    <!-- ... outras dependências ... -->
    
    <!-- H2 Database (para desenvolvimento/demo) -->
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <scope>runtime</scope>
    </dependency>

    <!-- Microsoft SQL Server JDBC Driver (para Azure SQL Database) -->
    <dependency>
        <groupId>com.microsoft.sqlserver</groupId>
        <artifactId>mssql-jdbc</artifactId>
        <scope>runtime</scope>
    </dependency>
    
    <!-- ... resto das dependências ... -->
</dependencies>
```

### Alternativa: PostgreSQL Flexible Server

Se preferir usar **PostgreSQL** ao invés de SQL Server, use:

```xml
<!-- PostgreSQL JDBC Driver (para Azure PostgreSQL Flexible Server) -->
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

E ajuste o `application.yml`:

```yaml
spring:
  datasource:
    url: ${SPRING_DATASOURCE_URL:jdbc:postgresql://SERVER.postgres.database.azure.com:5432/DATABASE}
    username: ${SPRING_DATASOURCE_USERNAME}
    password: ${SPRING_DATASOURCE_PASSWORD}
    driver-class-name: org.postgresql.Driver
  jpa:
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
```

**Nota:** Se usar PostgreSQL, você precisará ajustar o `script-infra.sh` para criar um PostgreSQL Flexible Server ao invés de Azure SQL.

---

## 🔐 Variáveis de Ambiente no Azure

O script `script-infra.sh` configura automaticamente as seguintes variáveis de ambiente no Azure Web App:

| Variável | Descrição | Exemplo |
|----------|-----------|---------|
| `SPRING_DATASOURCE_URL` | Connection string JDBC completa | `jdbc:sqlserver://...` |
| `SPRING_DATASOURCE_USERNAME` | Usuário do banco de dados | `sqladmin` |
| `SPRING_DATASOURCE_PASSWORD` | Senha do banco de dados | `***` |
| `SPRING_DATASOURCE_DRIVER_CLASS_NAME` | Driver JDBC | `com.microsoft.sqlserver.jdbc.SQLServerDriver` |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | Estratégia de criação de tabelas | `update` |
| `SPRING_JPA_PROPERTIES_HIBERNATE_DIALECT` | Dialeto Hibernate | `org.hibernate.dialect.SQLServerDialect` |
| `SERVER_PORT` | Porta do servidor | `8080` |

### Verificar/Editar Variáveis no Azure Portal

1. Acesse [Azure Portal](https://portal.azure.com)
2. Navegue até seu **Web App**
3. Vá em **Configuration** > **Application settings**
4. Você verá todas as variáveis configuradas

---

## 🚀 Executando o Script de Infraestrutura

### Pré-requisitos

1. **Azure CLI instalado:**
   ```bash
   # Windows (PowerShell)
   winget install -e --id Microsoft.AzureCLI
   
   # Ou baixe de: https://docs.microsoft.com/cli/azure/install-azure-cli
   ```

2. **Login no Azure:**
   ```bash
   az login
   ```

3. **Dar permissão de execução ao script (Linux/Mac/Git Bash):**
   ```bash
   chmod +x script-infra.sh
   ```

### Executar o Script

```bash
# No Git Bash ou WSL (Windows)
./script-infra.sh

# Ou no PowerShell
bash script-infra.sh
```

### Ajustar Configurações

Antes de executar, edite as variáveis no início do `script-infra.sh`:

```bash
RESOURCE_GROUP="rg-portal-admin-prod"
LOCATION="brazilsouth"
SQL_ADMIN_PASSWORD="SuaSenhaSegura123!@#"
WEB_APP_NAME="portal-admin-prod-UNIQUE_NAME"
# ... etc
```

**⚠️ IMPORTANTE:**
- O `WEB_APP_NAME` deve ser **único globalmente** no Azure
- O `SQL_SERVER_NAME` também deve ser **único globalmente**
- Use senhas fortes para `SQL_ADMIN_PASSWORD`

---

## 🔄 Configurando a Pipeline CI/CD

### 1. Criar Service Connection no Azure DevOps

1. Acesse seu projeto no **Azure DevOps**
2. Vá em **Project Settings** > **Service connections**
3. Clique em **New service connection**
4. Escolha **Azure Resource Manager**
5. Selecione **Service principal (automatic)**
6. Escolha sua **Subscription** e **Resource Group**
7. Dê um nome (ex: `Azure-Service-Connection`)
8. Clique em **Save**

### 2. Ajustar azure-pipelines.yml

Edite as seguintes variáveis no `azure-pipelines.yml`:

```yaml
variables:
  azureWebAppName: 'portal-admin-prod-REPLACE_WITH_YOUR_APP_NAME'  # ← Nome do seu Web App
  azureResourceGroup: 'rg-portal-admin-prod'  # ← Nome do seu Resource Group
```

E também ajuste o nome da Service Connection:

```yaml
inputs:
  azureSubscription: 'Azure-Service-Connection'  # ← Nome da sua Service Connection
```

### 3. Criar a Pipeline

1. No Azure DevOps, vá em **Pipelines** > **Pipelines**
2. Clique em **New pipeline**
3. Escolha **Azure Repos Git** (ou GitHub, conforme seu repositório)
4. Selecione seu repositório
5. Escolha **Existing Azure Pipelines YAML file**
6. Selecione o arquivo `azure-pipelines.yml` na branch `main`
7. Clique em **Run**

---

## ✅ Checklist de Deploy

- [ ] Azure CLI instalado e logado (`az login`)
- [ ] Script `script-infra.sh` executado com sucesso
- [ ] Dependência `mssql-jdbc` adicionada no `pom.xml`
- [ ] `application.yml` configurado para usar variáveis de ambiente
- [ ] Service Connection criada no Azure DevOps
- [ ] `azure-pipelines.yml` ajustado com nomes corretos
- [ ] Pipeline criada e executada com sucesso
- [ ] Web App acessível em `https://SEU-WEB-APP.azurewebsites.net`

---

## 🆘 Troubleshooting

### Erro: "Web App não consegue conectar ao banco"

- Verifique se a regra de firewall `AllowAzureServices` foi criada
- Verifique as credenciais nas variáveis de ambiente do Web App
- Verifique se o banco de dados está ativo

### Erro: "Driver não encontrado"

- Verifique se a dependência `mssql-jdbc` está no `pom.xml`
- Execute `mvn clean package` localmente para testar

### Erro: "Pipeline falha no deploy"

- Verifique se a Service Connection está configurada corretamente
- Verifique se o nome do Web App está correto no `azure-pipelines.yml`
- Verifique os logs do Web App no Azure Portal

---

## 📚 Referências

- [Azure Web App para Java](https://docs.microsoft.com/azure/app-service/quickstart-java)
- [Azure SQL Database](https://docs.microsoft.com/azure/azure-sql/database/)
- [Spring Boot Externalized Configuration](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.external-config)
- [Azure DevOps Pipelines](https://docs.microsoft.com/azure/devops/pipelines/)

