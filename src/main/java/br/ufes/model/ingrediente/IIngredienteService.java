package br.ufes.model.ingrediente;

import java.util.List;
import java.util.Optional;

public interface IIngredienteService {
    List<IngredienteDTO> listarTodos();
    List<IngredienteDTO> listarPorCategoria(Long idCategoria);
    Optional<IngredienteDTO> buscarPorId(Long idIngrediente);
    IngredienteDTO salvar(IngredienteDTO dto);
    IngredienteDTO atualizar(IngredienteDTO dto);
    void excluir(Long idIngrediente);
}
