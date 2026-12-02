package br.pucminas.matriculauni.repository;

import br.pucminas.matriculauni.model.Matricula;
import br.pucminas.matriculauni.model.StatusMatricula;
import br.pucminas.matriculauni.model.TipoMatricula;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface MatriculaRepository extends MongoRepository<Matricula, String> {
    List<Matricula> findByAlunoId(String alunoId);
    List<Matricula> findByAlunoIdAndSemestreAndStatus(String alunoId, String semestre, StatusMatricula status);
    List<Matricula> findByDisciplinaIdAndSemestreAndStatus(String disciplinaId, String semestre, StatusMatricula status);
    Optional<Matricula> findByIdAndAlunoId(String id, String alunoId);
    boolean existsByAlunoIdAndDisciplinaIdAndSemestreAndStatus(String alunoId, String disciplinaId, String semestre, StatusMatricula status);
    long countByAlunoIdAndSemestreAndStatusAndTipo(String alunoId, String semestre, StatusMatricula status, TipoMatricula tipo);
    long countByDisciplinaIdAndSemestreAndStatus(String disciplinaId, String semestre, StatusMatricula status);
    boolean existsByDisciplinaIdAndStatus(String disciplinaId, StatusMatricula status);
    boolean existsByAlunoIdAndStatus(String alunoId, StatusMatricula status);
}
