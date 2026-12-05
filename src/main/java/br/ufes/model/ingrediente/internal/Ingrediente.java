package br.ufes.model.ingrediente.internal;

import br.ufes.model.categoriaingrediente.internal.CategoriaIngrediente;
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
@Table(name = "ingrediente")
public class Ingrediente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idIngrediente")
    private Long idIngrediente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idCategoria", nullable = false)
    private CategoriaIngrediente categoria;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idDono")
    private Usuario dono;

    @Column(name = "nomeIngrediente", length = 100, nullable = false)
    private String nomeIngrediente;

    public Ingrediente() {}

    public Long getIdIngrediente() { 
        return idIngrediente; 
    }
    public void setIdIngrediente(Long idIngrediente) { 
        this.idIngrediente = idIngrediente; 
    }

    public CategoriaIngrediente getCategoria() {
        return categoria; 
    }
    public void setCategoria(CategoriaIngrediente categoria) { 
        this.categoria = categoria; 
    }

    public Usuario getDono() {
        return dono;
    }

    public void setDono(Usuario dono) {
        this.dono = dono;
    }

    public String getNomeIngrediente() { 
        return nomeIngrediente; 
    }
    public void setNomeIngrediente(String nomeIngrediente) { 
        this.nomeIngrediente = nomeIngrediente; 
    }
}