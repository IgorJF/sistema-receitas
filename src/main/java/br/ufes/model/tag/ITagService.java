package br.ufes.model.tag;

import java.util.List;
import java.util.Optional;

public interface ITagService {
    List<TagDTO> listarTodos();
    Optional<TagDTO> buscarPorId(Long idTag);
    TagDTO salvar(TagDTO dto);
    TagDTO atualizar(TagDTO dto);
    void excluir(Long idTag);
    long contarReceitas(Long idTag);
}
