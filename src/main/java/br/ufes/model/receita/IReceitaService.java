package br.ufes.model.receita;

import java.util.List;
import java.util.Optional;

public interface IReceitaService {
    List<ReceitaDTO> listarTodos();
    List<ReceitaDTO> listarPorAutor(Long idAutor);
    List<ReceitaDTO> listarPublicas();
    Optional<ReceitaDTO> buscarPorId(Long idReceita);
    ReceitaDTO salvar(ReceitaDTO dto);
    ReceitaDTO salvarEmLivro(ReceitaDTO dto, Long idLivro);
    ReceitaDTO atualizar(ReceitaDTO dto);
    void excluir(Long idReceita);
}
