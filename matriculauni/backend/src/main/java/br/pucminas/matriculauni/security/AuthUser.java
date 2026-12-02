package br.pucminas.matriculauni.security;

import br.pucminas.matriculauni.model.Perfil;

/** Usuário autenticado (principal) extraído do token JWT. */
public record AuthUser(String id, String login, Perfil perfil) { }
