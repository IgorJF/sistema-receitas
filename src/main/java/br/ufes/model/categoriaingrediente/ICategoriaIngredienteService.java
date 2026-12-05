package br.ufes.model.categoriaingrediente;

import java.util.List;
import java.util.Optional;

public interface ICategoriaIngredienteService {
    List<CategoriaIngredienteDTO> listarTodos();
    Optional<CategoriaIngredienteDTO> buscarPorId(Long idCategoria);
    CategoriaIngredienteDTO salvar(CategoriaIngredienteDTO dto);
    CategoriaIngredienteDTO atualizar(CategoriaIngredienteDTO dto);
    void excluir(Long idCategoria);
    long contarIngredientes(Long idCategoria);
}
