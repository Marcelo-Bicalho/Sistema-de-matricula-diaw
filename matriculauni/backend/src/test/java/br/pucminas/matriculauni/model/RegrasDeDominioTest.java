package br.pucminas.matriculauni.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class RegrasDeDominioTest {

    @Test
    void disciplinaTemVagaAteLimiteDe60() {
        Disciplina d = new Disciplina();
        assertTrue(d.temVaga(59));
        assertFalse(d.temVaga(60));
    }

    @Test
    void disciplinaSoAtingeMinimoComTresAlunos() {
        Disciplina d = new Disciplina();
        assertFalse(d.atingiuMinimo(2));
        assertTrue(d.atingiuMinimo(3));
    }

    @Test
    void periodoSoEstaAbertoDentroDasDatasEComStatusAberto() {
        PeriodoMatricula p = new PeriodoMatricula();
        p.setDataInicio(LocalDate.now().minusDays(1));
        p.setDataFim(LocalDate.now().plusDays(1));
        assertFalse(p.estaAberto());           // ainda AGENDADO
        p.abrir();
        assertTrue(p.estaAberto());
        p.setDataFim(LocalDate.now().minusDays(1));
        assertFalse(p.estaAberto());           // fora do intervalo
        p.encerrar();
        assertEquals(StatusPeriodo.ENCERRADO, p.getStatus());
    }

    @Test
    void cancelarMatriculaAtualizaStatusEData() {
        Matricula m = new Matricula("a1", "d1", "2026/1", TipoMatricula.OBRIGATORIA);
        assertEquals(StatusMatricula.ATIVA, m.getStatus());
        m.cancelar();
        assertEquals(StatusMatricula.CANCELADA_PELO_ALUNO, m.getStatus());
        assertNotNull(m.getDataCancelamento());
    }

    @Test
    void alunoTemPerfilAluno() {
        assertEquals(Perfil.ALUNO, new Aluno().getPerfil());
    }
}
