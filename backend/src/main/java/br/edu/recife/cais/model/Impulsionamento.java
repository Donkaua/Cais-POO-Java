package br.edu.recife.cais.model;

import br.edu.recife.cais.model.enums.StatusImpulsionamento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Estória 11 — Impulsionamento pago.
 * Identificação de conteúdo patrocinado; nunca altera o score de match.
 */
@Entity
@Table(name = "impulsionamento")
public class Impulsionamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_impulsionamento")
    private Long id;

    @Column(name = "id_publicacao", nullable = false)
    private Long idPublicacao;

    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @jakarta.persistence.JoinColumn(name = "id_publicacao", insertable = false, updatable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Publicacao publicacao;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StatusImpulsionamento status = StatusImpulsionamento.ATIVO;

    @Column(name = "inicio", nullable = false)
    private LocalDateTime inicio = LocalDateTime.now();

    @Column(name = "fim")
    private LocalDateTime fim;

    public Impulsionamento() {
    }

    public Impulsionamento(Long idPublicacao) {
        this.idPublicacao = idPublicacao;
    }

    public Long getId() {
        return id;
    }

    public Long getIdPublicacao() {
        return idPublicacao;
    }

    public StatusImpulsionamento getStatus() {
        return status;
    }

    public void setStatus(StatusImpulsionamento status) {
        this.status = status;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public void encerrar() {
        this.status = StatusImpulsionamento.ENCERRADO;
        this.fim = LocalDateTime.now();
    }

    public boolean ativo() {
        return status == StatusImpulsionamento.ATIVO;
    }
}
