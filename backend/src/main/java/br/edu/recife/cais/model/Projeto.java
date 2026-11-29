package br.edu.recife.cais.model;

import br.edu.recife.cais.model.enums.StatusPublicacao;
import br.edu.recife.cais.model.enums.TipoConta;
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
 * Estória 2 — Projeto/pesquisa com tradução e categorização por IA.
 * Herda de Conteudo (classe abstrata).
 */
@Entity
@Table(name = "projeto")
@AttributeOverride(name = "id", column = @Column(name = "id_projeto"))
public class Projeto extends Conteudo implements Matchable {

    @Column(name = "id_perfil", nullable = false)
    private Long idPerfil;

    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @jakarta.persistence.JoinColumn(name = "id_perfil", insertable = false, updatable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private PerfilPesquisador perfil;

    @Column(name = "resumo_academico", nullable = false, length = 4000)
    private String resumoAcademico;

    @Column(name = "resumo_mercadologico_ia", length = 4000)
    private String resumoMercadologicoIa;

    @Column(name = "detalhes_tecnicos", length = 4000)
    private String detalhesTecnicos;

    @Column(name = "area_conhecimento", nullable = false, length = 120)
    private String areaConhecimento;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_publicacao", nullable = false, length = 30)
    private StatusPublicacao statusPublicacao = StatusPublicacao.RASCUNHO;

    @Column(name = "data_cadastro", nullable = false, updatable = false)
    private LocalDateTime dataCadastro = LocalDateTime.now();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "projeto_ods", joinColumns = @JoinColumn(name = "id_projeto"))
    @Column(name = "ods", nullable = false, length = 10)
    private Set<String> tagsOds = new HashSet<>();

    public Projeto() {
    }

    public Projeto(Long idPerfil, String titulo, String resumoAcademico, String areaConhecimento) {
        super(titulo);
        if (resumoAcademico == null || resumoAcademico.isBlank()) {
            throw new IllegalArgumentException("O resumo academico nao pode ser vazio.");
        }
        this.idPerfil = idPerfil;
        this.resumoAcademico = resumoAcademico;
        this.areaConhecimento = areaConhecimento;
    }

    @Override
    public String getSecaoFeed() {
        return "Pesquisas";
    }

    @Override
    public boolean podeCriar(TipoConta tipoConta) {
        return tipoConta == TipoConta.PESQUISADOR;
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

    public void substituirOds(Set<String> novasTags) {
        if (novasTags == null || novasTags.isEmpty()) throw new IllegalArgumentException("Informe ao menos uma ODS.");
        Set<String> validadas = new HashSet<>();
        novasTags.forEach(ods -> validadas.add(Ods.normalizar(ods)));
        tagsOds.clear();
        tagsOds.addAll(validadas);
    }

    public Long getIdPerfil() {
        return idPerfil;
    }

    public void setIdPerfil(Long idPerfil) {
        this.idPerfil = idPerfil;
    }

    public String getResumoAcademico() {
        return resumoAcademico;
    }

    public void setResumoAcademico(String resumoAcademico) {
        this.resumoAcademico = resumoAcademico;
    }

    public String getResumoMercadologicoIa() {
        return resumoMercadologicoIa;
    }

    public void setResumoMercadologicoIa(String resumoMercadologicoIa) {
        this.resumoMercadologicoIa = resumoMercadologicoIa;
    }

    @com.fasterxml.jackson.annotation.JsonIgnore
    public String getDetalhesTecnicos() {
        return detalhesTecnicos;
    }

    public void setDetalhesTecnicos(String detalhesTecnicos) {
        this.detalhesTecnicos = detalhesTecnicos;
    }

    public void setAreaConhecimento(String areaConhecimento) {
        this.areaConhecimento = areaConhecimento;
    }

    public StatusPublicacao getStatusPublicacao() {
        return statusPublicacao;
    }

    public void setStatusPublicacao(StatusPublicacao statusPublicacao) {
        this.statusPublicacao = statusPublicacao;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public Set<String> getTagsOdsSet() {
        return Set.copyOf(tagsOds);
    }
}
