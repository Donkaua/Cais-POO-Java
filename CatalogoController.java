package br.edu.recife.cais.controller;
import java.util.*;
import br.edu.recife.cais.service.CatalogoService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.dao.DataIntegrityViolationException;
@RestController
@RequestMapping("/api")
public class CatalogoController {
    private final CatalogoService service;
    public CatalogoController(CatalogoService service) {this.service=service;}
    @GetMapping("/catalogo") public List<Map<String,Object>> catalogo(@RequestParam(defaultValue="") String area){return service.catalog(area);}
    @GetMapping("/vinculos/{tipo}") public List<Map<String,Object>> vinculos(@PathVariable String tipo){return service.vinculos(tipo);}
    @GetMapping("/{route}") public List<Map<String,Object>> list(@PathVariable String route){return service.list(route);}
    @PostMapping("/{route}") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> create(@PathVariable String route,@RequestBody Map<String,Object> body){return service.create(route,body);}
    public record Interesse(int empresa,int projeto) {}
    @PostMapping("/interesses") @ResponseStatus(HttpStatus.NO_CONTENT) public void interesse(@RequestBody Interesse i){service.interesse(i.empresa(),i.projeto());}
    @ExceptionHandler(DataIntegrityViolationException.class) public ResponseEntity<Map<String,String>> invalid(){return ResponseEntity.badRequest().body(Map.of("message","Dados inválidos, duplicados ou vínculo inexistente."));}
}
