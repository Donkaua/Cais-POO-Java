package br.edu.recife.cais.structures;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FilaTest {

    @Test
    void deveEnfileirarEDesenfileirarNaOrdemFifo() {
        Fila<String> fila = new Fila<>();
        fila.enfileirar("moderacao-1");
        fila.enfileirar("moderacao-2");
        fila.enfileirar("moderacao-3");

        assertEquals(3, fila.tamanho());
        assertEquals("moderacao-1", fila.desenfileirar());
        assertEquals("moderacao-2", fila.consultarInicio());
        assertEquals("moderacao-2", fila.desenfileirar());
        assertEquals("moderacao-3", fila.desenfileirar());
        assertTrue(fila.estaVazia());
    }

    @Test
    void deveLancarErroAoDesenfileirarFilaVazia() {
        Fila<Integer> fila = new Fila<>();
        assertThrows(IllegalStateException.class, fila::desenfileirar);
    }

    @Test
    void naoDeveAceitarValorNulo() {
        Fila<String> fila = new Fila<>();
        assertThrows(IllegalArgumentException.class, () -> fila.enfileirar(null));
    }

    @Test
    void deveLimparFila() {
        Fila<String> fila = new Fila<>();
        fila.enfileirar("a");
        fila.enfileirar("b");
        fila.limpar();
        assertTrue(fila.estaVazia());
        assertEquals(0, fila.tamanho());
    }
}
