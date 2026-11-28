package br.ufes.model.receitaingrediente;

import java.util.List;
import java.util.Optional;

public interface IReceitaIngredienteService {
    List<ReceitaIngredienteDTO> listarPorReceita(Long idReceita);
    Optional<ReceitaIngredienteDTO> buscarPorId(Long idReceitaIngrediente);
    ReceitaIngredienteDTO salvar(ReceitaIngredienteDTO dto);
    ReceitaIngredienteDTO atualizar(ReceitaIngredienteDTO dto);
    void excluir(Long idReceitaIngrediente);
}
