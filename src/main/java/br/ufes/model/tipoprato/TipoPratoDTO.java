package br.ufes.model.tipoprato;

public class TipoPratoDTO {
    private Long idTipoPrato;
    private Long idDono;
    private String nomeTipoPrato;

    public Long getIdTipoPrato() {
        return idTipoPrato;
    }

    public void setIdTipoPrato(Long idTipoPrato) {
        this.idTipoPrato = idTipoPrato;
    }

    public String getNomeTipoPrato() {
        return nomeTipoPrato;
    }

    public void setNomeTipoPrato(String nomeTipoPrato) {
        this.nomeTipoPrato = nomeTipoPrato;
    }

    public Long getIdDono() {
        return idDono;
    }

    public void setIdDono(Long idDono) {
        this.idDono = idDono;
    }
}
