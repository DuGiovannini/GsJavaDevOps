package com.skillsync.portaladmin.controller;

import com.skillsync.portaladmin.dto.DicaRequestDto;
import com.skillsync.portaladmin.service.DicaService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.Locale;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    private final DicaService dicaService;
    private final MessageSource messageSource;

    public AdminController(DicaService dicaService, MessageSource messageSource) {
        this.dicaService = dicaService;
        this.messageSource = messageSource;
    }

    @GetMapping
    public String painel(@RequestParam(name = "lang", required = false) String lang,
                        Model model,
                        Pageable pageable,
                        Locale locale) {
        model.addAttribute("dicaForm", new DicaRequestDto());
        model.addAttribute("dicas", dicaService.listarDicas(pageable));
        return "admin-panel";
    }

    @PostMapping("/dicas")
    public String gerarDica(@Valid @ModelAttribute("dicaForm") DicaRequestDto request,
                           BindingResult bindingResult,
                           Principal principal,
                           Model model,
                           Pageable pageable,
                           Locale locale) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("dicas", dicaService.listarDicas(pageable));
            return "admin-panel";
        }

        try {
            dicaService.enfileirarPedidoDica(request, principal.getName());
            logger.info("Pedido de dica processado: tema={}, usuario={}", 
                       request.getTema(), principal.getName());
            return "redirect:/admin?success=true";
        } catch (IllegalArgumentException e) {
            logger.error("Erro de validação ao processar dica: {}", e.getMessage());
            model.addAttribute("dicas", dicaService.listarDicas(pageable));
            model.addAttribute("error", "Erro: " + e.getMessage());
            return "admin-panel";
        } catch (Exception e) {
            logger.error("Erro ao processar pedido de dica", e);
            model.addAttribute("dicas", dicaService.listarDicas(pageable));
            String errorMsg = messageSource.getMessage("erro.enfileirar.dica", null, 
                    "Erro ao processar pedido de dica. Por favor, tente novamente.", locale);
            model.addAttribute("error", errorMsg);
            return "admin-panel";
        }
    }
}

