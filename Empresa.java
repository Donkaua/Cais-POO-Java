package br.edu.recife.cais.model;
import java.time.LocalDate;
public record Empresa(Integer id_empresa, String nome_fantasia, String cnpj, String area_atuacao, String descricao, String razao_social, Integer tipo_id_tipo) {}
