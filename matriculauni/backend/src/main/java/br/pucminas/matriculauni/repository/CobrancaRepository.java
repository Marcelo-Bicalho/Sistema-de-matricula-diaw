package br.pucminas.matriculauni.repository;

import br.pucminas.matriculauni.model.Cobranca;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface CobrancaRepository extends MongoRepository<Cobranca, String> {
    Optional<Cobranca> findByAlunoIdAndSemestre(String alunoId, String semestre);
}
