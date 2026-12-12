package br.edu.recife.cais.structures;

import java.util.Comparator;
import java.util.List;

/**
 * Ordenação — Estrutura de Dados (Quicksort).
 * Uso no Cais: ranking de matches por score de compatibilidade
 * (ordenação independente de conteúdo patrocinado).
 */
public final class Ordenacao {

    private Ordenacao() {
    }

    /** Quicksort in-place para lista de inteiros. */
    public static void quicksort(List<Integer> lista) {
        if (lista == null) {
            throw new IllegalArgumentException("Lista nao pode ser nula.");
        }
        particionar(lista, 0, lista.size() - 1);
    }

    private static void particionar(List<Integer> lista, int baixo, int alto) {
        if (baixo >= alto) {
            return;
        }
        int pivo = lista.get((baixo + alto) / 2);
        int i = baixo;
        int j = alto;
        while (i <= j) {
            while (lista.get(i) < pivo) {
                i++;
            }
            while (lista.get(j) > pivo) {
                j--;
            }
            if (i <= j) {
                int tmp = lista.get(i);
                lista.set(i, lista.get(j));
                lista.set(j, tmp);
                i++;
                j--;
            }
        }
        particionar(lista, baixo, j);
        particionar(lista, i, alto);
    }

    /**
     * Quicksort genérico por comparator — usado para ordenar
     * matches por score_compatibilidade (decrescente).
     */
    public static <T> void quicksort(List<T> lista, Comparator<T> comparator) {
        if (lista == null || comparator == null) {
            throw new IllegalArgumentException("Lista e comparator sao obrigatorios.");
        }
        particionarGenerico(lista, 0, lista.size() - 1, comparator);
    }

    private static <T> void particionarGenerico(List<T> lista, int baixo, int alto, Comparator<T> cmp) {
        if (baixo >= alto) {
            return;
        }
        T pivo = lista.get((baixo + alto) / 2);
        int i = baixo;
        int j = alto;
        while (i <= j) {
            while (cmp.compare(lista.get(i), pivo) < 0) {
                i++;
            }
            while (cmp.compare(lista.get(j), pivo) > 0) {
                j--;
            }
            if (i <= j) {
                T tmp = lista.get(i);
                lista.set(i, lista.get(j));
                lista.set(j, tmp);
                i++;
                j--;
            }
        }
        particionarGenerico(lista, baixo, j, cmp);
        particionarGenerico(lista, i, alto, cmp);
    }
}
