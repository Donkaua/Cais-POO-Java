package br.edu.recife.cais.model;

import br.edu.recife.cais.model.enums.DecisaoModeracao;
import br.edu.recife.cais.model.enums.ResultadoIa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** Estória 10 — Trilha de auditoria de moderação. */
@Entity
@Table(name = "log_moderacao")
public class LogModeracao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_log_moderacao")
    private Long id;

    @Column(name = "id_conteudo", nullable = false)
    private Long idConteudo;

    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @jakarta.persistence.JoinColumn(name = "id_conteudo", insertable = false, updatable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Publicacao publicacao;

    @Enumerated(EnumType.STRING)
    @Column(name = "resultado_ia", nullable = false, length = 40)
    private ResultadoIa resultadoIa;

    @Enumerated(EnumType.STRING)
    @Column(name = "decisao_humana", length = 40)
    private DecisaoModeracao decisaoHumana;

    @Column(name = "responsavel")
    private Long responsavel;

    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @jakarta.persistence.JoinColumn(name = "responsavel", insertable = false, updatable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Usuario usuarioResponsavel;

    @Column(name = "data_decisao", nullable = false)
    private LocalDateTime dataDecisao = LocalDateTime.now();

    @Column(name = "observacao", length = 1000)
    private String observacao;

    public LogModeracao() {
    }

    public LogModeracao(Long idConteudo, ResultadoIa resultadoIa, Long responsavel, String observacao) {
        this.idConteudo = idConteudo;
        this.resultadoIa = resultadoIa;
        this.responsavel = responsavel;
        this.observacao = observacao;
    }

    public Long getId() {
        return id;
    }

    public Long getIdConteudo() {
        return idConteudo;
    }

    public ResultadoIa getResultadoIa() {
        return resultadoIa;
    }

    public DecisaoModeracao getDecisaoHumana() {
        return decisaoHumana;
    }

    public void setDecisaoHumana(DecisaoModeracao decisaoHumana) {
        this.decisaoHumana = decisaoHumana;
        this.dataDecisao = LocalDateTime.now();
    }

    public Long getResponsavel() {
        return responsavel;
    }

    public void setResponsavel(Long responsavel) {
        this.responsavel = responsavel;
    }

    public LocalDateTime getDataDecisao() {
        return dataDecisao;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }
}
