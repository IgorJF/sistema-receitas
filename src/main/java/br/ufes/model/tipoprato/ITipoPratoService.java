package br.ufes.model.tipoprato;

import java.util.List;
import java.util.Optional;

public interface ITipoPratoService {
    List<TipoPratoDTO> listarTodos();
    List<TipoPratoDTO> listarVisiveisParaUsuario(Long idUsuario);
    Optional<TipoPratoDTO> buscarPorId(Long idTipoPrato);
    TipoPratoDTO salvar(TipoPratoDTO dto, Long idDono);
    TipoPratoDTO atualizar(TipoPratoDTO dto, Long idDono);
    void excluir(Long idTipoPrato, Long idDono);
    long contarReceitas(Long idTipoPrato, Long idUsuario);
}
