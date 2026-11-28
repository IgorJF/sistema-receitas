package br.ufes.model.livroreceita;

import java.util.List;
import java.util.Optional;

public interface ILivroReceitaService {
    List<LivroReceitaDTO> listarTodos();
    List<LivroReceitaDTO> listarPorDono(Long idDono);
    List<LivroReceitaDTO> listarPublicos();
    Optional<LivroReceitaDTO> buscarPorId(Long idLivro);
    LivroReceitaDTO salvar(LivroReceitaDTO dto);
    LivroReceitaDTO atualizar(LivroReceitaDTO dto);
    void excluir(Long idLivro);
    void adicionarReceita(Long idLivro, Long idReceita);
    void removerReceita(Long idLivro, Long idReceita);
}
