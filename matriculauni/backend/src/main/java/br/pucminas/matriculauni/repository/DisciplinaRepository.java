package br.pucminas.matriculauni.repository;

import br.pucminas.matriculauni.model.Disciplina;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DisciplinaRepository extends MongoRepository<Disciplina, String> {
    boolean existsByCodigo(String codigo);
    List<Disciplina> findByProfessorId(String professorId);
    boolean existsByProfessorId(String professorId);
}
