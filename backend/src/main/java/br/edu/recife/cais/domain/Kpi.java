package br.edu.recife.cais.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Estória 9 — Indicadores de impacto e atividade da plataforma. */
@Entity
@Table(name = "kpi", uniqueConstraints = @UniqueConstraint(
        name = "UQ_KPI_TIPO_PERIODO_SEGMENTO",
        columnNames = {"tipo_kpi", "periodo", "segmento"}))
public class Kpi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_kpi")
    private Long id;

    @Column(name = "tipo_kpi", nullable = false, length = 80)
    private String tipoKpi;

    @Column(name = "valor", nullable = false, precision = 18, scale = 4)
    private BigDecimal valor;

    @Column(name = "periodo", nullable = false)
    private LocalDate periodo;

    @Column(name = "segmento", nullable = false, length = 50)
    private String segmento = "GERAL";

    @Column(name = "fonte", nullable = false, length = 80)
    private String fonte = "PLATAFORMA";

    public Kpi() {
    }

    public Kpi(String tipoKpi, BigDecimal valor, LocalDate periodo, String segmento) {
        this.tipoKpi = tipoKpi;
        this.valor = valor;
        this.periodo = periodo;
        this.segmento = segmento;
    }

    public Long getId() {
        return id;
    }

    public String getTipoKpi() {
        return tipoKpi;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public LocalDate getPeriodo() {
        return periodo;
    }

    public String getSegmento() {
        return segmento;
    }

    public String getFonte() {
        return fonte;
    }

    public void setFonte(String fonte) {
        this.fonte = fonte;
    }
}
