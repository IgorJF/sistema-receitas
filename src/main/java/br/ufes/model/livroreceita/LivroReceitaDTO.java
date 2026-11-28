package br.ufes.model.livroreceita;

import java.time.LocalDate;
import java.util.List;

public class LivroReceitaDTO {
    private Long idLivro;
    private Long idDono;
    private String nomeLivro;
    private String descricaoLivro;
    private String urlCapa;
    private String visibilidadeLivro;
    private LocalDate dtCriacao;
    private List<Long> receitaIds;

    public Long getIdLivro() {
        return idLivro;
    }

    public void setIdLivro(Long idLivro) {
        this.idLivro = idLivro;
    }

    public Long getIdDono() {
        return idDono;
    }

    public void setIdDono(Long idDono) {
        this.idDono = idDono;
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

    public void setDtCriacao(LocalDate dtCriacao) {
        this.dtCriacao = dtCriacao;
    }

    public List<Long> getReceitaIds() {
        return receitaIds;
    }

    public void setReceitaIds(List<Long> receitaIds) {
        this.receitaIds = receitaIds;
    }
}
