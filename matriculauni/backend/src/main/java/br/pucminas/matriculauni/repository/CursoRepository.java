package br.pucminas.matriculauni.repository;

import br.pucminas.matriculauni.model.Curso;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CursoRepository extends MongoRepository<Curso, String> {
}
