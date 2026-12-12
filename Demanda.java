package br.edu.recife.cais.model;
import java.time.LocalDate;
public record Demanda(Integer id_demanda, String tipo_demanda, String titulo, String descricao, LocalDate data_publicacao, String status, String area_conhecimento, Integer empresa_id_empresa) {}
