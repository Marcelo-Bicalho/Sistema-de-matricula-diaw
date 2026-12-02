package br.pucminas.matriculauni.repository;

import br.pucminas.matriculauni.model.PeriodoMatricula;
import br.pucminas.matriculauni.model.StatusPeriodo;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PeriodoMatriculaRepository extends MongoRepository<PeriodoMatricula, String> {
    Optional<PeriodoMatricula> findFirstByStatus(StatusPeriodo status);
    Optional<PeriodoMatricula> findFirstByOrderByDataInicioDesc();
}
