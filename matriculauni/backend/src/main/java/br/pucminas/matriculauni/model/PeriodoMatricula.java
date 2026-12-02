package br.pucminas.matriculauni.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDate;

@Document("periodos_matricula")
public class PeriodoMatricula {

    @Id
    private String id;
    private String semestre;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private StatusPeriodo status = StatusPeriodo.AGENDADO;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }

    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }

    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }

    public StatusPeriodo getStatus() { return status; }
    public void setStatus(StatusPeriodo status) { this.status = status; }

    /** RN05: o período só aceita matrículas se estiver ABERTO e a data atual estiver dentro do intervalo. */
    public boolean estaAberto() {
        LocalDate hoje = LocalDate.now();
        return status == StatusPeriodo.ABERTO
                && !hoje.isBefore(dataInicio)
                && !hoje.isAfter(dataFim);
    }

    public void abrir() { this.status = StatusPeriodo.ABERTO; }

    public void encerrar() { this.status = StatusPeriodo.ENCERRADO; }

}
