package br.pucminas.matriculauni.service;

import br.pucminas.matriculauni.dto.Dtos.ResultadoFechamento;
import br.pucminas.matriculauni.exception.RegraNegocioException;
import br.pucminas.matriculauni.gateway.CobrancaGateway;
import br.pucminas.matriculauni.model.Curriculo;
import br.pucminas.matriculauni.model.Disciplina;
import br.pucminas.matriculauni.model.Matricula;
import br.pucminas.matriculauni.model.PeriodoMatricula;
import br.pucminas.matriculauni.model.StatusDisciplina;
import br.pucminas.matriculauni.model.StatusMatricula;
import br.pucminas.matriculauni.model.StatusPeriodo;
import br.pucminas.matriculauni.repository.CurriculoRepository;
import br.pucminas.matriculauni.repository.DisciplinaRepository;
import br.pucminas.matriculauni.repository.MatriculaRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** RN07: ao fim do período, ativa disciplinas com 3+ alunos e cancela as demais. */
@Service
public class FechamentoPeriodoService {

    private final PeriodoMatriculaService periodoService;
    private final CurriculoRepository curriculoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaRepository matriculaRepository;
    private final CobrancaGateway cobrancaGateway;

    public FechamentoPeriodoService(PeriodoMatriculaService periodoService, CurriculoRepository curriculoRepository,
                                    DisciplinaRepository disciplinaRepository, MatriculaRepository matriculaRepository,
                                    CobrancaGateway cobrancaGateway) {
        this.periodoService = periodoService;
        this.curriculoRepository = curriculoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.matriculaRepository = matriculaRepository;
        this.cobrancaGateway = cobrancaGateway;
    }

    public List<ResultadoFechamento> encerrarPeriodo(String periodoId) {
        PeriodoMatricula periodo = periodoService.buscar(periodoId);
        if (periodo.getStatus() != StatusPeriodo.ABERTO) {
            throw new RegraNegocioException("Somente períodos abertos podem ser encerrados");
        }
        String semestre = periodo.getSemestre();

        Set<String> disciplinaIds = new HashSet<>();
        for (Curriculo c : curriculoRepository.findBySemestre(semestre)) {
            disciplinaIds.addAll(c.getDisciplinaIds());
        }

        List<ResultadoFechamento> resultados = new ArrayList<>();
        Set<String> alunosAfetados = new HashSet<>();

        for (Disciplina d : disciplinaRepository.findAllById(disciplinaIds)) {
            List<Matricula> ativas = matriculaRepository
                    .findByDisciplinaIdAndSemestreAndStatus(d.getId(), semestre, StatusMatricula.ATIVA);
            int inscritos = ativas.size();

            if (d.atingiuMinimo(inscritos)) {
                d.setStatus(StatusDisciplina.ATIVA);
            } else {
                d.setStatus(StatusDisciplina.CANCELADA);
                for (Matricula m : ativas) {
                    m.setStatus(StatusMatricula.DISCIPLINA_CANCELADA);
                    matriculaRepository.save(m);
                    alunosAfetados.add(m.getAlunoId());
                }
            }
            d.setInscritos(inscritos);
            disciplinaRepository.save(d);
            resultados.add(new ResultadoFechamento(d.getId(), d.getCodigo(), d.getNome(), inscritos, d.getStatus()));
        }

        periodo.encerrar();
        periodoService.salvar(periodo);

        // Alunos que perderam disciplinas têm a cobrança atualizada (RN08).
        for (String alunoId : alunosAfetados) {
            List<String> restantes = matriculaRepository
                    .findByAlunoIdAndSemestreAndStatus(alunoId, semestre, StatusMatricula.ATIVA)
                    .stream().map(Matricula::getDisciplinaId).toList();
            cobrancaGateway.notificar(alunoId, semestre, restantes);
        }
        return resultados;
    }
}
