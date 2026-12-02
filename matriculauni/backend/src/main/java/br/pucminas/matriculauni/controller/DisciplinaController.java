package br.pucminas.matriculauni.controller;

import br.pucminas.matriculauni.dto.Dtos.DisciplinaRequest;
import br.pucminas.matriculauni.model.Disciplina;
import br.pucminas.matriculauni.service.DisciplinaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/disciplinas")
public class DisciplinaController {

    private final DisciplinaService service;

    public DisciplinaController(DisciplinaService service) { this.service = service; }

    @GetMapping
    public List<Disciplina> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public Disciplina buscar(@PathVariable String id) { return service.buscar(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Disciplina criar(@Valid @RequestBody DisciplinaRequest r) { return service.criar(r); }

    @PutMapping("/{id}")
    public Disciplina atualizar(@PathVariable String id, @Valid @RequestBody DisciplinaRequest r) {
        return service.atualizar(id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable String id) { service.remover(id); }
}
