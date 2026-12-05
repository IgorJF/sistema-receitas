package br.ufes.model.receita.internal;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import br.ufes.model.receitaingrediente.internal.ReceitaIngrediente;
import br.ufes.model.tag.internal.Tag;
import br.ufes.model.tipoprato.internal.TipoPrato;
import br.ufes.model.usuario.internal.Usuario;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "receita")
public class Receita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idReceita")
    private Long idReceita;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idAutor", nullable = false)
    private Usuario autor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idTipoPrato", nullable = false)
    private TipoPrato tipoPrato;

    @Column(name = "tituloReceita", length = 150, nullable = false)
    private String tituloReceita;

    @Column(name = "descricaoReceita", columnDefinition = "TEXT")
    private String descricaoReceita;

    @Column(name = "tempoPreparoMin")
    private Integer tempoPreparoMin;

    @Column(name = "rendimentoQtd")
    private Integer rendimentoQtd;

    @Column(name = "rendimentoUnidade", length = 30)
    private String rendimentoUnidade;

    @Column(name = "urlImagem", length = 255)
    private String urlImagem;

    @Column(name = "visibilidadeReceita", length = 10, nullable = false)
    private String visibilidadeReceita;

    @Column(name = "dtCriacao", nullable = false, updatable = false)
    private LocalDateTime dtCriacao;

    @OneToMany(mappedBy = "receita", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ReceitaIngrediente> ingredientes = new ArrayList<>();

    @ManyToMany
    @JoinTable(
        name = "receita_tag",
        joinColumns = @JoinColumn(name = "idReceita"),
        inverseJoinColumns = @JoinColumn(name = "idTag")
    )
    private List<Tag> tags = new ArrayList<>();

    public Receita() {}

    @PrePersist
    protected void onCreate() {
        if (this.dtCriacao == null) {
            this.dtCriacao = LocalDateTime.now();
        }
    }

    public Long getIdReceita() { 
        return idReceita; 
    }
    public void setIdReceita(Long idReceita) { 
        this.idReceita = idReceita; 
    }

    public Usuario getAutor() { 
        return autor; 
    }
    public void setAutor(Usuario autor) { 
        this.autor = autor; 
    }

    public TipoPrato getTipoPrato() { 
        return tipoPrato; 
    }
    public void setTipoPrato(TipoPrato tipoPrato) { 
        this.tipoPrato = tipoPrato; 
    }

    public String getTituloReceita() { 
        return tituloReceita; 
    }
    public void setTituloReceita(String tituloReceita) { 
        this.tituloReceita = tituloReceita; 
    }

    public String getDescricaoReceita() { 
        return descricaoReceita; 
    }
    public void setDescricaoReceita(String descricaoReceita) { 
        this.descricaoReceita = descricaoReceita; 
    }

    public Integer getTempoPreparoMin() { 
        return tempoPreparoMin; 
    }
    public void setTempoPreparoMin(Integer tempoPreparoMin) { 
        this.tempoPreparoMin = tempoPreparoMin; 
    }

    public Integer getRendimentoQtd() { 
        return rendimentoQtd; 
    }
    public void setRendimentoQtd(Integer rendimentoQtd) { 
        this.rendimentoQtd = rendimentoQtd; 
    }

    public String getRendimentoUnidade() { 
        return rendimentoUnidade; 
    }
    public void setRendimentoUnidade(String rendimentoUnidade) { 
        this.rendimentoUnidade = rendimentoUnidade; 
    }

    public String getUrlImagem() { 
        return urlImagem; 
    }
    public void setUrlImagem(String urlImagem) { 
        this.urlImagem = urlImagem;
    }

    public String getVisibilidadeReceita() { 
        return visibilidadeReceita; 
    }
    public void setVisibilidadeReceita(String visibilidadeReceita) { 
        this.visibilidadeReceita = visibilidadeReceita; 
    }

    public LocalDateTime getDtCriacao() { 
        return dtCriacao; 
    }

    public List<ReceitaIngrediente> getIngredientes() { 
        return ingredientes; 
    }
    public void setIngredientes(List<ReceitaIngrediente> ingredientes) { 
        this.ingredientes = ingredientes; 
    }

    public List<Tag> getTags() { 
        return tags; 
    }
    public void setTags(List<Tag> tags) { 
        this.tags = tags; 
    }
}