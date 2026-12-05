package br.ufes.model.usuario.internal;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufes.model.usuario.IUsuarioService;
import br.ufes.model.usuario.UsuarioDTO;
import br.ufes.repository.IUsuarioRepository;

@Service
public class UsuarioServiceImpl implements IUsuarioService {
    private final IUsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(IUsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UsuarioDTO cadastrar(UsuarioDTO dto) {
        if (usuarioRepository.existsByEmailUsuario(dto.getEmailUsuario())) {
            throw new IllegalArgumentException("Já existe uma conta cadastrada com este e-mail.");
        }

        Usuario usuario = new Usuario();
        usuario.setNomeUsuario(dto.getNomeUsuario());
        usuario.setEmailUsuario(dto.getEmailUsuario());
        usuario.setSenhaUsuario(passwordEncoder.encode(dto.getSenhaUsuario()));
        usuario.setUrlAvatar(dto.getUrlAvatar());

        Usuario salvo = usuarioRepository.save(usuario);
        return toDTO(salvo);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UsuarioDTO> autenticar(String emailUsuario, String senhaUsuario) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmailUsuario(emailUsuario);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            if (passwordEncoder.matches(senhaUsuario, usuario.getSenhaUsuario())) {
                return Optional.of(toDTO(usuario));
            }
        }
        return Optional.empty();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UsuarioDTO> buscarPorId(Long idUsuario) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(idUsuario);
        if (usuarioOpt.isPresent()) {
            return Optional.of(toDTO(usuarioOpt.get()));
        }
        return Optional.empty();
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioDTO atualizar(UsuarioDTO dto) {
        return null;
    }

    private UsuarioDTO toDTO(Usuario usuario) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setIdUsuario(usuario.getIdUsuario());
        dto.setNomeUsuario(usuario.getNomeUsuario());
        dto.setEmailUsuario(usuario.getEmailUsuario());
        dto.setDtCadastro(usuario.getDtCadastro());
        dto.setUrlAvatar(usuario.getUrlAvatar());
        return dto;
    }
}