package br.pucminas.matriculauni.dto;

import br.pucminas.matriculauni.model.Perfil;
import br.pucminas.matriculauni.model.StatusDisciplina;
import br.pucminas.matriculauni.model.StatusMatricula;
import br.pucminas.matriculauni.model.TipoMatricula;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Objetos de transferência de dados (requests e responses) da API. */
public final class Dtos {

    private Dtos() { }

    public record LoginRequest(@NotBlank String login, @NotBlank String senha) { }

    public record LoginResponse(String token, String id, String nome, Perfil perfil) { }

    public record CursoRequest(@NotBlank String nome, @Min(1) int creditos, List<String> disciplinaIds) { }

    public record DisciplinaRequest(@NotBlank String codigo, @NotBlank String nome, @Min(1) int creditos, String professorId) { }

    public record UsuarioRequest(@NotBlank String nome, @NotBlank String login, String senha,
                                 String numeroMatricula, String cursoId, String departamento) { }

    public record UsuarioResponse(String id, String nome, String login, Perfil perfil,
                                  String numeroMatricula, String cursoId, String departamento) { }

    public record CurriculoRequest(@NotBlank String semestre, @NotBlank String cursoId, List<String> disciplinaIds) { }

    public record PeriodoRequest(@NotBlank String semestre, @NotNull LocalDate dataInicio, @NotNull LocalDate dataFim) { }

    public record MatriculaRequest(@NotBlank String disciplinaId, @NotNull TipoMatricula tipo) { }

    public record MatriculaResponse(String id, String disciplinaId, String disciplinaCodigo, String disciplinaNome,
                                    String semestre, TipoMatricula tipo, StatusMatricula status, LocalDateTime dataMatricula) { }

    public record DisciplinaDisponivel(String id, String codigo, String nome, int creditos, String professorNome,
                                       int inscritos, int vagasMaximas, boolean lotada, boolean jaMatriculado) { }

    public record AlunoNaDisciplina(String id, String nome, String numeroMatricula) { }

    public record DisciplinaProfessor(String id, String codigo, String nome, StatusDisciplina status, int inscritos) { }

    public record ResultadoFechamento(String disciplinaId, String codigo, String nome, int inscritos, StatusDisciplina statusFinal) { }
}
