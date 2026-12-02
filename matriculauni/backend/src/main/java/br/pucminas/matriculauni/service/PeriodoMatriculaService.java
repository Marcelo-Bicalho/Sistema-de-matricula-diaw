package br.pucminas.matriculauni.service;

import br.pucminas.matriculauni.dto.Dtos.PeriodoRequest;
import br.pucminas.matriculauni.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculauni.exception.RegraNegocioException;
import br.pucminas.matriculauni.model.Curriculo;
import br.pucminas.matriculauni.model.Disciplina;
import br.pucminas.matriculauni.model.PeriodoMatricula;
import br.pucminas.matriculauni.model.StatusDisciplina;
import br.pucminas.matriculauni.model.StatusPeriodo;
import br.pucminas.matriculauni.repository.CurriculoRepository;
import br.pucminas.matriculauni.repository.PeriodoMatriculaRepository;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class PeriodoMatriculaService {

    private final PeriodoMatriculaRepository periodoRepository;
    private final CurriculoRepository curriculoRepository;
    private final MongoTemplate mongoTemplate;

    public PeriodoMatriculaService(PeriodoMatriculaRepository periodoRepository,
                                   CurriculoRepository curriculoRepository, MongoTemplate mongoTemplate) {
        this.periodoRepository = periodoRepository;
        this.curriculoRepository = curriculoRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public List<PeriodoMatricula> listar() { return periodoRepository.findAll(); }

    public PeriodoMatricula buscar(String id) {
        return periodoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Período não encontrado"));
    }

    /** Período atualmente aberto (status ABERTO e dentro das datas), se houver. */
    public Optional<PeriodoMatricula> periodoAberto() {
        return periodoRepository.findFirstByStatus(StatusPeriodo.ABERTO).filter(PeriodoMatricula::estaAberto);
    }

    public PeriodoMatricula criar(PeriodoRequest r) {
        validarDatas(r);
        PeriodoMatricula p = new PeriodoMatricula();
        p.setSemestre(r.semestre());
        p.setDataInicio(r.dataInicio());
        p.setDataFim(r.dataFim());
        p.setStatus(StatusPeriodo.AGENDADO);
        return periodoRepository.save(p);
    }

    public PeriodoMatricula atualizar(String id, PeriodoRequest r) {
        PeriodoMatricula p = buscar(id);
        if (p.getStatus() == StatusPeriodo.ENCERRADO) {
            throw new RegraNegocioException("Período encerrado não pode ser alterado");
        }
        validarDatas(r);
        p.setSemestre(r.semestre());
        p.setDataInicio(r.dataInicio());
        p.setDataFim(r.dataFim());
        return periodoRepository.save(p);
    }

    /** Abre o período e reinicia as disciplinas ofertadas no semestre (status ABERTA, 0 inscritos). */
    public PeriodoMatricula abrir(String id) {
        PeriodoMatricula p = buscar(id);
        if (p.getStatus() != StatusPeriodo.AGENDADO) {
            throw new RegraNegocioException("Somente períodos agendados podem ser abertos");
        }
        if (periodoRepository.findFirstByStatus(StatusPeriodo.ABERTO).isPresent()) {
            throw new RegraNegocioException("Já existe um período de matrículas aberto");
        }
        Set<String> ids = new HashSet<>();
        for (Curriculo c : curriculoRepository.findBySemestre(p.getSemestre())) {
            ids.addAll(c.getDisciplinaIds());
        }
        if (ids.isEmpty()) {
            throw new RegraNegocioException("Gere o currículo do semestre antes de abrir o período");
        }
        mongoTemplate.updateMulti(new Query(Criteria.where("id").in(ids)),
                new Update().set("inscritos", 0).set("status", StatusDisciplina.ABERTA), Disciplina.class);
        p.abrir();
        return periodoRepository.save(p);
    }

    public PeriodoMatricula salvar(PeriodoMatricula p) { return periodoRepository.save(p); }

    public void remover(String id) {
        PeriodoMatricula p = buscar(id);
        if (p.getStatus() != StatusPeriodo.AGENDADO) {
            throw new RegraNegocioException("Somente períodos agendados podem ser removidos");
        }
        periodoRepository.delete(p);
    }

    private void validarDatas(PeriodoRequest r) {
        if (r.dataFim().isBefore(r.dataInicio())) {
            throw new RegraNegocioException("A data final deve ser posterior à data inicial");
        }
    }
}
