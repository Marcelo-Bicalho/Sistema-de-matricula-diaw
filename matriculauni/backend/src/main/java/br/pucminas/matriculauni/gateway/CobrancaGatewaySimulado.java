package br.pucminas.matriculauni.gateway;

import br.pucminas.matriculauni.model.Cobranca;
import br.pucminas.matriculauni.repository.CobrancaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Simula o sistema de cobranças externo registrando a notificação no MongoDB. */
@Component
public class CobrancaGatewaySimulado implements CobrancaGateway {

    private static final Logger log = LoggerFactory.getLogger(CobrancaGatewaySimulado.class);

    private final CobrancaRepository cobrancaRepository;

    public CobrancaGatewaySimulado(CobrancaRepository cobrancaRepository) {
        this.cobrancaRepository = cobrancaRepository;
    }

    @Override
    public void notificar(String alunoId, String semestre, List<String> disciplinaIds) {
        Cobranca cobranca = cobrancaRepository.findByAlunoIdAndSemestre(alunoId, semestre).orElseGet(Cobranca::new);
        cobranca.setAlunoId(alunoId);
        cobranca.setSemestre(semestre);
        cobranca.setDisciplinaIds(new ArrayList<>(disciplinaIds));
        cobranca.setNotificadoEm(LocalDateTime.now());
        cobrancaRepository.save(cobranca);
        log.info("Cobrança notificada: aluno={} semestre={} disciplinas={}", alunoId, semestre, disciplinaIds);
    }
}
