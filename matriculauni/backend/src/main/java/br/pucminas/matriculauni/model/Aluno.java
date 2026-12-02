package br.pucminas.matriculauni.model;

import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

@Document("usuarios")
public class Aluno extends Usuario {

    @Indexed(unique = true, sparse = true)
    private String numeroMatricula;
    private String cursoId;

    public Aluno() { setPerfil(Perfil.ALUNO); }

    public String getNumeroMatricula() { return numeroMatricula; }
    public void setNumeroMatricula(String numeroMatricula) { this.numeroMatricula = numeroMatricula; }

    public String getCursoId() { return cursoId; }
    public void setCursoId(String cursoId) { this.cursoId = cursoId; }

}
