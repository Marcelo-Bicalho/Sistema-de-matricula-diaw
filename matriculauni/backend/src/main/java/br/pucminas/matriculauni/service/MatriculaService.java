package br.pucminas.matriculauni.service;

import br.pucminas.matriculauni.dto.Dtos.AlunoNaDisciplina;
import br.pucminas.matriculauni.dto.Dtos.DisciplinaDisponivel;
import br.pucminas.matriculauni.dto.Dtos.DisciplinaProfessor;
import br.pucminas.matriculauni.dto.Dtos.MatriculaResponse;
import br.pucminas.matriculauni.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculauni.exception.RegraNegocioException;
import br.pucminas.matriculauni.gateway.CobrancaGateway;
import br.pucminas.matriculauni.model.Aluno;
import br.pucminas.matriculauni.model.Curriculo;
import br.pucminas.matriculauni.model.Disciplina;
import br.pucminas.matriculauni.model.Matricula;
import br.pucminas.matriculauni.model.PeriodoMatricula;
import br.pucminas.matriculauni.model.Professor;
import br.pucminas.matriculauni.model.StatusMatricula;
import br.pucminas.matriculauni.model.TipoMatricula;
import br.pucminas.matriculauni.repository.AlunoRepository;
import br.pucminas.matriculauni.repository.CurriculoRepository;
import br.pucminas.matriculauni.repository.DisciplinaRepository;
import br.pucminas.matriculauni.repository.MatriculaRepository;
import br.pucminas.matriculauni.repository.PeriodoMatriculaRepository;
import br.pucminas.matriculauni.repository.ProfessorRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MatriculaService {

    public static final int MAX_OBRIGATORIAS = 4;
    public static final int MAX_OPTATIVAS = 2;

    private final MatriculaRepository matriculaRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final CurriculoRepository curriculoRepository;
    private final PeriodoMatriculaRepository periodoRepository;
    private final PeriodoMatriculaService periodoService;
    private final AlunoRepository alunoRepository;
    private final ProfessorRepository professorRepository;
    private final MongoTemplate mongoTemplate;
    private final CobrancaGateway cobrancaGateway;

    public MatriculaService(MatriculaRepository matriculaRepository, DisciplinaRepository disciplinaRepository,
                            CurriculoRepository curriculoRepository, PeriodoMatriculaRepository periodoRepository,
                            PeriodoMatriculaService periodoService, AlunoRepository alunoRepository,
                            ProfessorRepository professorRepository, MongoTemplate mongoTemplate,
                            CobrancaGateway cobrancaGateway) {
        this.matriculaRepository = matriculaRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.curriculoRepository = curriculoRepository;
        this.periodoRepository = periodoRepository;
        this.periodoService = periodoService;
        this.alunoRepository = alunoRepository;
        this.professorRepository = professorRepository;
        this.mongoTemplate = mongoTemplate;
        this.cobrancaGateway = cobrancaGateway;
    }

    // ------------------------------------------------------------------ aluno

    public MatriculaResponse matricular(String alunoId, String disciplinaId, TipoMatricula tipo) {
        Aluno aluno = buscarAluno(alunoId);
        PeriodoMatricula periodo = periodoAbertoOuErro();               // RN05
        String semestre = periodo.getSemestre();

        Disciplina disciplina = disciplinaRepository.findById(disciplinaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada"));

        Curriculo curriculo = curriculoRepository.findBySemestreAndCursoId(semestre, aluno.getCursoId())
                .orElseThrow(() -> new RegraNegocioException("Não há currículo ofertado para o seu curso neste semestre"));
        if (!curriculo.getDisciplinaIds().contains(disciplinaId)) {
            throw new RegraNegocioException("A disciplina não é ofertada no seu currículo neste semestre");
        }

        if (matriculaRepository.existsByAlunoIdAndDisciplinaIdAndSemestreAndStatus(
                alunoId, disciplinaId, semestre, StatusMatricula.ATIVA)) {                       // RN10
            throw new RegraNegocioException("Você já está matriculado nesta disciplina");
        }

        long ja = matriculaRepository.countByAlunoIdAndSemestreAndStatusAndTipo(
                alunoId, semestre, StatusMatricula.ATIVA, tipo);                                  // RN04
        int limite = tipo == TipoMatricula.OBRIGATORIA ? MAX_OBRIGATORIAS : MAX_OPTATIVAS;
        if (ja >= limite) {
            throw new RegraNegocioException("Limite de " + limite + " disciplinas "
                    + (tipo == TipoMatricula.OBRIGATORIA ? "obrigatórias" : "optativas") + " atingido");
        }

        if (!reservarVaga(disciplinaId)) {                                                        // RN06
            throw new RegraNegocioException("Disciplina lotada: inscrições encerradas (máximo de "
                    + Disciplina.MAX_ALUNOS + " alunos)");
        }

        Matricula matricula;
        try {
            matricula = matriculaRepository.save(new Matricula(alunoId, disciplinaId, semestre, tipo));
        } catch (DuplicateKeyException e) {
            liberarVaga(disciplinaId);
            throw new RegraNegocioException("Você já está matriculado nesta disciplina");
        } catch (RuntimeException e) {
            liberarVaga(disciplinaId);
            throw e;
        }

        notificarCobranca(alunoId, semestre);                                                     // RN08
        return paraResposta(matricula, disciplina);
    }

    public void cancelar(String alunoId, String matriculaId) {
        Matricula m = matriculaRepository.findByIdAndAlunoId(matriculaId, alunoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matrícula não encontrada"));
        if (m.getStatus() != StatusMatricula.ATIVA) {
            throw new RegraNegocioException("Esta matrícula não está ativa");
        }
        PeriodoMatricula periodo = periodoAbertoOuErro();                                         // RN05
        if (!periodo.getSemestre().equals(m.getSemestre())) {
            throw new RegraNegocioException("Só é possível cancelar matrículas do período aberto");
        }
        m.cancelar();
        matriculaRepository.save(m);
        liberarVaga(m.getDisciplinaId());
        notificarCobranca(alunoId, m.getSemestre());
    }

    public List<MatriculaResponse> listarPorAluno(String alunoId) {
        List<Matricula> matriculas = matriculaRepository.findByAlunoId(alunoId);
        Map<String, Disciplina> disciplinas = disciplinasPorId(
                matriculas.stream().map(Matricula::getDisciplinaId).collect(Collectors.toSet()));
        return matriculas.stream()
                .sorted(Comparator.comparing(Matricula::getDataMatricula).reversed())
                .map(m -> paraResposta(m, disciplinas.get(m.getDisciplinaId())))
                .toList();
    }

    public List<DisciplinaDisponivel> disciplinasDisponiveis(String alunoId) {
        Aluno aluno = buscarAluno(alunoId);
        PeriodoMatricula periodo = periodoService.periodoAberto().orElse(null);
        if (periodo == null) return List.of();

        Curriculo curriculo = curriculoRepository.findBySemestreAndCursoId(periodo.getSemestre(), aluno.getCursoId())
                .orElse(null);
        if (curriculo == null) return List.of();

        Set<String> matriculadas = matriculaRepository
                .findByAlunoIdAndSemestreAndStatus(alunoId, periodo.getSemestre(), StatusMatricula.ATIVA)
                .stream().map(Matricula::getDisciplinaId).collect(Collectors.toSet());
        Map<String, String> professores = professorRepository.findAll().stream()
                .collect(Collectors.toMap(Professor::getId, Professor::getNome));

        return disciplinaRepository.findAllById(curriculo.getDisciplinaIds()).stream()
                .map(d -> new DisciplinaDisponivel(d.getId(), d.getCodigo(), d.getNome(), d.getCreditos(),
                        professores.getOrDefault(d.getProfessorId(), "—"), d.getInscritos(), Disciplina.MAX_ALUNOS,
                        !d.temVaga(d.getInscritos()), matriculadas.contains(d.getId())))
                .sorted(Comparator.comparing(DisciplinaDisponivel::codigo))
                .toList();
    }

    // -------------------------------------------------------------- professor

    public List<DisciplinaProfessor> disciplinasDoProfessor(String professorId) {
        return disciplinaRepository.findByProfessorId(professorId).stream()
                .map(d -> new DisciplinaProfessor(d.getId(), d.getCodigo(), d.getNome(), d.getStatus(), d.getInscritos()))
                .sorted(Comparator.comparing(DisciplinaProfessor::codigo))
                .toList();
    }

    /** RN09: o professor só consulta alunos das disciplinas que leciona. */
    public List<AlunoNaDisciplina> listarAlunosPorDisciplina(String professorId, String disciplinaId) {
        Disciplina d = disciplinaRepository.findById(disciplinaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada"));
        if (!professorId.equals(d.getProfessorId())) {
            throw new RegraNegocioException("Você não leciona esta disciplina");
        }
        PeriodoMatricula referencia = periodoService.periodoAberto()
                .or(periodoRepository::findFirstByOrderByDataInicioDesc).orElse(null);
        if (referencia == null) return List.of();

        List<Matricula> matriculas = matriculaRepository.findByDisciplinaIdAndSemestreAndStatus(
                disciplinaId, referencia.getSemestre(), StatusMatricula.ATIVA);
        Map<String, Aluno> alunos = alunoRepository
                .findAllById(matriculas.stream().map(Matricula::getAlunoId).toList()).stream()
                .collect(Collectors.toMap(Aluno::getId, Function.identity()));
        return matriculas.stream()
                .map(m -> alunos.get(m.getAlunoId()))
                .filter(a -> a != null)
                .map(a -> new AlunoNaDisciplina(a.getId(), a.getNome(), a.getNumeroMatricula()))
                .sorted(Comparator.comparing(AlunoNaDisciplina::nome))
                .toList();
    }

    // ---------------------------------------------------------------- helpers

    private PeriodoMatricula periodoAbertoOuErro() {
        return periodoService.periodoAberto()
                .orElseThrow(() -> new RegraNegocioException("Não há período de matrículas aberto"));
    }

    private Aluno buscarAluno(String alunoId) {
        return alunoRepository.findById(alunoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado"));
    }

    /** Reserva uma vaga de forma atômica: só incrementa se inscritos < 60. */
    private boolean reservarVaga(String disciplinaId) {
        Query q = new Query(Criteria.where("id").is(disciplinaId).and("inscritos").lt(Disciplina.MAX_ALUNOS));
        Disciplina atualizada = mongoTemplate.findAndModify(q, new Update().inc("inscritos", 1),
                FindAndModifyOptions.options().returnNew(true), Disciplina.class);
        return atualizada != null;
    }

    private void liberarVaga(String disciplinaId) {
        Query q = new Query(Criteria.where("id").is(disciplinaId).and("inscritos").gt(0));
        mongoTemplate.updateFirst(q, new Update().inc("inscritos", -1), Disciplina.class);
    }

    private void notificarCobranca(String alunoId, String semestre) {
        List<String> ids = matriculaRepository
                .findByAlunoIdAndSemestreAndStatus(alunoId, semestre, StatusMatricula.ATIVA)
                .stream().map(Matricula::getDisciplinaId).toList();
        cobrancaGateway.notificar(alunoId, semestre, ids);
    }

    private Map<String, Disciplina> disciplinasPorId(Set<String> ids) {
        return disciplinaRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Disciplina::getId, Function.identity()));
    }

    private MatriculaResponse paraResposta(Matricula m, Disciplina d) {
        return new MatriculaResponse(m.getId(), m.getDisciplinaId(),
                d == null ? null : d.getCodigo(), d == null ? null : d.getNome(),
                m.getSemestre(), m.getTipo(), m.getStatus(), m.getDataMatricula());
    }
}
