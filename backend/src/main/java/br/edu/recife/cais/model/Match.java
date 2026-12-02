package br.edu.recife.cais.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Estória 6 — Match entre demanda e solução (projeto ou perfil).
 * Relacionamento N:N entre DEMANDA e PROJETO/PERFIL.
 * O score é independente de conteúdo patrocinado (RF14).
 */
@Entity
@Table(name = "matches")
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_match")
    private Long id;

    @Column(name = "id_demanda", nullable = false)
    private Long idDemanda;

    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @jakarta.persistence.JoinColumn(name = "id_demanda", insertable = false, updatable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Demanda demanda;

    @Column(name = "id_projeto")
    private Long idProjeto;

    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @jakarta.persistence.JoinColumn(name = "id_projeto", insertable = false, updatable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Projeto projeto;

    @Column(name = "id_perfil")
    private Long idPerfil;

    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @jakarta.persistence.JoinColumn(name = "id_perfil", insertable = false, updatable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private PerfilPesquisador perfil;

    @Column(name = "score_compatibilidade", nullable = false, precision = 5, scale = 2)
    private BigDecimal scoreCompatibilidade;

    @Column(name = "justificativa_ia", nullable = false, length = 1000)
    private String justificativaIa;

    @Column(name = "data_match", nullable = false, updatable = false)
    private LocalDateTime dataMatch = LocalDateTime.now();

    public Match() {
    }

    public Match(Long idDemanda, Long idProjeto, Long idPerfil,
                 BigDecimal scoreCompatibilidade, String justificativaIa) {
        if (idDemanda == null) {
            throw new IllegalArgumentException("O match precisa de uma demanda.");
        }
        if ((idProjeto == null) == (idPerfil == null)) {
            throw new IllegalArgumentException("O match precisa de projeto ou perfil.");
        }
        if (scoreCompatibilidade == null) {
            throw new IllegalArgumentException("O score e obrigatorio.");
        }
        if (scoreCompatibilidade.compareTo(BigDecimal.ZERO) < 0
                || scoreCompatibilidade.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException("O score deve estar entre 0 e 100.");
        }
        this.idDemanda = idDemanda;
        this.idProjeto = idProjeto;
        this.idPerfil = idPerfil;
        this.scoreCompatibilidade = scoreCompatibilidade;
        this.justificativaIa = justificativaIa;
    }

    public void atualizar(BigDecimal score, String justificativa) {
        if (score == null || score.signum() < 0 || score.compareTo(BigDecimal.valueOf(100)) > 0)
            throw new IllegalArgumentException("Score invalido.");
        this.scoreCompatibilidade = score;
        this.justificativaIa = justificativa;
    }

    public Long getId() {
        return id;
    }

    public Long getIdDemanda() {
        return idDemanda;
    }

    public Long getIdProjeto() {
        return idProjeto;
    }

    public Long getIdPerfil() {
        return idPerfil;
    }

    public BigDecimal getScoreCompatibilidade() {
        return scoreCompatibilidade;
    }

    public String getJustificativaIa() {
        return justificativaIa;
    }

    public LocalDateTime getDataMatch() {
        return dataMatch;
    }
}
