package br.edu.recife.cais.domain;

import br.edu.recife.cais.domain.enums.TipoConta;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

/**
 * Classe abstrata base de todo conteúdo publicável no feed.
 * Herança reaproveitada por Publicacao, Demanda e Projeto
 * (requisito POO: herança + classe abstrata + reaproveitamento).
 */
@MappedSuperclass
public abstract class Conteudo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "titulo", nullable = false, length = 200)
    private String titulo;

    protected Conteudo() {
    }

    protected Conteudo(String titulo) {
        this.titulo = titulo;
    }

    /** Seção fixa do feed à qual o conteúdo pertence. */
    public abstract String getSecaoFeed();

    /** Papéis de conta autorizados a criar este conteúdo. */
    public abstract boolean podeCriar(TipoConta tipoConta);

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }
}
