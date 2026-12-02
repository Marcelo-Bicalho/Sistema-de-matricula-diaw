package br.pucminas.matriculauni.repository;

import br.pucminas.matriculauni.model.Curriculo;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface CurriculoRepository extends MongoRepository<Curriculo, String> {
    List<Curriculo> findBySemestre(String semestre);
    Optional<Curriculo> findBySemestreAndCursoId(String semestre, String cursoId);
    boolean existsBySemestreAndCursoId(String semestre, String cursoId);
}
