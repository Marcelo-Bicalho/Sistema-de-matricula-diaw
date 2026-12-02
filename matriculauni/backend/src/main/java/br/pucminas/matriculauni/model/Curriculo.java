package br.pucminas.matriculauni.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.mongodb.core.index.CompoundIndex;

@Document("curriculos")
@CompoundIndex(def = "{'semestre': 1, 'cursoId': 1}", unique = true)
public class Curriculo {

    @Id
    private String id;
    private String semestre;
    private String cursoId;
    private List<String> disciplinaIds = new ArrayList<>();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }

    public String getCursoId() { return cursoId; }
    public void setCursoId(String cursoId) { this.cursoId = cursoId; }

    public List<String> getDisciplinaIds() { return disciplinaIds; }
    public void setDisciplinaIds(List<String> disciplinaIds) { this.disciplinaIds = disciplinaIds; }

    public void ofertar(String disciplinaId) {
        if (!disciplinaIds.contains(disciplinaId)) {
            disciplinaIds.add(disciplinaId);
        }
    }

}
