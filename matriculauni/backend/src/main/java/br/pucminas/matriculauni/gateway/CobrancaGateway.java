package br.pucminas.matriculauni.gateway;

import java.util.List;

/** Porta de integração com o sistema de cobranças (RN08). */
public interface CobrancaGateway {
    void notificar(String alunoId, String semestre, List<String> disciplinaIds);
}
