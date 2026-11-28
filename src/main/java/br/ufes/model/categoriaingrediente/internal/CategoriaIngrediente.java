package br.ufes.model.categoriaingrediente.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "categoria_ingrediente")
public class CategoriaIngrediente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idCategoria")
    private Long idCategoria;

    @Column(name = "nomeCategoria", length = 60, nullable = false)
    private String nomeCategoria;

    public CategoriaIngrediente() {}

    public Long getIdCategoria() { 
        return idCategoria; 
    }
    public void setIdCategoria(Long idCategoria) { 
        this.idCategoria = idCategoria; 
    }

    public String getNomeCategoria() { 
        return nomeCategoria; 
    }
    public void setNomeCategoria(String nomeCategoria) { 
        this.nomeCategoria = nomeCategoria; 
    }
}