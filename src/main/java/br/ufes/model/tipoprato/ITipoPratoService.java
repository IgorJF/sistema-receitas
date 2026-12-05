package br.ufes.model.tipoprato;

import java.util.List;
import java.util.Optional;

public interface ITipoPratoService {
    List<TipoPratoDTO> listarTodos();
    Optional<TipoPratoDTO> buscarPorId(Long idTipoPrato);
    TipoPratoDTO salvar(TipoPratoDTO dto);
    TipoPratoDTO atualizar(TipoPratoDTO dto);
    void excluir(Long idTipoPrato);
    long contarReceitas(Long idTipoPrato);
}
