package br.edu.recife.cais.structures;

import java.util.List;

/**
 * Busca binária — Estrutura de Dados.
 * Uso no Cais: localizar item por chave em listas ordenadas
 * (ex.: ids de perfis/projetos já ordenados).
 */
public final class BuscaBinaria {

    private BuscaBinaria() {
    }

    /**
     * @return índice do valor encontrado ou -1 se ausente.
     */
    public static int buscar(List<Integer> ordenado, int alvo) {
        if (ordenado == null) {
            throw new IllegalArgumentException("Lista nao pode ser nula.");
        }
        int baixo = 0;
        int alto = ordenado.size() - 1;

        while (baixo <= alto) {
            int meio = baixo + (alto - baixo) / 2;
            int atual = ordenado.get(meio);

            if (atual == alvo) {
                return meio;
            }
            if (atual < alvo) {
                baixo = meio + 1;
            } else {
                alto = meio - 1;
            }
        }
        return -1;
    }

    /**
     * Busca binária genérica em lista ordenada de chaves comparáveis.
     * @return índice do elemento encontrado ou -1.
     */
    public static <T extends Comparable<T>> int buscarGenerico(List<T> ordenado, T alvo) {
        if (ordenado == null || alvo == null) {
            throw new IllegalArgumentException("Lista e alvo nao podem ser nulos.");
        }
        int baixo = 0;
        int alto = ordenado.size() - 1;

        while (baixo <= alto) {
            int meio = baixo + (alto - baixo) / 2;
            int cmp = ordenado.get(meio).compareTo(alvo);

            if (cmp == 0) {
                return meio;
            }
            if (cmp < 0) {
                baixo = meio + 1;
            } else {
                alto = meio - 1;
            }
        }
        return -1;
    }
}
