package br.pucminas.matriculauni.controller;

import br.pucminas.matriculauni.dto.Dtos.DisciplinaDisponivel;
import br.pucminas.matriculauni.dto.Dtos.MatriculaRequest;
import br.pucminas.matriculauni.dto.Dtos.MatriculaResponse;
import br.pucminas.matriculauni.security.AuthUser;
import br.pucminas.matriculauni.service.MatriculaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Endpoints do perfil ALUNO. */
@RestController
@RequestMapping("/api")
public class MatriculaController {

    private final MatriculaService service;

    public MatriculaController(MatriculaService service) { this.service = service; }

    @GetMapping("/aluno/disciplinas-disponiveis")
    public List<DisciplinaDisponivel> disponiveis(@AuthenticationPrincipal AuthUser user) {
        return service.disciplinasDisponiveis(user.id());
    }

    @GetMapping("/aluno/matriculas")
    public List<MatriculaResponse> minhasMatriculas(@AuthenticationPrincipal AuthUser user) {
        return service.listarPorAluno(user.id());
    }

    @PostMapping("/matriculas")
    @ResponseStatus(HttpStatus.CREATED)
    public MatriculaResponse matricular(@AuthenticationPrincipal AuthUser user, @Valid @RequestBody MatriculaRequest r) {
        return service.matricular(user.id(), r.disciplinaId(), r.tipo());
    }

    @DeleteMapping("/matriculas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelar(@AuthenticationPrincipal AuthUser user, @PathVariable String id) {
        service.cancelar(user.id(), id);
    }
}
