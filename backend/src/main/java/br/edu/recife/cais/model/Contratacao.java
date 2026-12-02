package br.edu.recife.cais.model;

import br.edu.recife.cais.model.enums.StatusContratacao;
import br.edu.recife.cais.model.enums.TipoOportunidade;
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
 * Estória 8 — Contratação/candidatura/convite vinculada a um match válido.
 */
@Entity
@Table(name = "contratacao")
public class Contratacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_contratacao")
    private Long id;

    @Column(name = "id_match", nullable = false)
    private Long idMatch;

    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @jakarta.persistence.JoinColumn(name = "id_match", insertable = false, updatable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Match match;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_oportunidade", nullable = false, length = 40)
    private TipoOportunidade tipoOportunidade;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StatusContratacao status = StatusContratacao.ABERTA;

    @Column(name = "data_abertura", nullable = false, updatable = false)
    private LocalDateTime dataAbertura = LocalDateTime.now();

    @Column(name = "desfecho", length = 50)
    private String desfecho;

    public Contratacao() {
    }

    public Contratacao(Long idMatch, TipoOportunidade tipoOportunidade) {
        if (idMatch == null) {
            throw new IllegalArgumentException("A contratacao deve estar vinculada a um match valido.");
        }
        this.idMatch = idMatch;
        this.tipoOportunidade = tipoOportunidade;
    }

    public Long getId() {
        return id;
    }

    public Long getIdMatch() {
        return idMatch;
    }

    public TipoOportunidade getTipoOportunidade() {
        return tipoOportunidade;
    }

    public StatusContratacao getStatus() {
        return status;
    }

    public void setStatus(StatusContratacao status) {
        this.status = status;
    }

    public LocalDateTime getDataAbertura() {
        return dataAbertura;
    }

    public String getDesfecho() {
        return desfecho;
    }

    public void registrarDesfecho(String desfecho) {
        this.desfecho = desfecho;
        this.status = StatusContratacao.ENCERRADA;
    }
}
