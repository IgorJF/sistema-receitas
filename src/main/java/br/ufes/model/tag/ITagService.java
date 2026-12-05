package br.ufes.model.tag;

import java.util.List;
import java.util.Optional;

public interface ITagService {
    List<TagDTO> listarTodos();
    List<TagDTO> listarVisiveisParaUsuario(Long idUsuario);
    Optional<TagDTO> buscarPorId(Long idTag);
    TagDTO salvar(TagDTO dto, Long idDono);
    TagDTO atualizar(TagDTO dto, Long idDono);
    void excluir(Long idTag, Long idDono);
    long contarReceitas(Long idTag, Long idUsuario);
}
