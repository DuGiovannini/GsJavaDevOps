package com.skillsync.portaladmin.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "T_GS_DICAS_IA")
public class Dica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // IDENTITY funciona melhor com H2
    @Column(name = "id_dica")
    private Long id;

    @Column(name = "ds_titulo", length = 500)
    private String titulo;

    @Lob
    @Column(name = "ds_conteudo")
    private String conteudo;

    @Column(name = "dt_geracao")
    private LocalDateTime dataGeracao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    // Constructors
    public Dica() {
    }

    public Dica(String titulo, String conteudo, LocalDateTime dataGeracao, Usuario usuario) {
        this.titulo = titulo;
        this.conteudo = conteudo;
        this.dataGeracao = dataGeracao;
        this.usuario = usuario;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getConteudo() {
        return conteudo;
    }

    public void setConteudo(String conteudo) {
        this.conteudo = conteudo;
    }

    public LocalDateTime getDataGeracao() {
        return dataGeracao;
    }

    public void setDataGeracao(LocalDateTime dataGeracao) {
        this.dataGeracao = dataGeracao;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}

