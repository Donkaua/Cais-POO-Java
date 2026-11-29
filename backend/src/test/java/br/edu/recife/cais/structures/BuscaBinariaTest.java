package br.edu.recife.cais.structures;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BuscaBinariaTest {

    @Test
    void deveEncontrarElementoNoMeio() {
        List<Integer> lista = List.of(1000, 1010, 1020, 1030, 1040);
        assertEquals(2, BuscaBinaria.buscar(lista, 1020));
    }

    @Test
    void deveEncontrarPrimeiroEUltimo() {
        List<Integer> lista = List.of(10, 20, 30, 40, 50);
        assertEquals(0, BuscaBinaria.buscar(lista, 10));
        assertEquals(4, BuscaBinaria.buscar(lista, 50));
    }

    @Test
    void deveRetornarMenosUmQuandoAusente() {
        List<Integer> lista = List.of(1, 3, 5, 7);
        assertEquals(-1, BuscaBinaria.buscar(lista, 4));
        assertEquals(-1, BuscaBinaria.buscar(lista, 99));
    }

    @Test
    void deveFuncionarComListaVazia() {
        assertEquals(-1, BuscaBinaria.buscar(List.of(), 42));
    }

    @Test
    void buscaGenericaDeveOrdenarPorComparavel() {
        List<String> nomes = List.of("Ana", "Bruno", "Carla", "Diego");
        assertEquals(1, BuscaBinaria.buscarGenerico(nomes, "Bruno"));
        assertEquals(-1, BuscaBinaria.buscarGenerico(nomes, "Zeca"));
    }
}
