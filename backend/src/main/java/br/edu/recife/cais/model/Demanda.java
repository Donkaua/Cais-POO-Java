package br.edu.recife.cais.model;

import br.edu.recife.cais.model.enums.StatusDemanda;
import br.edu.recife.cais.model.enums.TipoConta;
import br.edu.recife.cais.model.enums.TipoDemanda;
import br.edu.recife.cais.interfaces.Matchable;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Estória 5 — Demanda de empresa/governo.
 * Herda de Conteudo (classe abstrata) e implementa Matchable.
 */
@Entity
@Table(name = "demanda")
@AttributeOverride(name = "id", column = @Column(name = "id_demanda"))
public class Demanda extends Conteudo implements Matchable {

    @Column(name = "id_usuario", nullable = false)
    private Long idUsuario;

    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @jakarta.persistence.JoinColumn(name = "id_usuario", insertable = false, updatable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_demanda", nullable = false, length = 40)
    private TipoDemanda tipoDemanda;

    @Column(name = "descricao", nullable = false, length = 4000)
    private String descricao;

    @Column(name = "area_conhecimento", nullable = false, length = 120)
    private String areaConhecimento;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StatusDemanda status = StatusDemanda.ATIVA;

    @Column(name = "data_publicacao", nullable = false, updatable = false)
    private LocalDateTime dataPublicacao = LocalDateTime.now();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "demanda_ods", joinColumns = @JoinColumn(name = "id_demanda"))
    @Column(name = "ods", nullable = false, length = 10)
    private Set<String> tagsOds = new HashSet<>();

    public Demanda() {
    }

    public Demanda(Long idUsuario, TipoDemanda tipoDemanda, String titulo,
                   String descricao, String areaConhecimento) {
        super(titulo);
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("A descricao nao pode ser vazia.");
        }
        this.idUsuario = idUsuario;
        this.tipoDemanda = tipoDemanda;
        this.descricao = descricao;
        this.areaConhecimento = areaConhecimento;
    }

    @Override
    public String getSecaoFeed() {
        return "Demandas de Empresas/Governo";
    }

    @Override
    public boolean podeCriar(TipoConta tipoConta) {
        return tipoConta == TipoConta.EMPRESA || tipoConta == TipoConta.GOVERNO;
    }

    @Override
    public List<String> getTagsOds() {
        return List.copyOf(tagsOds);
    }

    @Override
    public String getAreaConhecimento() {
        return areaConhecimento;
    }

    public void adicionarOds(String ods) {
        if (ods == null || ods.isBlank()) {
            throw new IllegalArgumentException("A ODS nao pode estar vazia.");
        }
        tagsOds.add(Ods.normalizar(ods));
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public TipoDemanda getTipoDemanda() {
        return tipoDemanda;
    }

    public void setTipoDemanda(TipoDemanda tipoDemanda) {
        this.tipoDemanda = tipoDemanda;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public void setAreaConhecimento(String areaConhecimento) {
        this.areaConhecimento = areaConhecimento;
    }

    public StatusDemanda getStatus() {
        return status;
    }

    public void setStatus(StatusDemanda status) {
        this.status = status;
    }

    public LocalDateTime getDataPublicacao() {
        return dataPublicacao;
    }

    public Set<String> getTagsOdsSet() {
        return Set.copyOf(tagsOds);
    }
}
