package br.edu.recife.cais.structures;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrdenacaoTest {

    @Test
    void quicksortDeveOrdenarInteiros() {
        List<Integer> lista = new ArrayList<>(List.of(92, 45, 78, 12, 65, 33));
        Ordenacao.quicksort(lista);
        assertEquals(List.of(12, 33, 45, 65, 78, 92), lista);
    }

    @Test
    void quicksortDeveOrdenarListaJaOrdenada() {
        List<Integer> lista = new ArrayList<>(List.of(1, 2, 3, 4, 5));
        Ordenacao.quicksort(lista);
        assertEquals(List.of(1, 2, 3, 4, 5), lista);
    }

    @Test
    void quicksortDeveOrdenarListaReversa() {
        List<Integer> lista = new ArrayList<>(List.of(5, 4, 3, 2, 1));
        Ordenacao.quicksort(lista);
        assertEquals(List.of(1, 2, 3, 4, 5), lista);
    }

    @Test
    void rankingDeMatchesPorScoreDecrescente() {
        record FakeMatch(String nome, double score) {}
        List<FakeMatch> matches = new ArrayList<>(List.of(
                new FakeMatch("baixo", 40),
                new FakeMatch("alto", 95),
                new FakeMatch("medio", 72)));

        Ordenacao.quicksort(matches, Comparator.comparingDouble(FakeMatch::score).reversed());

        assertEquals("alto", matches.get(0).nome());
        assertEquals("medio", matches.get(1).nome());
        assertEquals("baixo", matches.get(2).nome());
    }
}
