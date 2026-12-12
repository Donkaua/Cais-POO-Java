package br.edu.recife.cais.model;
import java.time.LocalDate;
public record Projeto(Integer id_projeto, String titulo, String resumo_academico, String resumo_mercadologico_ia, LocalDate data_cadastro, String status_publicacao, String area_conhecimento) {}
