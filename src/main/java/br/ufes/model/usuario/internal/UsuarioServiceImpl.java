package br.ufes.model.usuario.internal;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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

    @Override
    @Transactional
    public UsuarioDTO atualizarFotoPorUrl(Long idUsuario, String urlAvatar) {
        Usuario usuario = buscarUsuario(idUsuario);

        String url = urlAvatar == null ? "" : urlAvatar.trim();

        if (url.isEmpty()) {
            throw new IllegalArgumentException("Informe a URL da foto.");
        }

        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            throw new IllegalArgumentException("A URL da foto deve começar com http:// ou https://.");
        }

        if (url.length() > 255) {
            throw new IllegalArgumentException("A URL da foto deve ter no máximo 255 caracteres.");
        }

        apagarArquivoAnterior(usuario.getUrlAvatar());
        usuario.setUrlAvatar(url);

        return toDTO(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public UsuarioDTO atualizarFotoPorArquivo(Long idUsuario, String nomeArquivo, byte[] conteudo) {
        Usuario usuario = buscarUsuario(idUsuario);

        if (conteudo == null || conteudo.length == 0) {
            throw new IllegalArgumentException("Selecione uma imagem do computador.");
        }

        if (conteudo.length > ArquivosConfig.TAMANHO_MAXIMO_FOTO) {
            throw new IllegalArgumentException("A imagem deve ter no máximo 2 MB.");
        }

        // Confere o tipo real pelo conteúdo do arquivo, e não só pela extensão
        String extensao = identificarExtensao(conteudo);

        if (extensao == null) {
            throw new IllegalArgumentException("Formato não suportado. Envie uma imagem JPG, PNG ou WEBP.");
        }

        String nome = "avatar-" + idUsuario + "-" + System.currentTimeMillis() + "." + extensao;

        try {
            Files.createDirectories(pastaAvatares());
            Files.write(pastaAvatares().resolve(nome), conteudo);
        } catch (IOException e) {
            throw new IllegalArgumentException("Não foi possível salvar a imagem. Tente novamente.");
        }

        apagarArquivoAnterior(usuario.getUrlAvatar());
        usuario.setUrlAvatar(ArquivosConfig.URL_AVATARES + nome);

        return toDTO(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public UsuarioDTO removerFoto(Long idUsuario) {
        Usuario usuario = buscarUsuario(idUsuario);

        apagarArquivoAnterior(usuario.getUrlAvatar());
        usuario.setUrlAvatar(null);

        return toDTO(usuarioRepository.save(usuario));
    }

    private Usuario buscarUsuario(Long idUsuario) {
        return usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
    }

    private Path pastaAvatares() {
        return Paths.get(ArquivosConfig.PASTA_AVATARES).toAbsolutePath().normalize();
    }

    // Apaga a foto enviada anteriormente (fotos por URL externa não ficam no servidor)
    private void apagarArquivoAnterior(String urlAnterior) {
        if (urlAnterior == null || !urlAnterior.startsWith(ArquivosConfig.URL_AVATARES)) {
            return;
        }

        Path arquivo = pastaAvatares()
                .resolve(urlAnterior.substring(ArquivosConfig.URL_AVATARES.length()))
                .normalize();

        if (!arquivo.startsWith(pastaAvatares())) {
            return;
        }

        try {
            Files.deleteIfExists(arquivo);
        } catch (IOException e) {
            // Se não conseguir apagar, a foto antiga só fica sobrando na pasta
        }
    }

    private String identificarExtensao(byte[] c) {
        if (c.length >= 3 && (c[0] & 0xFF) == 0xFF && (c[1] & 0xFF) == 0xD8 && (c[2] & 0xFF) == 0xFF) {
            return "jpg";
        }

        if (c.length >= 8 && (c[0] & 0xFF) == 0x89 && c[1] == 'P' && c[2] == 'N' && c[3] == 'G') {
            return "png";
        }

        if (c.length >= 12 && c[0] == 'R' && c[1] == 'I' && c[2] == 'F' && c[3] == 'F'
                && c[8] == 'W' && c[9] == 'E' && c[10] == 'B' && c[11] == 'P') {
            return "webp";
        }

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