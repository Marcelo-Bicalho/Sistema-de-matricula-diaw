package br.pucminas.matriculauni.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

@Document("disciplinas")
public class Disciplina {

    @Id
    private String id;
    @Indexed(unique = true)
    private String codigo;
    private String nome;
    private int creditos;
    private String professorId;
    private StatusDisciplina status = StatusDisciplina.ABERTA;
    private int inscritos;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public int getCreditos() { return creditos; }
    public void setCreditos(int creditos) { this.creditos = creditos; }

    public String getProfessorId() { return professorId; }
    public void setProfessorId(String professorId) { this.professorId = professorId; }

    public StatusDisciplina getStatus() { return status; }
    public void setStatus(StatusDisciplina status) { this.status = status; }

    public int getInscritos() { return inscritos; }
    public void setInscritos(int inscritos) { this.inscritos = inscritos; }

    public static final int MAX_ALUNOS = 60;
    public static final int MIN_ALUNOS = 3;

    /** RN06: ainda há vaga enquanto o total de inscritos for menor que 60. */
    public boolean temVaga(int inscritos) {
        return inscritos < MAX_ALUNOS;
    }

    /** RN07: a disciplina só é ativada com pelo menos 3 inscritos. */
    public boolean atingiuMinimo(int inscritos) {
        return inscritos >= MIN_ALUNOS;
    }

}
