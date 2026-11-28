package br.ufes.model.receita;

import java.time.LocalDateTime;
import java.util.List;

import br.ufes.model.receitaingrediente.ReceitaIngredienteDTO;

public class ReceitaDTO {
    private Long idReceita;
    private Long idAutor;
    private Long idTipoPrato;
    private String tituloReceita;
    private String descricaoReceita;
    private Integer tempoPreparoMin;
    private Integer rendimentoQtd;
    private String rendimentoUnidade;
    private String urlImagem;
    private String visibilidadeReceita;
    private LocalDateTime dtCriacao;
    private List<ReceitaIngredienteDTO> ingredientes;
    private List<Long> tagIds;

    public Long getIdReceita() {
        return idReceita;
    }

    public void setIdReceita(Long idReceita) {
        this.idReceita = idReceita;
    }

    public Long getIdAutor() {
        return idAutor;
    }

    public void setIdAutor(Long idAutor) {
        this.idAutor = idAutor;
    }

    public Long getIdTipoPrato() {
        return idTipoPrato;
    }

    public void setIdTipoPrato(Long idTipoPrato) {
        this.idTipoPrato = idTipoPrato;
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

    public void setDtCriacao(LocalDateTime dtCriacao) {
        this.dtCriacao = dtCriacao;
    }

    public List<ReceitaIngredienteDTO> getIngredientes() {
        return ingredientes;
    }

    public void setIngredientes(List<ReceitaIngredienteDTO> ingredientes) {
        this.ingredientes = ingredientes;
    }

    public List<Long> getTagIds() {
        return tagIds;
    }

    public void setTagIds(List<Long> tagIds) {
        this.tagIds = tagIds;
    }
}
