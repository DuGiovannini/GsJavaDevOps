package com.skillsync.portaladmin.listener;

import com.skillsync.portaladmin.model.Dica;
import com.skillsync.portaladmin.model.Usuario;
import com.skillsync.portaladmin.repository.DicaRepository;
import com.skillsync.portaladmin.repository.UsuarioRepository;
import com.skillsync.portaladmin.service.AiService;
import com.skillsync.portaladmin.service.DicaService;
import com.skillsync.portaladmin.service.MensageriaService.PedidoDicaMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class DicaListener {

    private static final Logger logger = LoggerFactory.getLogger(DicaListener.class);

    private final AiService aiService;
    private final UsuarioRepository usuarioRepository;
    private final DicaService dicaService;

    public DicaListener(AiService aiService,
                       UsuarioRepository usuarioRepository,
                       DicaService dicaService) {
        this.aiService = aiService;
        this.usuarioRepository = usuarioRepository;
        this.dicaService = dicaService;
    }

    @Transactional
    @RabbitListener(queues = "${skillsync.queue.dicas}")
    public void processarPedido(PedidoDicaMessage message) {
        try {
            logger.info("Processando pedido de dica: tema={}, usuario={}", 
                       message.tema(), message.emailUsuario());

            Usuario usuario = usuarioRepository.findByEmail(message.emailUsuario())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Usuário não encontrado para o email: " + message.emailUsuario()));

            String conteudo = aiService.gerarDica(message.tema());

            Dica dica = new Dica();
            dica.setTitulo(message.tema());
            dica.setConteudo(conteudo);
            dica.setDataGeracao(LocalDateTime.now());
            dica.setUsuario(usuario);

            dicaService.salvarDica(dica);

            logger.info("Dica processada e salva com sucesso: id={}, tema={}", 
                       dica.getId(), message.tema());
        } catch (Exception e) {
            logger.error("Erro ao processar pedido de dica: tema={}, usuario={}", 
                        message.tema(), message.emailUsuario(), e);
            throw new RuntimeException("Erro ao processar pedido de dica", e);
        }
    }
}

