package br.ufes.model.tipoprato.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tipo_prato")
public class TipoPrato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idTipoPrato")
    private Long idTipoPrato;

    @Column(name = "nomeTipoPrato", length = 60, nullable = false)
    private String nomeTipoPrato;

    public TipoPrato() {}

    public Long getIdTipoPrato() { 
        return idTipoPrato; 
    }
    public void setIdTipoPrato(Long idTipoPrato) { 
        this.idTipoPrato = idTipoPrato; 
    }

    public String getNomeTipoPrato() { 
        return nomeTipoPrato; 
    }
    public void setNomeTipoPrato(String nomeTipoPrato) { 
        this.nomeTipoPrato = nomeTipoPrato; 
    }
}