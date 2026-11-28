package br.ufes.model.tag.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tag")
public class Tag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idTag")
    private Long idTag;

    @Column(name = "nomeTag", length = 50, nullable = false, unique = true)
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
}