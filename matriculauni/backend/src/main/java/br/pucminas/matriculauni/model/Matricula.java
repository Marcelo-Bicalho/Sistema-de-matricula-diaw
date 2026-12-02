package br.pucminas.matriculauni.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import org.springframework.data.mongodb.core.index.CompoundIndex;

@Document("matriculas")
@CompoundIndex(def = "{'alunoId': 1, 'disciplinaId': 1, 'semestre': 1}", unique = true, partialFilter = "{'status': 'ATIVA'}")
public class Matricula {

    @Id
    private String id;
    private String alunoId;
    private String disciplinaId;
    private String semestre;
    private TipoMatricula tipo;
    private StatusMatricula status = StatusMatricula.ATIVA;
    private LocalDateTime dataMatricula;
    private LocalDateTime dataCancelamento;

    public Matricula() { }

    public Matricula(String alunoId, String disciplinaId, String semestre, TipoMatricula tipo) {
        this.alunoId = alunoId;
        this.disciplinaId = disciplinaId;
        this.semestre = semestre;
        this.tipo = tipo;
        this.status = StatusMatricula.ATIVA;
        this.dataMatricula = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAlunoId() { return alunoId; }
    public void setAlunoId(String alunoId) { this.alunoId = alunoId; }

    public String getDisciplinaId() { return disciplinaId; }
    public void setDisciplinaId(String disciplinaId) { this.disciplinaId = disciplinaId; }

    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }

    public TipoMatricula getTipo() { return tipo; }
    public void setTipo(TipoMatricula tipo) { this.tipo = tipo; }

    public StatusMatricula getStatus() { return status; }
    public void setStatus(StatusMatricula status) { this.status = status; }

    public LocalDateTime getDataMatricula() { return dataMatricula; }
    public void setDataMatricula(LocalDateTime dataMatricula) { this.dataMatricula = dataMatricula; }

    public LocalDateTime getDataCancelamento() { return dataCancelamento; }
    public void setDataCancelamento(LocalDateTime dataCancelamento) { this.dataCancelamento = dataCancelamento; }

    public void cancelar() {
        this.status = StatusMatricula.CANCELADA_PELO_ALUNO;
        this.dataCancelamento = LocalDateTime.now();
    }

}
