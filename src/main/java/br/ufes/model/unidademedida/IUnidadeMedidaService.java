package br.ufes.model.unidademedida;

import java.util.List;
import java.util.Optional;

public interface IUnidadeMedidaService {
    List<UnidadeMedidaDTO> listarTodos();
    Optional<UnidadeMedidaDTO> buscarPorId(Long idUnidade);
    UnidadeMedidaDTO salvar(UnidadeMedidaDTO dto);
    UnidadeMedidaDTO atualizar(UnidadeMedidaDTO dto);
    void excluir(Long idUnidade);
    long contarUso(Long idUnidade);
}
