package br.pucminas.matriculauni.model;

import org.springframework.data.mongodb.core.mapping.Document;

@Document("usuarios")
public class Secretaria extends Usuario {

    private String setor;

    public Secretaria() { setPerfil(Perfil.SECRETARIA); }

    public String getSetor() { return setor; }
    public void setSetor(String setor) { this.setor = setor; }

}
