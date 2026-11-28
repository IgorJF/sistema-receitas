package br.ufes.model.livroreceita.internal;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import br.ufes.model.receita.internal.Receita;
import br.ufes.model.usuario.internal.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "livro_receita")
public class LivroReceita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idLivro")
    private Long idLivro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idDono", nullable = false)
    private Usuario dono;

    @Column(name = "nomeLivro", length = 120, nullable = false)
    private String nomeLivro;

    @Column(name = "descricaoLivro", columnDefinition = "TEXT")
    private String descricaoLivro;

    @Column(name = "urlCapa", length = 255)
    private String urlCapa;

    @Column(name = "visibilidadeLivro", length = 10, nullable = false)
    private String visibilidadeLivro;

    @Column(name = "dtCriacao", nullable = false, updatable = false)
    private LocalDate dtCriacao;

    @ManyToMany
    @JoinTable(
        name = "receita_livro",
        joinColumns = @JoinColumn(name = "idLivro"),
        inverseJoinColumns = @JoinColumn(name = "idReceita")
    )
    private List<Receita> receitas = new ArrayList<>();

    public LivroReceita() {}

    @PrePersist
    protected void onCreate() {
        if (this.dtCriacao == null) {
            this.dtCriacao = LocalDate.now();
        }
    }

    public Long getIdLivro() { 
        return idLivro; 
    }
    public void setIdLivro(Long idLivro) { 
        this.idLivro = idLivro; 
    }

    public Usuario getDono() { 
        return dono; 
    }
    public void setDono(Usuario dono) { 
        this.dono = dono; 
    }

    public String getNomeLivro() { 
        return nomeLivro; 
    }
    public void setNomeLivro(String nomeLivro) { 
        this.nomeLivro = nomeLivro; 
    }

    public String getDescricaoLivro() { 
        return descricaoLivro; 
    }
    public void setDescricaoLivro(String descricaoLivro) { 
        this.descricaoLivro = descricaoLivro; 
    }

    public String getUrlCapa() { 
        return urlCapa; 
    }
    public void setUrlCapa(String urlCapa) { 
        this.urlCapa = urlCapa; 
    }

    public String getVisibilidadeLivro() { 
        return visibilidadeLivro; 
    }
    public void setVisibilidadeLivro(String visibilidadeLivro) { 
        this.visibilidadeLivro = visibilidadeLivro; 
    }

    public LocalDate getDtCriacao() { 
        return dtCriacao; 
    }

    public List<Receita> getReceitas() { 
        return receitas; 
    }
    public void setReceitas(List<Receita> receitas) { 
        this.receitas = receitas; 
    }
}