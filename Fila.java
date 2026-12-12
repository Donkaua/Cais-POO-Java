package br.edu.recife.cais.structures;

/**
 * Fila encadeada (FIFO) — Estrutura de Dados.
 * Uso no Cais: fila de solicitações de contato pendentes
 * e fila de moderação de conteúdo sinalizado.
 */
public class Fila<T> {

    private static class No<E> {
        private final E valor;
        private No<E> proximo;

        No(E valor) {
            this.valor = valor;
        }
    }

    private No<T> inicio;
    private No<T> fim;
    private int tamanho;

    public void enfileirar(T valor) {
        if (valor == null) {
            throw new IllegalArgumentException("Fila nao aceita valores nulos.");
        }
        No<T> novo = new No<>(valor);
        if (fim == null) {
            inicio = novo;
        } else {
            fim.proximo = novo;
        }
        fim = novo;
        tamanho++;
    }

    public T desenfileirar() {
        if (estaVazia()) {
            throw new IllegalStateException("Fila vazia: nada a desenfileirar.");
        }
        T valor = inicio.valor;
        inicio = inicio.proximo;
        if (inicio == null) {
            fim = null;
        }
        tamanho--;
        return valor;
    }

    public T consultarInicio() {
        if (estaVazia()) {
            throw new IllegalStateException("Fila vazia.");
        }
        return inicio.valor;
    }

    public boolean estaVazia() {
        return inicio == null;
    }

    public int tamanho() {
        return tamanho;
    }

    public void limpar() {
        inicio = null;
        fim = null;
        tamanho = 0;
    }
}
