package br.pucminas.matriculauni.controller;

import br.pucminas.matriculauni.dto.Dtos.PeriodoRequest;
import br.pucminas.matriculauni.dto.Dtos.ResultadoFechamento;
import br.pucminas.matriculauni.model.PeriodoMatricula;
import br.pucminas.matriculauni.service.FechamentoPeriodoService;
import br.pucminas.matriculauni.service.PeriodoMatriculaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class PeriodoMatriculaController {

    private final PeriodoMatriculaService service;
    private final FechamentoPeriodoService fechamentoService;

    public PeriodoMatriculaController(PeriodoMatriculaService service, FechamentoPeriodoService fechamentoService) {
        this.service = service;
        this.fechamentoService = fechamentoService;
    }

    /** Disponível para qualquer usuário autenticado: informa se há matrícula aberta. */
    @GetMapping("/periodo-atual")
    public ResponseEntity<PeriodoMatricula> periodoAtual() {
        return service.periodoAberto().map(ResponseEntity::ok).orElse(ResponseEntity.noContent().build());
    }

    @GetMapping("/periodos-matricula")
    public List<PeriodoMatricula> listar() { return service.listar(); }

    @PostMapping("/periodos-matricula")
    @ResponseStatus(HttpStatus.CREATED)
    public PeriodoMatricula criar(@Valid @RequestBody PeriodoRequest r) { return service.criar(r); }

    @PutMapping("/periodos-matricula/{id}")
    public PeriodoMatricula atualizar(@PathVariable String id, @Valid @RequestBody PeriodoRequest r) {
        return service.atualizar(id, r);
    }

    @PostMapping("/periodos-matricula/{id}/abrir")
    public PeriodoMatricula abrir(@PathVariable String id) { return service.abrir(id); }

    @PostMapping("/periodos-matricula/{id}/encerrar")
    public List<ResultadoFechamento> encerrar(@PathVariable String id) { return fechamentoService.encerrarPeriodo(id); }

    @DeleteMapping("/periodos-matricula/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable String id) { service.remover(id); }
}
