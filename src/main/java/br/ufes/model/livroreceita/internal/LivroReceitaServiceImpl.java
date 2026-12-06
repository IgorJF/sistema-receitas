
package br.ufes.model.livroreceita.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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

        List<LivroReceita> livros = livroRepository.findAll();
        List<LivroReceitaDTO> dtos = new ArrayList<>();

        for (LivroReceita livro : livros) {
            dtos.add(toDTO(livro));
        }

        return dtos;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LivroReceitaDTO> listarPorDono(Long idDono) {

        List<LivroReceita> livros = livroRepository.findByDonoIdUsuario(idDono);
        List<LivroReceitaDTO> dtos = new ArrayList<>();

        for (LivroReceita livro : livros) {
            dtos.add(toDTO(livro));
        }

        return dtos;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LivroReceitaDTO> buscarPorId(Long idLivro) {

        Optional<LivroReceita> livroOpt = livroRepository.findById(idLivro);

        if (livroOpt.isPresent()) {
            return Optional.of(toDTO(livroOpt.get()));
        }

        return Optional.empty();
    }

    @Override
    @Transactional
    public LivroReceitaDTO salvar(LivroReceitaDTO dto) {

        validar(dto);

        Optional<Usuario> donoOpt = usuarioRepository.findById(dto.getIdDono());

        if (donoOpt.isEmpty()) {
            throw new IllegalArgumentException("Usuário não encontrado.");
        }

        LivroReceita livro = new LivroReceita();

        livro.setDono(donoOpt.get());
        livro.setNomeLivro(dto.getNomeLivro());
        livro.setDescricaoLivro(dto.getDescricaoLivro());
        livro.setUrlCapa(dto.getUrlCapa());

        if (dto.getReceitaIds() != null) {
            livro.setReceitas(carregarReceitasDoDono(dto.getReceitaIds(), livro.getDono()));
        }

        LivroReceita salvo = livroRepository.save(livro);

        return toDTO(salvo);
    }

    @Override
    @Transactional
    public LivroReceitaDTO atualizar(LivroReceitaDTO dto) {

        validar(dto);

        Optional<LivroReceita> livroOpt = livroRepository.findById(dto.getIdLivro());

        if (livroOpt.isEmpty()) {
            throw new IllegalArgumentException("Livro não encontrado.");
        }

        LivroReceita livro = livroOpt.get();

        livro.setNomeLivro(dto.getNomeLivro());
        livro.setDescricaoLivro(dto.getDescricaoLivro());
        livro.setUrlCapa(dto.getUrlCapa());

        if (dto.getReceitaIds() != null) {
            livro.setReceitas(carregarReceitasDoDono(dto.getReceitaIds(), livro.getDono()));
        }

        LivroReceita atualizado = livroRepository.save(livro);

        return toDTO(atualizado);
    }

    @Override
    @Transactional
    public void excluir(Long idLivro) {

        Optional<LivroReceita> livroOpt = livroRepository.findById(idLivro);

        if (livroOpt.isEmpty()) {
            throw new IllegalArgumentException("Livro não encontrado.");
        }

        livroRepository.delete(livroOpt.get());
    }

    @Override
    @Transactional
    public void adicionarReceita(Long idLivro, Long idReceita) {

        Optional<LivroReceita> livroOpt = livroRepository.findById(idLivro);

        if (livroOpt.isEmpty()) {
            throw new IllegalArgumentException("Livro não encontrado.");
        }

        Optional<Receita> receitaOpt = receitaRepository.findById(idReceita);

        if (receitaOpt.isEmpty()) {
            throw new IllegalArgumentException("Receita não encontrada.");
        }

        LivroReceita livro = livroOpt.get();

        verificarDono(receitaOpt.get(), livro.getDono());

        boolean jaAdicionada = false;

        for (Receita receita : livro.getReceitas()) {
            if (receita.getIdReceita().equals(idReceita)) {
                jaAdicionada = true;
                break;
            }
        }

        if (jaAdicionada) {
            throw new IllegalArgumentException("Esta receita já está neste livro.");
        }

        livro.getReceitas().add(receitaOpt.get());
        livroRepository.save(livro);
    }

    @Override
    @Transactional
    public void removerReceita(Long idLivro, Long idReceita) {

        Optional<LivroReceita> livroOpt = livroRepository.findById(idLivro);

        if (livroOpt.isEmpty()) {
            throw new IllegalArgumentException("Livro não encontrado.");
        }

        LivroReceita livro = livroOpt.get();

        Receita receitaRemover = null;

        for (Receita receita : livro.getReceitas()) {
            if (receita.getIdReceita().equals(idReceita)) {
                receitaRemover = receita;
                break;
            }
        }

        if (receitaRemover == null) {
            throw new IllegalArgumentException("Esta receita não pertence a este livro.");
        }

        livro.getReceitas().remove(receitaRemover);
        livroRepository.save(livro);
    }

    // Carrega as receitas informadas garantindo que todas existem e pertencem ao dono do livro
    private List<Receita> carregarReceitasDoDono(List<Long> receitaIds, Usuario dono) {

        List<Long> idsUnicos = receitaIds.stream()
                .filter(id -> id != null)
                .distinct()
                .toList();

        List<Receita> receitas = receitaRepository.findAllById(idsUnicos);

        if (receitas.size() != idsUnicos.size()) {
            throw new IllegalArgumentException("Receita não encontrada.");
        }

        for (Receita receita : receitas) {
            verificarDono(receita, dono);
        }

        return new ArrayList<>(receitas);
    }

    private void verificarDono(Receita receita, Usuario dono) {

        if (!receita.getAutor().getIdUsuario().equals(dono.getIdUsuario())) {
            throw new IllegalArgumentException(
                    "Você não pode adicionar esta receita ao livro.");
        }
    }

    private void validar(LivroReceitaDTO dto) {

        if (dto.getNomeLivro() == null || dto.getNomeLivro().isBlank()) {
            throw new IllegalArgumentException("O nome do livro é obrigatório.");
        }

        if (dto.getNomeLivro().length() > 120) {
            throw new IllegalArgumentException(
                    "O nome do livro deve ter no máximo 120 caracteres.");
        }

        if (dto.getUrlCapa() != null && dto.getUrlCapa().length() > 255) {
            throw new IllegalArgumentException(
                    "A URL da capa deve ter no máximo 255 caracteres.");
        }
    }

    private LivroReceitaDTO toDTO(LivroReceita livro) {

        LivroReceitaDTO dto = new LivroReceitaDTO();

        dto.setIdLivro(livro.getIdLivro());
        dto.setIdDono(livro.getDono().getIdUsuario());
        dto.setNomeLivro(livro.getNomeLivro());
        dto.setDescricaoLivro(livro.getDescricaoLivro());
        dto.setUrlCapa(livro.getUrlCapa());
        dto.setDtCriacao(livro.getDtCriacao());

        List<Long> receitaIds = new ArrayList<>();

        for (Receita receita : livro.getReceitas()) {
            receitaIds.add(receita.getIdReceita());
        }

        dto.setReceitaIds(receitaIds);

        return dto;
    }
}
