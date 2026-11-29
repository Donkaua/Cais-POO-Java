package br.edu.recife.cais.model;

import br.edu.recife.cais.model.enums.StatusContato;
import br.edu.recife.cais.model.enums.StatusNda;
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
 * Estória 7 — Contato direto entre as partes, com NDA opcional.
 */
@Entity
@Table(name = "contato")
public class Contato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_contato")
    private Long id;

    @Column(name = "id_origem", nullable = false)
    private Long idOrigem;

    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @jakarta.persistence.JoinColumn(name = "id_origem", insertable = false, updatable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Usuario origem;

    @Column(name = "id_destino", nullable = false)
    private Long idDestino;

    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @jakarta.persistence.JoinColumn(name = "id_destino", insertable = false, updatable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Usuario destino;

    @Column(name = "id_match")
    private Long idMatch;

    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @jakarta.persistence.JoinColumn(name = "id_match", insertable = false, updatable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Match match;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_contato", nullable = false, length = 30)
    private StatusContato statusContato = StatusContato.SOLICITADO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_nda", nullable = false, length = 30)
    private StatusNda statusNda = StatusNda.NAO_EXIGIDO;

    @Column(name = "data_contato", nullable = false, updatable = false)
    private LocalDateTime dataContato = LocalDateTime.now();

    public Contato() {
    }

    public Contato(Long idOrigem, Long idDestino, Long idMatch) {
        if (idOrigem == null || idDestino == null) {
            throw new IllegalArgumentException("Contato precisa de origem e destino.");
        }
        this.idOrigem = idOrigem;
        this.idDestino = idDestino;
        this.idMatch = idMatch;
    }

    public Long getId() {
        return id;
    }

    public Long getIdOrigem() {
        return idOrigem;
    }

    public Long getIdDestino() {
        return idDestino;
    }

    public Long getIdMatch() {
        return idMatch;
    }

    public StatusContato getStatusContato() {
        return statusContato;
    }

    public void setStatusContato(StatusContato statusContato) {
        this.statusContato = statusContato;
    }

    public StatusNda getStatusNda() {
        return statusNda;
    }

    public void setStatusNda(StatusNda statusNda) {
        this.statusNda = statusNda;
    }

    public LocalDateTime getDataContato() {
        return dataContato;
    }
}
