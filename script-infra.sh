#!/bin/bash

# =============================================================================
# Script de Infraestrutura Azure (Infra as Code)
# Provisiona recursos PaaS para aplicação Java Spring Boot
# =============================================================================

set -e  # Para o script em caso de erro

# =============================================================================
# CONFIGURAÇÕES - AJUSTE ESTES VALORES CONFORME NECESSÁRIO
# =============================================================================

# Nome do Resource Group
RESOURCE_GROUP="rg-portal-admin-prod"

# Localização (região do Azure)
LOCATION="brazilsouth"

# Nome do App Service Plan
APP_SERVICE_PLAN="asp-portal-admin-prod"

# Nome do Web App (deve ser único globalmente)
WEB_APP_NAME="portal-admin-prod-$(date +%s)"

# Nome do servidor Azure SQL (deve ser único globalmente)
SQL_SERVER_NAME="sql-portal-admin-$(date +%s)"

# Nome do banco de dados
SQL_DATABASE_NAME="db-portal-admin"

# Credenciais do SQL Server (AJUSTE PARA VALORES SEGUROS!)
SQL_ADMIN_USER="sqladmin"
SQL_ADMIN_PASSWORD="ChangeMe123!@#"

# SKU do App Service Plan (F1=Free, B1=Basic)
APP_SERVICE_PLAN_SKU="F1"

# SKU do Azure SQL Database (Basic, S0, S1, etc.)
SQL_DATABASE_SKU="Basic"

# =============================================================================
# VALIDAÇÕES INICIAIS
# =============================================================================

echo "=========================================="
echo "Iniciando provisionamento de infraestrutura Azure"
echo "=========================================="

# Verifica se Azure CLI está instalado
if ! command -v az &> /dev/null; then
    echo "ERRO: Azure CLI não está instalado."
    echo "Instale em: https://docs.microsoft.com/cli/azure/install-azure-cli"
    exit 1
fi

# Verifica se está logado no Azure
if ! az account show &> /dev/null; then
    echo "ERRO: Não está logado no Azure."
    echo "Execute: az login"
    exit 1
fi

echo "✓ Azure CLI verificado"
echo "✓ Autenticação verificada"
echo ""

# =============================================================================
# 1. CRIAR RESOURCE GROUP
# =============================================================================

echo "=========================================="
echo "1. Criando Resource Group: $RESOURCE_GROUP"
echo "=========================================="

az group create \
    --name "$RESOURCE_GROUP" \
    --location "$LOCATION" \
    --output table

echo "✓ Resource Group criado com sucesso"
echo ""

# =============================================================================
# 2. CRIAR SERVIDOR AZURE SQL E BANCO DE DADOS
# =============================================================================

echo "=========================================="
echo "2. Criando Azure SQL Server: $SQL_SERVER_NAME"
echo "=========================================="

# Criar servidor Azure SQL
az sql server create \
    --resource-group "$RESOURCE_GROUP" \
    --name "$SQL_SERVER_NAME" \
    --location "$LOCATION" \
    --admin-user "$SQL_ADMIN_USER" \
    --admin-password "$SQL_ADMIN_PASSWORD" \
    --output table

echo "✓ SQL Server criado com sucesso"
echo ""

echo "=========================================="
echo "3. Criando Banco de Dados: $SQL_DATABASE_NAME"
echo "=========================================="

# Criar banco de dados
az sql db create \
    --resource-group "$RESOURCE_GROUP" \
    --server "$SQL_SERVER_NAME" \
    --name "$SQL_DATABASE_NAME" \
    --service-objective "$SQL_DATABASE_SKU" \
    --backup-storage-redundancy Local \
    --output table

echo "✓ Banco de dados criado com sucesso"
echo ""

echo "=========================================="
echo "4. Configurando Firewall do SQL Server"
echo "=========================================="

# Permitir acesso de serviços Azure (necessário para Web App acessar o banco)
az sql server firewall-rule create \
    --resource-group "$RESOURCE_GROUP" \
    --server "$SQL_SERVER_NAME" \
    --name "AllowAzureServices" \
    --start-ip-address "0.0.0.0" \
    --end-ip-address "0.0.0.0" \
    --output table

echo "✓ Regra de firewall 'AllowAzureServices' criada"
echo ""

# =============================================================================
# 3. CRIAR APP SERVICE PLAN
# =============================================================================

echo "=========================================="
echo "5. Criando App Service Plan: $APP_SERVICE_PLAN"
echo "=========================================="

az appservice plan create \
    --name "$APP_SERVICE_PLAN" \
    --resource-group "$RESOURCE_GROUP" \
    --location "$LOCATION" \
    --sku "$APP_SERVICE_PLAN_SKU" \
    --is-linux \
    --output table

echo "✓ App Service Plan criado com sucesso"
echo ""

# =============================================================================
# 4. CRIAR WEB APP (APP SERVICE)
# =============================================================================

echo "=========================================="
echo "6. Criando Web App: $WEB_APP_NAME"
echo "=========================================="

# Criar Web App com runtime Java 17
az webapp create \
    --resource-group "$RESOURCE_GROUP" \
    --plan "$APP_SERVICE_PLAN" \
    --name "$WEB_APP_NAME" \
    --runtime "JAVA:17-java17" \
    --output table

echo "✓ Web App criado com sucesso"
echo ""

# =============================================================================
# 5. CONFIGURAR VARIÁVEIS DE AMBIENTE (APP SETTINGS)
# =============================================================================

echo "=========================================="
echo "7. Configurando variáveis de ambiente"
echo "=========================================="

# Construir connection string do Azure SQL
# Formato: jdbc:sqlserver://SERVER.database.windows.net:1433;database=DATABASE;encrypt=true;trustServerCertificate=false;hostNameInCertificate=*.database.windows.net;loginTimeout=30;
SQL_CONNECTION_STRING="jdbc:sqlserver://${SQL_SERVER_NAME}.database.windows.net:1433;database=${SQL_DATABASE_NAME};encrypt=true;trustServerCertificate=false;hostNameInCertificate=*.database.windows.net;loginTimeout=30;"

# Configurar App Settings no Web App
az webapp config appsettings set \
    --resource-group "$RESOURCE_GROUP" \
    --name "$WEB_APP_NAME" \
    --settings \
        "SPRING_DATASOURCE_URL=$SQL_CONNECTION_STRING" \
        "SPRING_DATASOURCE_USERNAME=$SQL_ADMIN_USER" \
        "SPRING_DATASOURCE_PASSWORD=$SQL_ADMIN_PASSWORD" \
        "SPRING_DATASOURCE_DRIVER_CLASS_NAME=com.microsoft.sqlserver.jdbc.SQLServerDriver" \
        "SPRING_JPA_HIBERNATE_DDL_AUTO=update" \
        "SPRING_JPA_PROPERTIES_HIBERNATE_DIALECT=org.hibernate.dialect.SQLServerDialect" \
        "SERVER_PORT=8080" \
    --output table

echo "✓ Variáveis de ambiente configuradas"
echo ""

# =============================================================================
# RESUMO FINAL
# =============================================================================

echo "=========================================="
echo "✓ PROVISIONAMENTO CONCLUÍDO COM SUCESSO!"
echo "=========================================="
echo ""
echo "RESUMO DOS RECURSOS CRIADOS:"
echo "  Resource Group:      $RESOURCE_GROUP"
echo "  SQL Server:          $SQL_SERVER_NAME.database.windows.net"
echo "  Database:            $SQL_DATABASE_NAME"
echo "  App Service Plan:    $APP_SERVICE_PLAN"
echo "  Web App:             $WEB_APP_NAME"
echo "  Web App URL:         https://$WEB_APP_NAME.azurewebsites.net"
echo ""
echo "CREDENCIAIS DO BANCO DE DADOS:"
echo "  Usuário:             $SQL_ADMIN_USER"
echo "  Senha:               $SQL_ADMIN_PASSWORD"
echo ""
echo "PRÓXIMOS PASSOS:"
echo "  1. Execute o script SQL em scripts/script-bd.sql no banco criado"
echo "  2. Configure a pipeline CI/CD (azure-pipelines.yml)"
echo "  3. Faça o deploy da aplicação através da pipeline"
echo ""
echo "IMPORTANTE:"
echo "  - Guarde as credenciais do SQL Server em local seguro"
echo "  - Considere usar Azure Key Vault para senhas em produção"
echo "  - O Web App está configurado para Java 17"
echo ""

