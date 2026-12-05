package br.ufes.model.unidademedida;

import java.util.List;
import java.util.Optional;

public interface IUnidadeMedidaService {
    List<UnidadeMedidaDTO> listarTodos();
    List<UnidadeMedidaDTO> listarVisiveisParaUsuario(Long idUsuario);
    Optional<UnidadeMedidaDTO> buscarPorId(Long idUnidade);
    UnidadeMedidaDTO salvar(UnidadeMedidaDTO dto, Long idDono);
    UnidadeMedidaDTO atualizar(UnidadeMedidaDTO dto, Long idDono);
    void excluir(Long idUnidade, Long idDono);
    long contarUso(Long idUnidade, Long idUsuario);
}
