package br.ufes.model.categoriaingrediente;

import java.util.List;
import java.util.Optional;

public interface ICategoriaIngredienteService {
    List<CategoriaIngredienteDTO> listarTodos();
    List<CategoriaIngredienteDTO> listarVisiveisParaUsuario(Long idUsuario);
    Optional<CategoriaIngredienteDTO> buscarPorId(Long idCategoria);
    CategoriaIngredienteDTO salvar(CategoriaIngredienteDTO dto, Long idDono);
    CategoriaIngredienteDTO atualizar(CategoriaIngredienteDTO dto, Long idDono);
    void excluir(Long idCategoria, Long idDono);
    long contarIngredientes(Long idCategoria, Long idUsuario);
}
