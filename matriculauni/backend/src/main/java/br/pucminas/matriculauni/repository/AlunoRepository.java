package br.pucminas.matriculauni.repository;

import br.pucminas.matriculauni.model.Aluno;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AlunoRepository extends MongoRepository<Aluno, String> {
    boolean existsByNumeroMatricula(String numeroMatricula);
}
