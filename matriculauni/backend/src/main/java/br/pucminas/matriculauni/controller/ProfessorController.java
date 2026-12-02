package br.pucminas.matriculauni.controller;

import br.pucminas.matriculauni.dto.Dtos.UsuarioRequest;
import br.pucminas.matriculauni.dto.Dtos.UsuarioResponse;
import br.pucminas.matriculauni.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/professores")
public class ProfessorController {

    private final UsuarioService service;

    public ProfessorController(UsuarioService service) { this.service = service; }

    @GetMapping
    public List<UsuarioResponse> listar() { return service.listarProfessores(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse criar(@Valid @RequestBody UsuarioRequest r) { return service.criarProfessor(r); }

    @PutMapping("/{id}")
    public UsuarioResponse atualizar(@PathVariable String id, @Valid @RequestBody UsuarioRequest r) {
        return service.atualizarProfessor(id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable String id) { service.removerProfessor(id); }
}
