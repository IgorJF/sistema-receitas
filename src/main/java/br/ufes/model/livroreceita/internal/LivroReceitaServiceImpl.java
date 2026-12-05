package br.ufes.model.livroreceita.internal;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufes.model.livroreceita.ILivroReceitaService;
import br.ufes.model.livroreceita.LivroReceitaDTO;
import br.ufes.model.receita.internal.Receita;
import br.ufes.model.usuario.internal.Usuario;
import br.ufes.repository.ILivroReceitaRepository;
import br.ufes.repository.IReceitaRepository;
import br.ufes.repository.IUsuarioRepository;

@Service
public class LivroReceitaServiceImpl implements ILivroReceitaService {

    private final ILivroReceitaRepository livroRepository;
    private final IUsuarioRepository usuarioRepository;
    private final IReceitaRepository receitaRepository;

    public LivroReceitaServiceImpl(
            ILivroReceitaRepository livroRepository,
            IUsuarioRepository usuarioRepository,
            IReceitaRepository receitaRepository) {

        this.livroRepository = livroRepository;
        this.usuarioRepository = usuarioRepository;
        this.receitaRepository = receitaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LivroReceitaDTO> listarTodos() {
        return livroRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LivroReceitaDTO> listarPorDono(Long idDono) {
        return livroRepository.findByDonoIdUsuario(idDono)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LivroReceitaDTO> listarPublicos() {
        return livroRepository.findByVisibilidadeLivro("PUBLICO")
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LivroReceitaDTO> buscarPorId(Long idLivro) {
        return livroRepository.findById(idLivro)
                .map(this::toDTO);
    }

    @Override
    @Transactional
    public LivroReceitaDTO salvar(LivroReceitaDTO dto) {

        Usuario dono = usuarioRepository.findById(dto.getIdDono())
                .orElseThrow(() ->
                    new IllegalArgumentException("Usuário não encontrado."));

        LivroReceita livro = new LivroReceita();

        livro.setDono(dono);
        livro.setNomeLivro(dto.getNomeLivro());
        livro.setDescricaoLivro(dto.getDescricaoLivro());
        livro.setUrlCapa(dto.getUrlCapa());
        livro.setVisibilidadeLivro(dto.getVisibilidadeLivro());

        if (dto.getReceitaIds() != null) {
            List<Receita> receitas = receitaRepository.findAllById(dto.getReceitaIds());
            livro.setReceitas(receitas);
        }

        LivroReceita salvo = livroRepository.save(livro);

        return toDTO(salvo);
    }

    @Override
    @Transactional
    public LivroReceitaDTO atualizar(LivroReceitaDTO dto) {

        LivroReceita livro = livroRepository.findById(dto.getIdLivro())
                .orElseThrow(() ->
                    new IllegalArgumentException("Livro não encontrado."));

        livro.setNomeLivro(dto.getNomeLivro());
        livro.setDescricaoLivro(dto.getDescricaoLivro());
        livro.setUrlCapa(dto.getUrlCapa());
        livro.setVisibilidadeLivro(dto.getVisibilidadeLivro());

        if (dto.getReceitaIds() != null) {
            List<Receita> receitas = receitaRepository.findAllById(dto.getReceitaIds());
            livro.setReceitas(receitas);
        }

        LivroReceita atualizado = livroRepository.save(livro);

        return toDTO(atualizado);
    }

    @Override
    @Transactional
    public void excluir(Long idLivro) {

        LivroReceita livro = livroRepository.findById(idLivro)
                .orElseThrow(() ->
                    new IllegalArgumentException("Livro não encontrado."));

        livroRepository.delete(livro);
    }

    @Override
    @Transactional
    public void adicionarReceita(Long idLivro, Long idReceita) {

        LivroReceita livro = livroRepository.findById(idLivro)
                .orElseThrow(() ->
                    new IllegalArgumentException("Livro não encontrado."));

        Receita receita = receitaRepository.findById(idReceita)
                .orElseThrow(() ->
                    new IllegalArgumentException("Receita não encontrada."));

        boolean jaAdicionada = livro.getReceitas().stream()
                .anyMatch(r -> r.getIdReceita().equals(idReceita));

        if (!jaAdicionada) {
            livro.getReceitas().add(receita);
            livroRepository.save(livro);
        }
    }

    @Override
    @Transactional
    public void removerReceita(Long idLivro, Long idReceita) {

        LivroReceita livro = livroRepository.findById(idLivro)
                .orElseThrow(() ->
                    new IllegalArgumentException("Livro não encontrado."));

        livro.getReceitas().removeIf(
                receita -> receita.getIdReceita().equals(idReceita));

        livroRepository.save(livro);
    }

    private LivroReceitaDTO toDTO(LivroReceita livro) {

        LivroReceitaDTO dto = new LivroReceitaDTO();

        dto.setIdLivro(livro.getIdLivro());
        dto.setIdDono(livro.getDono().getIdUsuario());
        dto.setNomeLivro(livro.getNomeLivro());
        dto.setDescricaoLivro(livro.getDescricaoLivro());
        dto.setUrlCapa(livro.getUrlCapa());
        dto.setVisibilidadeLivro(livro.getVisibilidadeLivro());
        dto.setDtCriacao(livro.getDtCriacao());

        dto.setReceitaIds(
                livro.getReceitas().stream()
                        .map(Receita::getIdReceita)
                        .collect(Collectors.toList())
        );

        return dto;
    }
}
