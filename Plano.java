package br.edu.recife.cais.model;
import java.time.LocalDate;
public record Plano(Integer id_plano, String tipo_plano, String status, LocalDate data_inicio, LocalDate data_fim) {}
