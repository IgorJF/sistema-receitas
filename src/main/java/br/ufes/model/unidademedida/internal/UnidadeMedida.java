package br.ufes.model.unidademedida.internal;

import br.ufes.model.usuario.internal.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "unidade_medida")
public class UnidadeMedida {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idUnidade")
    private Long idUnidade;

    // NULL = item padrão do sistema
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idDono")
    private Usuario dono;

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

    public Usuario getDono() {
        return dono;
    }
    public void setDono(Usuario dono) {
        this.dono = dono;
    }
}
