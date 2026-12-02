package br.pucminas.matriculauni.controller;

import br.pucminas.matriculauni.dto.Dtos.AlunoNaDisciplina;
import br.pucminas.matriculauni.dto.Dtos.DisciplinaProfessor;
import br.pucminas.matriculauni.security.AuthUser;
import br.pucminas.matriculauni.service.MatriculaService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Endpoints do perfil PROFESSOR. */
@RestController
@RequestMapping("/api/professor")
public class ProfessorPortalController {

    private final MatriculaService service;

    public ProfessorPortalController(MatriculaService service) { this.service = service; }

    @GetMapping("/disciplinas")
    public List<DisciplinaProfessor> minhasDisciplinas(@AuthenticationPrincipal AuthUser user) {
        return service.disciplinasDoProfessor(user.id());
    }

    @GetMapping("/disciplinas/{id}/alunos")
    public List<AlunoNaDisciplina> alunos(@AuthenticationPrincipal AuthUser user, @PathVariable String id) {
        return service.listarAlunosPorDisciplina(user.id(), id);
    }
}
