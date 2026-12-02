package br.pucminas.matriculauni.service;

import br.pucminas.matriculauni.dto.Dtos.CursoRequest;
import br.pucminas.matriculauni.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculauni.exception.RegraNegocioException;
import br.pucminas.matriculauni.model.Curso;
import br.pucminas.matriculauni.repository.CursoRepository;
import br.pucminas.matriculauni.repository.DisciplinaRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CursoService {

    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;

    public CursoService(CursoRepository cursoRepository, DisciplinaRepository disciplinaRepository) {
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
    }

    public List<Curso> listar() { return cursoRepository.findAll(); }

    public Curso buscar(String id) {
        return cursoRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Curso não encontrado"));
    }

    public Curso criar(CursoRequest r) { return salvar(new Curso(), r); }

    public Curso atualizar(String id, CursoRequest r) { return salvar(buscar(id), r); }

    public void remover(String id) {
        cursoRepository.delete(buscar(id));
    }

    private Curso salvar(Curso curso, CursoRequest r) {
        List<String> ids = r.disciplinaIds() == null ? List.of() : r.disciplinaIds();
        if (disciplinaRepository.findAllById(ids).size() != ids.stream().distinct().count()) {
            throw new RegraNegocioException("Há disciplinas inexistentes na lista informada");
        }
        curso.setNome(r.nome());
        curso.setCreditos(r.creditos());
        curso.setDisciplinaIds(new ArrayList<>(ids));
        return cursoRepository.save(curso);
    }
}
