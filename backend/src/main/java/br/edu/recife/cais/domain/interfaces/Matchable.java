package br.edu.recife.cais.domain.interfaces;

import java.util.List;

/**
 * Contrato-chave do motor de matching: permite comparar
 * demandas a soluções (projeto ou perfil) de forma uniforme.
 */
public interface Matchable {

    List<String> getTagsOds();

    String getAreaConhecimento();
}
