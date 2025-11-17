package com.skillsync.portaladmin.controller;

import com.skillsync.portaladmin.model.Dica;
import com.skillsync.portaladmin.repository.DicaRepository;
import com.skillsync.portaladmin.service.DicaService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * API REST para gerenciamento de dicas
 * Permite que o App Mobile (.NET) acesse as dicas geradas
 * 
 * Endpoints:
 * - GET    /api/dicas       - Lista todas as dicas (paginado)
 * - GET    /api/dicas/{id}  - Busca dica por ID
 * - POST   /api/dicas       - Cria nova dica (ADMIN)
 * - PUT    /api/dicas/{id}  - Atualiza dica (ADMIN)
 * - DELETE /api/dicas/{id}  - Remove dica (ADMIN)
 */
@RestController
@RequestMapping("/api/dicas")
public class DicaRestController {

    private final DicaService dicaService;
    private final DicaRepository dicaRepository;

    public DicaRestController(DicaService dicaService, DicaRepository dicaRepository) {
        this.dicaService = dicaService;
        this.dicaRepository = dicaRepository;
    }

    /**
     * GET /api/dicas
     * Lista todas as dicas com paginação
     * Permite acesso público para o App Mobile
     * 
     * @param pageable Parâmetros de paginação (page, size, sort)
     * @return 200 OK com página de dicas
     */
    @GetMapping
    public ResponseEntity<Page<Dica>> listarDicas(Pageable pageable) {
        Page<Dica> dicas = dicaService.listarDicas(pageable);
        return ResponseEntity.ok(dicas);
    }

    /**
     * GET /api/dicas/{id}
     * Busca uma dica específica por ID
     * Permite acesso público para o App Mobile
     * 
     * @param id ID da dica
     * @return 200 OK com dica ou 404 Not Found
     */
    @GetMapping("/{id}")
    public ResponseEntity<Dica> buscarDica(@PathVariable Long id) {
        Optional<Dica> dica = dicaRepository.findByIdWithUsuario(id);
        return dica.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST /api/dicas
     * Cria uma nova dica (requer autenticação ADMIN)
     * 
     * @param dica Dica a ser criada
     * @return 201 Created com dica criada ou 400 Bad Request
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Dica> criarDica(@RequestBody Dica dica) {
        Dica dicaSalva = dicaService.salvarDica(dica);
        return ResponseEntity.status(HttpStatus.CREATED).body(dicaSalva);
    }

    /**
     * PUT /api/dicas/{id}
     * Atualiza uma dica existente (requer autenticação ADMIN)
     * 
     * @param id ID da dica
     * @param dica Dados atualizados da dica
     * @return 200 OK com dica atualizada ou 404 Not Found
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Dica> atualizarDica(@PathVariable Long id, @RequestBody Dica dica) {
        Optional<Dica> dicaExistente = dicaRepository.findById(id);
        
        if (dicaExistente.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        dica.setId(id);
        Dica dicaAtualizada = dicaService.salvarDica(dica);
        return ResponseEntity.ok(dicaAtualizada);
    }

    /**
     * DELETE /api/dicas/{id}
     * Remove uma dica (requer autenticação ADMIN)
     * 
     * @param id ID da dica
     * @return 204 No Content se removido ou 404 Not Found
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletarDica(@PathVariable Long id) {
        if (!dicaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        
        dicaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

