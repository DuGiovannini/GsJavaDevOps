# Portal Admin - SkillSync

Portal administrativo para gestão de dicas de reskilling na plataforma SkillSync.

## Tecnologias

- **Spring Boot 3.2.0**
- **Spring Security** - Autenticação e autorização
- **Spring Data JPA** - Persistência com Oracle
- **Thymeleaf** - Templates HTML
- **RabbitMQ** - Mensageria assíncrona
- **Spring AI** - Integração com OpenAI
- **Caffeine Cache** - Cache de performance
- **Bean Validation** - Validação de formulários
- **i18n** - Suporte multilíngue (pt-BR, en-US)

## Estrutura do Projeto

```
src/
├── main/
│   ├── java/com/skillsync/portaladmin/
│   │   ├── config/          # Configurações (Security, Cache, RabbitMQ, AI, i18n)
│   │   ├── controller/      # Controllers MVC
│   │   ├── dto/             # Data Transfer Objects
│   │   ├── exception/       # Exception Handlers
│   │   ├── listener/        # RabbitMQ Listeners
│   │   ├── model/           # Entidades JPA
│   │   ├── repository/      # Spring Data Repositories
│   │   ├── security/        # Configurações de Segurança
│   │   └── service/         # Lógica de Negócio
│   └── resources/
│       ├── application.yml  # Configurações da aplicação
│       ├── messages*.properties  # Arquivos i18n
│       ├── templates/       # Templates Thymeleaf
│       └── static/          # Arquivos estáticos (CSS, JS)
```

## Pré-requisitos

- Java 17+
- Maven 3.6+
- Oracle Database
- RabbitMQ Server

## Configuração

### 1. Variáveis de Ambiente

Configure as seguintes variáveis de ambiente ou edite o `application.yml`:

```bash
# Banco de Dados Oracle
DB_HOST=localhost
DB_PORT=1521
DB_SID=XE
DB_USERNAME=system
DB_PASSWORD=password

# RabbitMQ
RABBIT_HOST=localhost
RABBIT_PORT=8080
RABBIT_USER=guest
RABBIT_PASSWORD=guest
RABBIT_VHOST=/

# Spring AI (OpenAI)
SPRING_AI_API_KEY=your-openai-api-key
SPRING_AI_MODEL=gpt-4o-mini

# Servidor
SERVER_PORT=8080
```

### 2. Compilar e Executar

```bash
# Compilar
mvn clean install

# Executar
mvn spring-boot:run

# Ou executar o JAR
java -jar target/portal-admin-1.0.0.jar
```

## Uso

1. Acesse `http://localhost:8080/login`
2. Faça login com usuário que possui `fl_role = 'ROLE_ADMIN'`
3. No painel admin, preencha o tema da dica e clique em "Gerar"
4. A solicitação é enfileirada no RabbitMQ
5. O listener processa assincronamente:
   - Chama Spring AI para gerar o conteúdo
   - Salva a dica no banco de dados
6. Atualize a página para ver a dica gerada

## Funcionalidades

- ✅ Autenticação via Spring Security
- ✅ Autorização baseada em roles (ROLE_ADMIN)
- ✅ Formulário de geração de dicas com validação
- ✅ Mensageria assíncrona (RabbitMQ)
- ✅ Integração com Spring AI (OpenAI)
- ✅ Cache de consultas (Caffeine)
- ✅ Paginação de resultados
- ✅ Internacionalização (pt-BR, en-US)
- ✅ Tratamento global de exceções
- ✅ Interface responsiva (Thymeleaf + CSS)


### Azure App Service

1. Configure as variáveis de ambiente no Azure Portal
2. Configure o build Maven no pipeline
3. Deploy do JAR gerado


## Licença

Copyright © 2025 SkillSync

