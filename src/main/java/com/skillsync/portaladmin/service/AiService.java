package com.skillsync.portaladmin.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Serviço para gerar dicas usando a API da OpenAI diretamente via REST
 * Esta implementação não depende das classes específicas do Spring AI
 * que podem variar entre versões
 */
@Service
public class AiService {

    private static final Logger logger = LoggerFactory.getLogger(AiService.class);
    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";

    private static final String PROMPT_TEMPLATE = """
            Você é um assistente especializado em orientar freelancers na plataforma SkillSync.
            
            Gere uma dica prática e concisa sobre o tema fornecido.
            
            A resposta deve incluir:
            - Um título claro
            - Conteúdo formatado em markdown
            - Exemplos práticos quando aplicável
            - Linguagem clara e direta
            
            Responda em português brasileiro.
            
            Tema: %s
            """;

    private final String apiKey;
    private final String model;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public AiService(@Value("${spring.ai.openai.api-key:}") String apiKey,
                     @Value("${spring.ai.openai.model:gpt-4o-mini}") String model) {
        this.apiKey = apiKey;
        this.model = model;
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public String gerarDica(String tema) {
        try {
            logger.info("Gerando dica para o tema: {}", tema);
            
            if (apiKey == null || apiKey.isEmpty() || apiKey.equals("your-api-key-here")) {
                logger.warn("API Key da OpenAI não configurada. Retornando conteúdo de exemplo.");
                return gerarConteudoExemplo(tema);
            }

            String prompt = String.format(PROMPT_TEMPLATE, tema);
            
            // Preparar a requisição para a API da OpenAI
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            requestBody.put("messages", List.of(
                Map.of("role", "user", "content", prompt)
            ));
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 2000);

            // Configurar headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            // Fazer a chamada à API
            ResponseEntity<String> response = restTemplate.exchange(
                    OPENAI_API_URL,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            // Extrair o conteúdo da resposta
            JsonNode jsonNode = objectMapper.readTree(response.getBody());
            String resultado = jsonNode
                    .path("choices")
                    .get(0)
                    .path("message")
                    .path("content")
                    .asText();
            
            logger.info("Dica gerada com sucesso para o tema: {}", tema);
            return resultado;
            
        } catch (Exception e) {
            logger.error("Erro ao gerar dica via IA para o tema: " + tema, e);
            
            // Em caso de erro, retornar um conteúdo de exemplo
            logger.warn("Retornando conteúdo de exemplo devido ao erro");
            return gerarConteudoExemplo(tema);
        }
    }

    /**
     * Gera um conteúdo de exemplo quando a API não está disponível
     * Útil para desenvolvimento, testes e demonstrações
     */
    private String gerarConteudoExemplo(String tema) {
        // Gera um conteúdo realista baseado no tema para demonstração
        return String.format("""
            # %s
            
            ## Introdução
            
            Este é um tema fundamental para profissionais que buscam se destacar no mercado atual. Vamos explorar as principais estratégias e práticas recomendadas.
            
            ## Principais Pontos
            
            ### 1. Fundamentos Essenciais
            
            - **Compreensão Profunda**: É crucial entender os conceitos básicos antes de avançar
            - **Prática Constante**: A aplicação prática é fundamental para o aprendizado
            - **Atualização Contínua**: O mercado está em constante evolução
            
            ### 2. Estratégias Práticas
            
            - Desenvolva um plano de ação estruturado
            - Estabeleça metas claras e mensuráveis
            - Monitore seu progresso regularmente
            
            ### 3. Dicas de Implementação
            
            - Comece com projetos pequenos para ganhar experiência
            - Busque feedback de profissionais experientes
            - Documente seu processo de aprendizado
            
            ## Exemplos Práticos
            
            Um exemplo comum é começar com projetos pessoais que permitam aplicar os conceitos aprendidos. Isso ajuda a consolidar o conhecimento e construir um portfólio.
            
            ## Conclusão
            
            O sucesso neste tema requer dedicação, prática constante e uma abordagem estruturada. Com foco e persistência, você pode alcançar resultados significativos.
            
            ---
            *Dica gerada para o tema: %s*
            """, tema, tema);
    }
}

