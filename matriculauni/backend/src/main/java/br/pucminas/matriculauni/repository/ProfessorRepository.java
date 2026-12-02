package br.pucminas.matriculauni.repository;

import br.pucminas.matriculauni.model.Professor;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProfessorRepository extends MongoRepository<Professor, String> {
}
