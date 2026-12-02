package br.pucminas.matriculauni.controller;

import br.pucminas.matriculauni.dto.Dtos.CursoRequest;
import br.pucminas.matriculauni.model.Curso;
import br.pucminas.matriculauni.service.CursoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cursos")
public class CursoController {

    private final CursoService service;

    public CursoController(CursoService service) { this.service = service; }

    @GetMapping
    public List<Curso> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public Curso buscar(@PathVariable String id) { return service.buscar(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Curso criar(@Valid @RequestBody CursoRequest r) { return service.criar(r); }

    @PutMapping("/{id}")
    public Curso atualizar(@PathVariable String id, @Valid @RequestBody CursoRequest r) { return service.atualizar(id, r); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable String id) { service.remover(id); }
}
