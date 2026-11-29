package br.edu.recife.cais.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Regra de negocio: 70 pontos de Jaccard das ODS + 30 de area igual. */
public final class ScoreCompatibilidade {
    private ScoreCompatibilidade() {}

    public static List<String> intersecao(List<String> a, List<String> b) {
        return a.stream().distinct().filter(b::contains).sorted().toList();
    }

    public static BigDecimal calcular(List<String> odsDemanda, String areaDemanda,
                                     List<String> odsSolucao, String areaSolucao) {
        Set<String> uniao = new HashSet<>(odsDemanda);
        uniao.addAll(odsSolucao);
        int comuns = intersecao(odsDemanda, odsSolucao).size();
        BigDecimal score = uniao.isEmpty() ? BigDecimal.ZERO : BigDecimal.valueOf(70L * comuns)
                .divide(BigDecimal.valueOf(uniao.size()), 12, RoundingMode.HALF_UP);
        if (areaDemanda != null && areaSolucao != null && areaDemanda.trim().equalsIgnoreCase(areaSolucao.trim())) {
            score = score.add(BigDecimal.valueOf(30));
        }
        return score.setScale(2, RoundingMode.HALF_UP);
    }
}
