package br.edu.recife.cais.model;

import br.edu.recife.cais.model.enums.TipoConta;
import br.edu.recife.cais.model.enums.Visibilidade;
import br.edu.recife.cais.interfaces.Matchable;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Estória 1 — Perfil/currículo vivo do pesquisador.
 * Visibilidade campo a campo (LGPD) e vínculo ao Lattes.
 */
@Entity
@Table(name = "perfil_pesquisador")
public class PerfilPesquisador implements Matchable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_perfil")
    private Long id;

    @Column(name = "id_usuario", nullable = false, unique = true)
    private Long idUsuario;

    @jakarta.persistence.OneToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @jakarta.persistence.JoinColumn(name = "id_usuario", insertable = false, updatable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Usuario usuario;

    @Column(name = "instituicao", nullable = false, length = 150)
    private String instituicao;

    @Column(name = "area_conhecimento", nullable = false, length = 120)
    private String areaConhecimento;

    @Column(name = "link_lattes", length = 255)
    private String linkLattes;

    @Column(name = "resumo_publico", length = 2000)
    private String resumoPublico;

    @Column(name = "resumo_sugerido_ia", length = 2000)
    private String resumoSugeridoIa;

    @Column(name = "resumo_aprovado", nullable = false)
    private boolean resumoAprovado;

    @Enumerated(EnumType.STRING)
    @Column(name = "visibilidade_resumo", nullable = false, length = 15)
    private Visibilidade visibilidadeResumo = Visibilidade.PUBLICO;

    @Enumerated(EnumType.STRING)
    @Column(name = "visibilidade_contato", nullable = false, length = 15)
    private Visibilidade visibilidadeContato = Visibilidade.RECRUTADOR;

    @Enumerated(EnumType.STRING)
    @Column(name = "visibilidade_producao", nullable = false, length = 15)
    private Visibilidade visibilidadeProducao = Visibilidade.PUBLICO;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "perfil_ods", joinColumns = @JoinColumn(name = "id_perfil"))
    @Column(name = "ods", nullable = false, length = 10)
    private Set<String> tagsOds = new HashSet<>();

    public PerfilPesquisador() {
    }

    public PerfilPesquisador(Long idUsuario, String instituicao, String areaConhecimento) {
        if (idUsuario == null) {
            throw new IllegalArgumentException("O perfil precisa de um usuario.");
        }
        if (instituicao == null || instituicao.isBlank()) {
            throw new IllegalArgumentException("A instituicao nao pode estar vazia.");
        }
        if (areaConhecimento == null || areaConhecimento.isBlank()) {
            throw new IllegalArgumentException("A area de conhecimento nao pode estar vazia.");
        }
        this.idUsuario = idUsuario;
        this.instituicao = instituicao;
        this.areaConhecimento = areaConhecimento;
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
        Set<String> validadas = new HashSet<>();
        if (novasTags == null || novasTags.isEmpty()) throw new IllegalArgumentException("Informe ao menos uma ODS.");
        novasTags.forEach(ods -> validadas.add(Ods.normalizar(ods)));
        tagsOds.clear();
        tagsOds.addAll(validadas);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getInstituicao() {
        return instituicao;
    }

    public void setInstituicao(String instituicao) {
        this.instituicao = instituicao;
    }

    public void setAreaConhecimento(String areaConhecimento) {
        this.areaConhecimento = areaConhecimento;
    }

    public String getLinkLattes() {
        return linkLattes;
    }

    public void setLinkLattes(String linkLattes) {
        this.linkLattes = linkLattes;
    }

    public String getResumoPublico() {
        return resumoPublico;
    }

    public void setResumoPublico(String resumoPublico) {
        this.resumoPublico = resumoPublico;
    }

    public String getResumoSugeridoIa() {
        return resumoSugeridoIa;
    }

    public void setResumoSugeridoIa(String resumoSugeridoIa) {
        this.resumoSugeridoIa = resumoSugeridoIa;
    }

    public boolean isResumoAprovado() {
        return resumoAprovado;
    }

    public void setResumoAprovado(boolean resumoAprovado) {
        this.resumoAprovado = resumoAprovado;
    }

    public Visibilidade getVisibilidadeResumo() {
        return visibilidadeResumo;
    }

    public void setVisibilidadeResumo(Visibilidade visibilidadeResumo) {
        this.visibilidadeResumo = visibilidadeResumo;
    }

    public Visibilidade getVisibilidadeContato() {
        return visibilidadeContato;
    }

    public void setVisibilidadeContato(Visibilidade visibilidadeContato) {
        this.visibilidadeContato = visibilidadeContato;
    }

    public Visibilidade getVisibilidadeProducao() {
        return visibilidadeProducao;
    }

    public void setVisibilidadeProducao(Visibilidade visibilidadeProducao) {
        this.visibilidadeProducao = visibilidadeProducao;
    }

    public Set<String> getTagsOdsSet() {
        return Set.copyOf(tagsOds);
    }
}
