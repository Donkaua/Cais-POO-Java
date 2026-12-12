package br.edu.recife.cais.service;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Service
public class CatalogoService {
    private final JdbcTemplate db;
    public CatalogoService(JdbcTemplate db) { this.db = db; }
    private record Entity(String table, String id, List<String> fields) {}
    private static final Map<String,Entity> ENTITIES = Map.ofEntries(
        Map.entry("pesquisadores", new Entity("Pesquisador", "id_perfil", List.of("link_lattes", "resumo_publico", "instituicao", "area_conhecimento", "plano_id_plano"))),
        Map.entry("empresas", new Entity("Empresa", "id_empresa", List.of("nome_fantasia", "cnpj", "area_atuacao", "descricao", "razao_social", "tipo_id_tipo"))),
        Map.entry("projetos", new Entity("Projeto", "id_projeto", List.of("titulo", "resumo_academico", "resumo_mercadologico_ia", "data_cadastro", "status_publicacao", "area_conhecimento"))),
        Map.entry("demandas", new Entity("Demanda", "id_demanda", List.of("tipo_demanda", "titulo", "descricao", "data_publicacao", "status", "area_conhecimento", "empresa_id_empresa"))),
        Map.entry("contratos", new Entity("Contrato", "id_contrato", List.of("data", "nda", "status", "empresa_id_empresa", "projeto_id_projeto"))),
        Map.entry("planos", new Entity("Plano", "id_plano", List.of("tipo_plano", "status", "data_inicio", "data_fim"))),
        Map.entry("tipos", new Entity("Tipo", "id_tipo", List.of("governamental", "institucional"))));
    private Entity entity(String route) {
        Entity e = ENTITIES.get(route);
        if(e == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Recurso inexistente");
        return e;
    }
    public List<Map<String,Object>> list(String route) {
        Entity e=entity(route);
        return db.queryForList("SELECT * FROM dbo."+e.table()+" ORDER BY "+e.id());
    }
    public List<Map<String,Object>> catalog(String area) {
        return db.queryForList("SELECT p.*, dbo.fn_TotalInteresses(p.id_projeto) AS interesses FROM dbo.Projeto p WHERE status_publicacao=N'Publicado' AND (?='' OR area_conhecimento=?) ORDER BY titulo",area,area);
    }
    @Transactional
    public Map<String,Object> create(String route, Map<String,Object> body) {
        Entity e=entity(route);
        List<String> cols=new ArrayList<>(); List<Object> vals=new ArrayList<>();
        if(!route.equals("projetos")) { cols.add(e.id()); vals.add(body.get(e.id())); }
        for(String field:e.fields()) if(body.containsKey(field)) { cols.add(field); vals.add(body.get(field)); }
        if(cols.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Informe os campos");
        String sql="INSERT INTO dbo."+e.table()+" ("+String.join(",",cols)+") OUTPUT INSERTED."+e.id()+" VALUES ("+String.join(",",Collections.nCopies(cols.size(),"?"))+")";
        Integer id=db.queryForObject(sql,Integer.class,vals.toArray());
        if(route.equals("projetos")) {
            Object authors=body.get("pesquisadores");
            if(!(authors instanceof List<?> list) || list.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Informe pelo menos um pesquisador");
            for(Object author:new LinkedHashSet<>(list)) db.update("INSERT INTO dbo.Pesquisador_Projeto VALUES (?,?)",author,id);
        }
        return db.queryForMap("SELECT * FROM dbo."+e.table()+" WHERE "+e.id()+"=?",id);
    }
    @Transactional
    public void interesse(int empresa,int projeto) {
        if(db.update("INSERT INTO dbo.Empresa_Projeto SELECT ?,id_projeto FROM dbo.Projeto WHERE id_projeto=? AND status_publicacao=N'Publicado'",empresa,projeto)==0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Projeto não publicado ou inexistente");
    }
    public List<Map<String,Object>> vinculos(String tipo) {
        return db.queryForList(switch(tipo) {case "autorias" -> "SELECT * FROM dbo.Pesquisador_Projeto"; case "interesses" -> "SELECT * FROM dbo.Empresa_Projeto"; default -> throw new ResponseStatusException(HttpStatus.NOT_FOUND);});
    }
}
