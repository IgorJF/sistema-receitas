package br.ufes.model.tag.internal;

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
@Table(name = "tag")
public class Tag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idTag")
    private Long idTag;

    // NULL = item padrão do sistema
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idDono")
    private Usuario dono;

    @Column(name = "nomeTag", length = 50, nullable = false)
    private String nomeTag;

    public Tag() {}

    public Long getIdTag() { 
        return idTag; 
    }
    public void setIdTag(Long idTag) { 
        this.idTag = idTag; 
    }

    public String getNomeTag() { 
        return nomeTag; 
    }
    public void setNomeTag(String nomeTag) { 
        this.nomeTag = nomeTag; 
    }

    public Usuario getDono() {
        return dono;
    }
    public void setDono(Usuario dono) {
        this.dono = dono;
    }
}
