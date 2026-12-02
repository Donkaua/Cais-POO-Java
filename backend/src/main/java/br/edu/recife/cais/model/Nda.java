package br.edu.recife.cais.model;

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

/** Estória 7 — Acordo de confidencialidade vinculado a um contato. */
@Entity
@Table(name = "nda")
public class Nda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_nda")
    private Long id;

    @Column(name = "id_contato", nullable = false, unique = true)
    private Long idContato;

    @jakarta.persistence.OneToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @jakarta.persistence.JoinColumn(name = "id_contato", insertable = false, updatable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Contato contato;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StatusNda status = StatusNda.PENDENTE;

    @Column(name = "data_assinatura")
    private LocalDateTime dataAssinatura;

    @Column(name = "assinatura_origem")
    private LocalDateTime assinaturaOrigem;

    @Column(name = "assinatura_destino")
    private LocalDateTime assinaturaDestino;

    public LocalDateTime getAssinaturaOrigem() { return assinaturaOrigem; }
    public LocalDateTime getAssinaturaDestino() { return assinaturaDestino; }

    public Nda() {
    }

    public Nda(Long idContato) {
        this.idContato = idContato;
    }

    public Long getId() {
        return id;
    }

    public Long getIdContato() {
        return idContato;
    }

    public StatusNda getStatus() {
        return status;
    }

    public void setStatus(StatusNda status) {
        this.status = status;
    }

    public LocalDateTime getDataAssinatura() {
        return dataAssinatura;
    }

    public void assinar(boolean origem) {
        if (status == StatusNda.RECUSADO) throw new IllegalArgumentException("NDA recusado.");
        if (status == StatusNda.ASSINADO) return;
        if (origem && assinaturaOrigem == null) assinaturaOrigem = LocalDateTime.now();
        if (!origem && assinaturaDestino == null) assinaturaDestino = LocalDateTime.now();
        if (assinaturaOrigem != null && assinaturaDestino != null) {
            status = StatusNda.ASSINADO;
            dataAssinatura = LocalDateTime.now();
        }
    }
}
