package br.ufes.model.usuario;

import java.util.Optional;

public interface IUsuarioService {
    UsuarioDTO cadastrar(UsuarioDTO dto);
    UsuarioDTO atualizar(UsuarioDTO dto);
    Optional<UsuarioDTO> autenticar(String emailUsuario, String senhaUsuario);
    Optional<UsuarioDTO> buscarPorId(Long idUsuario);
    UsuarioDTO atualizarFotoPorUrl(Long idUsuario, String urlAvatar);
    UsuarioDTO atualizarFotoPorArquivo(Long idUsuario, String nomeArquivo, byte[] conteudo);
    UsuarioDTO removerFoto(Long idUsuario);
}
