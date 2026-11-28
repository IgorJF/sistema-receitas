package br.ufes.model.usuario;

import java.util.Optional;

public interface IUsuarioService {
    UsuarioDTO cadastrar(UsuarioDTO dto);
    UsuarioDTO atualizar(UsuarioDTO dto);
    Optional<UsuarioDTO> autenticar(String emailUsuario, String senhaUsuario);
    Optional<UsuarioDTO> buscarPorId(Long idUsuario);
}
