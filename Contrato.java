package br.edu.recife.cais.model;
import java.time.LocalDate;
public record Contrato(Integer id_contrato, LocalDate data, Boolean nda, String status, Integer empresa_id_empresa, Integer projeto_id_projeto) {}
