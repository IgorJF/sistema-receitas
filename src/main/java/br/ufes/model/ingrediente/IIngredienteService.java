package br.ufes.model.ingrediente;

import java.util.List;
import java.util.Optional;

public interface IIngredienteService {
    List<IngredienteDTO> listarDoDono(Long idDono);
    List<IngredienteDTO> listarVisiveisParaUsuario(Long idUsuario);
    List<IngredienteDTO> listarVisiveisPorCategoria(Long idCategoria, Long idUsuario);
    Optional<IngredienteDTO> buscarDoDono(Long idIngrediente, Long idDono);
    IngredienteDTO salvar(IngredienteDTO dto, Long idDono);
    IngredienteDTO atualizar(IngredienteDTO dto, Long idDono);
    void excluir(Long idIngrediente, Long idDono);
    long contarUsoEmReceitas(Long idIngrediente, Long idUsuario);
}
