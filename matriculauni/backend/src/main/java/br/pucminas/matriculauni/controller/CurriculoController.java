package br.pucminas.matriculauni.controller;

import br.pucminas.matriculauni.dto.Dtos.CurriculoRequest;
import br.pucminas.matriculauni.model.Curriculo;
import br.pucminas.matriculauni.service.CurriculoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/curriculos")
public class CurriculoController {

    private final CurriculoService service;

    public CurriculoController(CurriculoService service) { this.service = service; }

    @GetMapping
    public List<Curriculo> listar() { return service.listar(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Curriculo criar(@Valid @RequestBody CurriculoRequest r) { return service.criar(r); }

    @PutMapping("/{id}")
    public Curriculo atualizar(@PathVariable String id, @Valid @RequestBody CurriculoRequest r) {
        return service.atualizar(id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable String id) { service.remover(id); }
}
