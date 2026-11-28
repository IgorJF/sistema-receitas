package br.ufes.model.receitaingrediente;

public class ReceitaIngredienteDTO {
    private Long idReceitaIngrediente;
    private Long idReceita;
    private Long idIngrediente;
    private Long idUnidade;
    private double quantidade;

    public Long getIdReceitaIngrediente() {
        return idReceitaIngrediente;
    }

    public void setIdReceitaIngrediente(Long idReceitaIngrediente) {
        this.idReceitaIngrediente = idReceitaIngrediente;
    }

    public Long getIdReceita() {
        return idReceita;
    }

    public void setIdReceita(Long idReceita) {
        this.idReceita = idReceita;
    }

    public Long getIdIngrediente() {
        return idIngrediente;
    }

    public void setIdIngrediente(Long idIngrediente) {
        this.idIngrediente = idIngrediente;
    }

    public Long getIdUnidade() {
        return idUnidade;
    }

    public void setIdUnidade(Long idUnidade) {
        this.idUnidade = idUnidade;
    }

    public double getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(double quantidade) {
        this.quantidade = quantidade;
    }
}
