package br.pucminas.matriculauni.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document("cobrancas")
public class Cobranca {

    @Id
    private String id;
    private String alunoId;
    private String semestre;
    private List<String> disciplinaIds = new ArrayList<>();
    private LocalDateTime notificadoEm;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAlunoId() { return alunoId; }
    public void setAlunoId(String alunoId) { this.alunoId = alunoId; }

    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }

    public List<String> getDisciplinaIds() { return disciplinaIds; }
    public void setDisciplinaIds(List<String> disciplinaIds) { this.disciplinaIds = disciplinaIds; }

    public LocalDateTime getNotificadoEm() { return notificadoEm; }
    public void setNotificadoEm(LocalDateTime notificadoEm) { this.notificadoEm = notificadoEm; }

}
