package br.edu.recife.cais.model;
import java.time.LocalDate;
public record PerfilPesquisador(Integer id_perfil, String link_lattes, String resumo_publico, String instituicao, String area_conhecimento, Integer plano_id_plano) {}
