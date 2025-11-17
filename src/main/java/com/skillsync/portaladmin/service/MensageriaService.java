package com.skillsync.portaladmin.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class MensageriaService {

    private static final Logger logger = LoggerFactory.getLogger(MensageriaService.class);

    private final RabbitTemplate rabbitTemplate;

    @Value("${skillsync.exchange.dicas}")
    private String exchange;

    @Value("${skillsync.routing-key.dicas}")
    private String routingKey;

    public MensageriaService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publicarPedido(String tema, String emailUsuario) {
        try {
            PedidoDicaMessage message = new PedidoDicaMessage(tema, emailUsuario);
            rabbitTemplate.convertAndSend(exchange, routingKey, message);
            logger.info("Mensagem enviada para a fila: tema={}, usuario={}", tema, emailUsuario);
        } catch (Exception e) {
            logger.error("Erro ao enviar mensagem para a fila RabbitMQ. RabbitMQ pode não estar disponível.", e);
            // Propaga a exceção para que o DicaService possa processar de forma síncrona
            throw new RuntimeException("RabbitMQ não disponível", e);
        }
    }

    public record PedidoDicaMessage(String tema, String emailUsuario) {
    }
}

