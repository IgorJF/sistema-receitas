package br.ufes.model.unidademedida.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "unidade_medida")
public class UnidadeMedida {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idUnidade")
    private Long idUnidade;

    @Column(name = "nomeUnidade", length = 40, nullable = false)
    private String nomeUnidade;

    @Column(name = "siglaUnidade", length = 15, nullable = false)
    private String siglaUnidade;

    public UnidadeMedida() {}

    public Long getIdUnidade() { 
        return idUnidade; 
    }
    public void setIdUnidade(Long idUnidade) { 
        this.idUnidade = idUnidade; 
    }

    public String getNomeUnidade() { 
        return nomeUnidade; 
    }
    public void setNomeUnidade(String nomeUnidade) { 
        this.nomeUnidade = nomeUnidade; 
    }

    public String getSiglaUnidade() { 
        return siglaUnidade; 
    }
    public void setSiglaUnidade(String siglaUnidade) { 
        this.siglaUnidade = siglaUnidade;
    }
}