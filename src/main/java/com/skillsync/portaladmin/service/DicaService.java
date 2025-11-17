package com.skillsync.portaladmin.service;

import com.skillsync.portaladmin.dto.DicaRequestDto;
import com.skillsync.portaladmin.model.Dica;
import com.skillsync.portaladmin.model.Usuario;
import com.skillsync.portaladmin.repository.DicaRepository;
import com.skillsync.portaladmin.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class DicaService {

    private static final Logger logger = LoggerFactory.getLogger(DicaService.class);

    private final DicaRepository dicaRepository;
    private final MensageriaService mensageriaService;
    private final AiService aiService;
    private final UsuarioRepository usuarioRepository;
    private final CacheManager cacheManager;

    public DicaService(DicaRepository dicaRepository, 
                      MensageriaService mensageriaService,
                      AiService aiService,
                      UsuarioRepository usuarioRepository,
                      CacheManager cacheManager) {
        this.dicaRepository = dicaRepository;
        this.mensageriaService = mensageriaService;
        this.aiService = aiService;
        this.usuarioRepository = usuarioRepository;
        this.cacheManager = cacheManager;
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "listaDicas", key = "#pageable.pageNumber + '-' + #pageable.pageSize")
    public Page<Dica> listarDicas(Pageable pageable) {
        return dicaRepository.findAll(pageable);
    }

    public void enfileirarPedidoDica(DicaRequestDto dto, String emailUsuario) {
        try {
            // Tenta usar RabbitMQ (assíncrono)
            mensageriaService.publicarPedido(dto.getTema(), emailUsuario);
            logger.info("Pedido enfileirado no RabbitMQ: tema={}, usuario={}", dto.getTema(), emailUsuario);
        } catch (Exception e) {
            // Se RabbitMQ não estiver disponível, processa de forma síncrona
            logger.warn("RabbitMQ não disponível. Processando dica de forma síncrona: tema={}, usuario={}", 
                       dto.getTema(), emailUsuario, e);
            try {
                processarDicaSincronamente(dto.getTema(), emailUsuario);
            } catch (IllegalArgumentException iae) {
                // Re-lança IllegalArgumentException para tratamento específico no controller
                throw iae;
            } catch (Exception ex) {
                // Em caso de erro no processamento síncrono, lança exceção com mensagem clara
                logger.error("Erro ao processar dica de forma síncrona", ex);
                throw new RuntimeException("Erro ao processar pedido de dica: " + ex.getMessage(), ex);
            }
        }
    }

    @Transactional
    public void processarDicaSincronamente(String tema, String emailUsuario) {
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Usuário não encontrado para o email: " + emailUsuario));

        String conteudo = aiService.gerarDica(tema);

        Dica dica = new Dica();
        dica.setTitulo(tema);
        dica.setConteudo(conteudo);
        dica.setDataGeracao(LocalDateTime.now());
        dica.setUsuario(usuario);

        try {
            dicaRepository.save(dica);
            
            // Invalidar cache explicitamente após salvar
            invalidarCacheListaDicas();
            
            logger.info("Dica processada e salva de forma síncrona: id={}, tema={}", dica.getId(), tema);
        } catch (Exception e) {
            logger.error("Erro ao salvar dica no banco de dados: tema={}, usuario={}", 
                        tema, emailUsuario, e);
            throw new RuntimeException("Erro ao salvar dica: " + e.getMessage(), e);
        }
    }
    
    /**
     * Invalida explicitamente o cache de lista de dicas
     */
    private void invalidarCacheListaDicas() {
        try {
            var cache = cacheManager.getCache("listaDicas");
            if (cache != null) {
                cache.clear();
                logger.debug("Cache de lista de dicas invalidado");
            }
        } catch (Exception e) {
            logger.warn("Erro ao invalidar cache de lista de dicas", e);
        }
    }

    @Transactional
    public Dica salvarDica(Dica dica) {
        Dica dicaSalva = dicaRepository.save(dica);
        // Invalidar cache explicitamente após salvar
        invalidarCacheListaDicas();
        return dicaSalva;
    }
}

