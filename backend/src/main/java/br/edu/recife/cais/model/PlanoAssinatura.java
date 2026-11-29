package br.edu.recife.cais.model;

import br.edu.recife.cais.model.enums.StatusAssinatura;
import br.edu.recife.cais.model.enums.TipoPlano;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** Estória 11 — Assinatura de plano (Plus, Institucional, B2B). */
@Entity
@Table(name = "plano_assinatura")
public class PlanoAssinatura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_plano")
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_plano", nullable = false, length = 40)
    private TipoPlano tipoPlano;

    @Column(name = "id_assinante", nullable = false)
    private Long idAssinante;

    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @jakarta.persistence.JoinColumn(name = "id_assinante", insertable = false, updatable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Usuario assinante;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StatusAssinatura status = StatusAssinatura.ATIVO;

    @Column(name = "data_inicio", nullable = false)
    private LocalDateTime dataInicio = LocalDateTime.now();

    @Column(name = "data_fim")
    private LocalDateTime dataFim;

    public PlanoAssinatura() {
    }

    public PlanoAssinatura(TipoPlano tipoPlano, Long idAssinante) {
        this.tipoPlano = tipoPlano;
        this.idAssinante = idAssinante;
    }

    public Long getId() {
        return id;
    }

    public TipoPlano getTipoPlano() {
        return tipoPlano;
    }

    public Long getIdAssinante() {
        return idAssinante;
    }

    public StatusAssinatura getStatus() {
        return status;
    }

    public void setStatus(StatusAssinatura status) {
        this.status = status;
    }

    public LocalDateTime getDataInicio() {
        return dataInicio;
    }

    public LocalDateTime getDataFim() {
        return dataFim;
    }

    public void cancelar() {
        this.status = StatusAssinatura.CANCELADO;
        this.dataFim = LocalDateTime.now();
    }

    public boolean ativo() {
        return status == StatusAssinatura.ATIVO;
    }
}
