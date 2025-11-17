package com.skillsync.portaladmin.dto;

import jakarta.validation.constraints.NotBlank;

public class DicaRequestDto {

    @NotBlank(message = "{dica.tema.obrigatorio}")
    private String tema;

    // Constructors
    public DicaRequestDto() {
    }

    public DicaRequestDto(String tema) {
        this.tema = tema;
    }

    // Getters and Setters
    public String getTema() {
        return tema;
    }

    public void setTema(String tema) {
        this.tema = tema;
    }
}

