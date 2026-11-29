package br.edu.recife.cais.domain.interfaces;

import java.util.List;

/**
 * Porta das aplicações de IA do Cais (5 usos):
 * tradução mercadológica, categorização, justificativa de match,
 * resumo de perfil e moderação.
 * Implementação concreta no MVP: mock heurístico (ServicoIAMock).
 */
public interface ServicoIA {

    String traduzirParaMercado(String resumoAcademico);

    List<String> sugerirTagsOds(String texto, String areaConhecimento);

    String gerarJustificativaMatch(String demandaTitulo, String demandaArea,
                                   String solucaoTitulo, String solucaoArea,
                                   List<String> odsComuns);

    String sugerirResumoPublico(String producaoTextual);

    ResultadoModeracaoIA moderar(String titulo, String conteudo);

    record ResultadoModeracaoIA(String resultado, boolean sinalizar) {
    }
}
