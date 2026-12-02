package br.pucminas.matriculauni.service;

import br.pucminas.matriculauni.dto.Dtos.DisciplinaRequest;
import br.pucminas.matriculauni.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculauni.exception.RegraNegocioException;
import br.pucminas.matriculauni.model.Disciplina;
import br.pucminas.matriculauni.model.StatusMatricula;
import br.pucminas.matriculauni.repository.DisciplinaRepository;
import br.pucminas.matriculauni.repository.MatriculaRepository;
import br.pucminas.matriculauni.repository.ProfessorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DisciplinaService {

    private final DisciplinaRepository disciplinaRepository;
    private final ProfessorRepository professorRepository;
    private final MatriculaRepository matriculaRepository;

    public DisciplinaService(DisciplinaRepository disciplinaRepository, ProfessorRepository professorRepository,
                             MatriculaRepository matriculaRepository) {
        this.disciplinaRepository = disciplinaRepository;
        this.professorRepository = professorRepository;
        this.matriculaRepository = matriculaRepository;
    }

    public List<Disciplina> listar() { return disciplinaRepository.findAll(); }

    public Disciplina buscar(String id) {
        return disciplinaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada"));
    }

    public Disciplina criar(DisciplinaRequest r) {
        if (disciplinaRepository.existsByCodigo(r.codigo())) {
            throw new RegraNegocioException("Já existe disciplina com o código " + r.codigo());
        }
        return salvar(new Disciplina(), r);
    }

    public Disciplina atualizar(String id, DisciplinaRequest r) {
        Disciplina d = buscar(id);
        if (!d.getCodigo().equals(r.codigo()) && disciplinaRepository.existsByCodigo(r.codigo())) {
            throw new RegraNegocioException("Já existe disciplina com o código " + r.codigo());
        }
        return salvar(d, r);
    }

    public void remover(String id) {
        Disciplina d = buscar(id);
        if (matriculaRepository.existsByDisciplinaIdAndStatus(id, StatusMatricula.ATIVA)) {
            throw new RegraNegocioException("Não é possível remover disciplina com matrículas ativas");
        }
        disciplinaRepository.delete(d);
    }

    private Disciplina salvar(Disciplina d, DisciplinaRequest r) {
        if (r.professorId() != null && !r.professorId().isBlank() && !professorRepository.existsById(r.professorId())) {
            throw new RegraNegocioException("Professor não encontrado");
        }
        d.setCodigo(r.codigo());
        d.setNome(r.nome());
        d.setCreditos(r.creditos());
        d.setProfessorId(r.professorId() == null || r.professorId().isBlank() ? null : r.professorId());
        return disciplinaRepository.save(d);
    }
}
