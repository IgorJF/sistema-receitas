package br.ufes.model.receitaingrediente.internal;

import br.ufes.model.ingrediente.internal.Ingrediente;
import br.ufes.model.receita.internal.Receita;
import br.ufes.model.unidademedida.internal.UnidadeMedida;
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
@Table(name = "receita_ingrediente")
public class ReceitaIngrediente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idReceitaIngrediente")
    private Long idReceitaIngrediente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idReceita", nullable = false)
    private Receita receita;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idIngrediente", nullable = false)
    private Ingrediente ingrediente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idUnidade", nullable = false)
    private UnidadeMedida unidade;

    @Column(name = "quantidade", nullable = false)
    private double quantidade;

    public ReceitaIngrediente(){}

    public Long getIdReceitaIngrediente() { 
        return idReceitaIngrediente; 
    }
    public void setIdReceitaIngrediente(Long idReceitaIngrediente) { 
        this.idReceitaIngrediente = idReceitaIngrediente; 
    }

    public Receita getReceita() { 
        return receita; 
    }
    public void setReceita(Receita receita) { 
        this.receita = receita; 
    }

    public Ingrediente getIngrediente() { 
        return ingrediente; 
    }
    public void setIngrediente(Ingrediente ingrediente) { 
        this.ingrediente = ingrediente; 
    }

    public UnidadeMedida getUnidade() { 
        return unidade; 
    }
    public void setUnidade(UnidadeMedida unidade) { 
        this.unidade = unidade;
    }

    public double getQuantidade() { 
        return quantidade; 
    }
    public void setQuantidade(double quantidade) { 
        this.quantidade = quantidade; 
    }
} 
