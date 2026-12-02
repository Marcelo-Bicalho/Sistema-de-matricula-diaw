package br.pucminas.matriculauni.service;

import br.pucminas.matriculauni.dto.Dtos.CurriculoRequest;
import br.pucminas.matriculauni.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculauni.exception.RegraNegocioException;
import br.pucminas.matriculauni.model.Curriculo;
import br.pucminas.matriculauni.repository.CurriculoRepository;
import br.pucminas.matriculauni.repository.CursoRepository;
import br.pucminas.matriculauni.repository.DisciplinaRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/** RN03: a secretaria gera o currículo (disciplinas ofertadas) de cada semestre. */
@Service
public class CurriculoService {

    private final CurriculoRepository curriculoRepository;
    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;

    public CurriculoService(CurriculoRepository curriculoRepository, CursoRepository cursoRepository,
                            DisciplinaRepository disciplinaRepository) {
        this.curriculoRepository = curriculoRepository;
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
    }

    public List<Curriculo> listar() { return curriculoRepository.findAll(); }

    public Curriculo buscar(String id) {
        return curriculoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Currículo não encontrado"));
    }

    public Curriculo criar(CurriculoRequest r) {
        if (curriculoRepository.existsBySemestreAndCursoId(r.semestre(), r.cursoId())) {
            throw new RegraNegocioException("Já existe currículo para este curso neste semestre");
        }
        return salvar(new Curriculo(), r);
    }

    public Curriculo atualizar(String id, CurriculoRequest r) { return salvar(buscar(id), r); }

    public void remover(String id) { curriculoRepository.delete(buscar(id)); }

    private Curriculo salvar(Curriculo c, CurriculoRequest r) {
        if (!cursoRepository.existsById(r.cursoId())) {
            throw new RegraNegocioException("Curso não encontrado");
        }
        List<String> ids = r.disciplinaIds() == null ? List.of() : r.disciplinaIds();
        if (disciplinaRepository.findAllById(ids).size() != ids.stream().distinct().count()) {
            throw new RegraNegocioException("Há disciplinas inexistentes na lista informada");
        }
        c.setSemestre(r.semestre());
        c.setCursoId(r.cursoId());
        c.setDisciplinaIds(new ArrayList<>(ids));
        return curriculoRepository.save(c);
    }
}
