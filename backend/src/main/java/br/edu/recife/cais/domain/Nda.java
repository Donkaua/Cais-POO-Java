package br.edu.recife.cais.domain;

import br.edu.recife.cais.domain.enums.StatusNda;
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

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StatusNda status = StatusNda.PENDENTE;

    @Column(name = "data_assinatura")
    private LocalDateTime dataAssinatura;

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

    public void assinar() {
        this.status = StatusNda.ASSINADO;
        this.dataAssinatura = LocalDateTime.now();
    }
}
