package br.edu.recife.cais.model;

import br.edu.recife.cais.model.enums.StatusModeracao;
import br.edu.recife.cais.model.enums.TipoConta;
import br.edu.recife.cais.model.enums.TipoConteudo;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Estória 3 — Publicação do feed segmentado.
 * Herda de Conteudo (classe abstrata).
 */
@Entity
@Table(name = "publicacao")
@AttributeOverride(name = "id", column = @Column(name = "id_publicacao"))
public class Publicacao extends Conteudo {

    @Column(name = "id_usuario", nullable = false)
    private Long idUsuario;

    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @jakarta.persistence.JoinColumn(name = "id_usuario", insertable = false, updatable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_conteudo", nullable = false, length = 40)
    private TipoConteudo tipoConteudo;

    @Column(name = "conteudo", nullable = false, length = 4000)
    private String conteudo;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_moderacao", nullable = false, length = 30)
    private StatusModeracao statusModeracao = StatusModeracao.PENDENTE;

    @Column(name = "data_publicacao", nullable = false, updatable = false)
    private LocalDateTime dataPublicacao = LocalDateTime.now();

    public Publicacao() {
    }

    public Publicacao(Long idUsuario, TipoConteudo tipoConteudo, String titulo, String conteudo) {
        super(titulo);
        if (conteudo == null || conteudo.isBlank()) {
            throw new IllegalArgumentException("O conteudo nao pode ser vazio.");
        }
        this.idUsuario = idUsuario;
        this.tipoConteudo = tipoConteudo;
        this.conteudo = conteudo;
    }

    @Override
    public String getSecaoFeed() {
        return switch (tipoConteudo) {
            case PESQUISA -> "Pesquisas";
            case EDITAL, VAGA -> "Editais/Vagas";
            case BOLSA -> "Bolsas";
            case DEMANDA -> "Demandas de Empresas/Governo";
        };
    }

    @Override
    public boolean podeCriar(TipoConta tipoConta) {
        return switch (tipoConteudo) {
            case PESQUISA -> tipoConta == TipoConta.PESQUISADOR || tipoConta == TipoConta.INSTITUICAO;
            case EDITAL, VAGA, DEMANDA -> tipoConta == TipoConta.EMPRESA
                    || tipoConta == TipoConta.GOVERNO
                    || tipoConta == TipoConta.INSTITUICAO;
            case BOLSA -> tipoConta != null;
        };
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public TipoConteudo getTipoConteudo() {
        return tipoConteudo;
    }

    public void setTipoConteudo(TipoConteudo tipoConteudo) {
        this.tipoConteudo = tipoConteudo;
    }

    public String getConteudo() {
        return conteudo;
    }

    public void setConteudo(String conteudo) {
        this.conteudo = conteudo;
    }

    public StatusModeracao getStatusModeracao() {
        return statusModeracao;
    }

    public void setStatusModeracao(StatusModeracao statusModeracao) {
        this.statusModeracao = statusModeracao;
    }

    public LocalDateTime getDataPublicacao() {
        return dataPublicacao;
    }
}
