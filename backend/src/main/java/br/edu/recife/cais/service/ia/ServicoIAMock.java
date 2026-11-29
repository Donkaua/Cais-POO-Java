package br.edu.recife.cais.service.ia;

import br.edu.recife.cais.domain.interfaces.ServicoIA;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Implementação simulada das 5 aplicações de IA do Cais
 * (tradução, categorização, justificativa, resumo e moderação).
 * Heurísticas por palavra-chave — sem chamadas externas (MVP offline).
 */
@Service
public class ServicoIAMock implements ServicoIA {

    private static final List<String> ODS_CONHECIDAS = List.of(
            "ODS-01", "ODS-03", "ODS-04", "ODS-06", "ODS-08",
            "ODS-09", "ODS-10", "ODS-11", "ODS-13", "ODS-17");

    private static final String[] SPAM_PALAVRAS = {
            "ganhe dinheiro", "clique aqui", "prêmio", "gratis", "urgente compre"
    };

    @Override
    public String traduzirParaMercado(String resumoAcademico) {
        if (resumoAcademico == null || resumoAcademico.isBlank()) {
            return null;
        }
        String base = resumoAcademico.trim();
        return "Solução pronta para aplicação: " + resumoAcademicoCurto(base)
                + ". Gera impacto mensurável e pode ser escalada por empresas e pelo poder público.";
    }

    private String resumoAcademicoCurto(String texto) {
        int ponto = texto.indexOf('.');
        String primeiraFrase = ponto > 0 ? texto.substring(0, ponto) : texto;
        return primeiraFrase.length() > 180 ? primeiraFrase.substring(0, 180) + "..." : primeiraFrase;
    }

    @Override
    public List<String> sugerirTagsOds(String texto, String areaConhecimento) {
        Set<String> sugeridas = new LinkedHashSet<>();
        String corpus = ((texto == null ? "" : texto) + " " + (areaConhecimento == null ? "" : areaConhecimento))
                .toLowerCase(Locale.ROOT);

        if (contem(corpus, "agua", "saneamento", "esgoto")) {
            sugeridas.add("ODS-06");
        }
        if (contem(corpus, "saude", "epidemia", "epidemiologia", "bem-estar")) {
            sugeridas.add("ODS-03");
        }
        if (contem(corpus, "educacao", "ensino", "alfabetizacao")) {
            sugeridas.add("ODS-04");
        }
        if (contem(corpus, "trabalho", "emprego", "renda", "vaga")) {
            sugeridas.add("ODS-08");
        }
        if (contem(corpus, "industria", "inovacao", "tecnologia", "ia", "computacao")) {
            sugeridas.add("ODS-09");
        }
        if (contem(corpus, "cidade", "urbano", "mobilidade", "transporte", "alagamento")) {
            sugeridas.add("ODS-11");
        }
        if (contem(corpus, "clima", "ambiente", "sustentavel", "carbono")) {
            sugeridas.add("ODS-13");
        }
        if (contem(corpus, "social", "desigualdade", "inclusao", "pobreza")) {
            sugeridas.add("ODS-01");
        }

        if (sugeridas.isEmpty()) {
            sugeridas.add("ODS-09");
        }
        return List.copyOf(sugeridas);
    }

    @Override
    public String gerarJustificativaMatch(String demandaTitulo, String demandaArea,
                                          String solucaoTitulo, String solucaoArea,
                                          List<String> odsComuns) {
        StringBuilder sb = new StringBuilder();
        sb.append("Compatibilidade entre \"").append(demandaTitulo)
          .append("\" e \"").append(solucaoTitulo).append("\"");

        if (odsComuns != null && !odsComuns.isEmpty()) {
            sb.append("; ODS em comum: ").append(String.join(", ", odsComuns)).append(".");
        } else {
            sb.append("; sem ODS em comum, aderência apenas por tema.");
        }

        if (demandaArea != null && demandaArea.equalsIgnoreCase(solucaoArea)) {
            sb.append(" Mesma área do conhecimento (").append(demandaArea).append(").");
        } else {
            sb.append(" Áreas complementares (").append(demandaArea)
              .append(" × ").append(solucaoArea).append(").");
        }
        return sb.toString();
    }

    @Override
    public String sugerirResumoPublico(String producaoTextual) {
        if (producaoTextual == null || producaoTextual.isBlank()) {
            return null;
        }
        String primeira = producaoTextual.trim().split("\\.")[0];
        return "Pesquisador(a) com atuação em " +
               (primeira.length() > 140 ? primeira.substring(0, 140) + "..." : primeira) +
               ". Perfil aprovado para exibição pública no Cais.";
    }

    @Override
    public ResultadoModeracaoIA moderar(String titulo, String conteudo) {
        String corpus = ((titulo == null ? "" : titulo) + " " + (conteudo == null ? "" : conteudo))
                .toLowerCase(Locale.ROOT);

        for (String palavra : SPAM_PALAVRAS) {
            if (corpus.contains(palavra)) {
                return new ResultadoModeracaoIA("SPAM_SUSPEITO", true);
            }
        }
        if (corpus.contains("fora de escopo") || corpus.contains("conteudo pessoal")) {
            return new ResultadoModeracaoIA("FORA_DE_ESCOPO", true);
        }
        return new ResultadoModeracaoIA("APROVADO_AUTOMATICO", false);
    }

    private boolean contem(String corpus, String... termos) {
        for (String termo : termos) {
            if (corpus.contains(termo)) {
                return true;
            }
        }
        return false;
    }

    /** ODS em comum entre duas listas (apoiado no matching). */
    public static List<String> intersecao(List<String> a, List<String> b) {
        List<String> comuns = new ArrayList<>();
        if (a == null || b == null) {
            return comuns;
        }
        for (String item : a) {
            if (b.contains(item)) {
                comuns.add(item);
            }
        }
        return comuns;
    }
}
