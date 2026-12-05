package br.ufes.model.receita.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufes.model.livroreceita.internal.LivroReceita;
import br.ufes.model.receita.IReceitaService;
import br.ufes.model.receita.ReceitaDTO;
import br.ufes.model.tag.internal.Tag;
import br.ufes.model.tipoprato.internal.TipoPrato;
import br.ufes.model.usuario.internal.Usuario;
import br.ufes.repository.ILivroReceitaRepository;
import br.ufes.repository.IReceitaRepository;
import br.ufes.repository.ITagRepository;
import br.ufes.repository.ITipoPratoRepository;
import br.ufes.repository.IUsuarioRepository;

@Service
public class ReceitaServiceImpl implements IReceitaService {
    private final IReceitaRepository receitaRepository;
    private final IUsuarioRepository usuarioRepository;
    private final ITipoPratoRepository tipoPratoRepository;
    private final ITagRepository tagRepository;
    private final ILivroReceitaRepository livroRepository;

    public ReceitaServiceImpl(
            IReceitaRepository receitaRepository,
            IUsuarioRepository usuarioRepository,
            ITipoPratoRepository tipoPratoRepository,
            ITagRepository tagRepository,
            ILivroReceitaRepository livroRepository) {

        this.receitaRepository = receitaRepository;
        this.usuarioRepository = usuarioRepository;
        this.tipoPratoRepository = tipoPratoRepository;
        this.tagRepository = tagRepository;
        this.livroRepository = livroRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReceitaDTO> listarTodos() {

        List<Receita> receitas = receitaRepository.findAll();
        List<ReceitaDTO> listaDTO = new ArrayList<>();

        for (Receita receita : receitas) {
            listaDTO.add(toDTO(receita));
        }

        return listaDTO;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReceitaDTO> listarPorAutor(Long idAutor) {

        List<Receita> receitas = receitaRepository.findByAutorIdUsuario(idAutor);
        List<ReceitaDTO> listaDTO = new ArrayList<>();

        for (Receita receita : receitas) {
            listaDTO.add(toDTO(receita));
        }

        return listaDTO;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ReceitaDTO> buscarPorId(Long idReceita) {

        Optional<Receita> receitaOpt = receitaRepository.findById(idReceita);

        if (receitaOpt.isPresent()) {
            return Optional.of(toDTO(receitaOpt.get()));
        }

        return Optional.empty();
    }

    @Override
    @Transactional
    public ReceitaDTO salvar(ReceitaDTO dto) {

        validar(dto);

        Receita receita = new Receita();

        Optional<Usuario> autorOpt =
                usuarioRepository.findById(dto.getIdAutor());

        if (autorOpt.isEmpty()) {
            throw new IllegalArgumentException("Autor não encontrado.");
        }

        Optional<TipoPrato> tipoOpt =
                tipoPratoRepository.findById(dto.getIdTipoPrato());

        if (tipoOpt.isEmpty()) {
            throw new IllegalArgumentException("Tipo de prato não encontrado.");
        }

        verificarTipoDisponivel(tipoOpt.get(), dto.getIdAutor());

        receita.setAutor(autorOpt.get());
        receita.setTipoPrato(tipoOpt.get());

        receita.setTituloReceita(dto.getTituloReceita().trim());
        receita.setDescricaoReceita(dto.getDescricaoReceita());
        receita.setTempoPreparoMin(dto.getTempoPreparoMin());
        receita.setRendimentoQtd(dto.getRendimentoQtd());
        receita.setRendimentoUnidade(dto.getRendimentoUnidade());
        receita.setUrlImagem(dto.getUrlImagem());

        if (dto.getTagIds() != null) {
            List<Tag> tags = buscarTagsDisponiveis(dto.getTagIds(), dto.getIdAutor());
            receita.setTags(tags);
        }

        Receita salva = receitaRepository.save(receita);

        return toDTO(salva);
    }

    @Override
    @Transactional
    public ReceitaDTO salvarEmLivro(ReceitaDTO dto, Long idLivro) {

        ReceitaDTO receitaSalva = salvar(dto);

        Optional<LivroReceita> livroOpt =
                livroRepository.findById(idLivro);

        if (livroOpt.isEmpty()) {
            throw new IllegalArgumentException("Livro não encontrado.");
        }

        LivroReceita livro = livroOpt.get();

        Optional<Receita> receitaOpt =
                receitaRepository.findById(receitaSalva.getIdReceita());

        if (receitaOpt.isEmpty()) {
            throw new IllegalArgumentException("Receita não encontrada.");
        }

        Receita receita = receitaOpt.get();

        livro.getReceitas().add(receita);

        livroRepository.save(livro);

        return receitaSalva;
    }

    @Override
    @Transactional
    public ReceitaDTO atualizar(ReceitaDTO dto) {

        validar(dto);

        Optional<Receita> receitaOpt =
                receitaRepository.findById(dto.getIdReceita());

        if (receitaOpt.isEmpty()) {
            throw new IllegalArgumentException("Receita não encontrada.");
        }

        Receita receita = receitaOpt.get();

        Long idAutor = receita.getAutor().getIdUsuario();

        Optional<TipoPrato> tipoOpt =
                tipoPratoRepository.findById(dto.getIdTipoPrato());

        if (tipoOpt.isEmpty()) {
            throw new IllegalArgumentException("Tipo de prato não encontrado.");
        }

        verificarTipoDisponivel(tipoOpt.get(), idAutor);

        receita.setTipoPrato(tipoOpt.get());

        receita.setTituloReceita(dto.getTituloReceita().trim());
        receita.setDescricaoReceita(dto.getDescricaoReceita());
        receita.setTempoPreparoMin(dto.getTempoPreparoMin());
        receita.setRendimentoQtd(dto.getRendimentoQtd());
        receita.setRendimentoUnidade(dto.getRendimentoUnidade());
        receita.setUrlImagem(dto.getUrlImagem());

        if (dto.getTagIds() != null) {
            List<Tag> tags = buscarTagsDisponiveis(dto.getTagIds(), idAutor);
            receita.setTags(new ArrayList<>(tags));
        }

        Receita atualizada = receitaRepository.save(receita);

        return toDTO(atualizada);
    }

    @Override
    @Transactional
    public void excluir(Long idReceita) {

        Optional<Receita> receitaOpt =
                receitaRepository.findById(idReceita);

        if (receitaOpt.isEmpty()) {
            throw new IllegalArgumentException("Receita não encontrada.");
        }

        Receita receita = receitaOpt.get();

        // Remove a receita dos livros antes de excluir, para manter os livros consistentes
        for (LivroReceita livro : livroRepository.findByReceitasIdReceita(idReceita)) {
            livro.getReceitas().remove(receita);
            livroRepository.save(livro);
        }

        receitaRepository.delete(receita);
    }

    private void validar(ReceitaDTO dto) {

        if (dto.getTituloReceita() == null || dto.getTituloReceita().isBlank()) {
            throw new IllegalArgumentException("O título da receita é obrigatório.");
        }

        if (dto.getTituloReceita().trim().length() > 150) {
            throw new IllegalArgumentException(
                    "O título da receita deve ter no máximo 150 caracteres.");
        }

        if (dto.getIdTipoPrato() == null) {
            throw new IllegalArgumentException("Selecione o tipo de prato.");
        }

        if (dto.getTempoPreparoMin() != null && dto.getTempoPreparoMin() <= 0) {
            throw new IllegalArgumentException(
                    "O tempo de preparo deve ser maior que zero.");
        }

        if (dto.getRendimentoQtd() != null && dto.getRendimentoQtd() <= 0) {
            throw new IllegalArgumentException(
                    "O rendimento deve ser maior que zero.");
        }

        if (dto.getRendimentoUnidade() != null && dto.getRendimentoUnidade().length() > 30) {
            throw new IllegalArgumentException(
                    "A unidade de rendimento deve ter no máximo 30 caracteres.");
        }

        if (dto.getUrlImagem() != null && dto.getUrlImagem().length() > 255) {
            throw new IllegalArgumentException(
                    "A URL da imagem deve ter no máximo 255 caracteres.");
        }
    }

    // Tipo de prato precisa ser padrão do sistema ou do próprio autor
    private void verificarTipoDisponivel(TipoPrato tipo, Long idAutor) {

        if (tipo.getDono() != null && !tipo.getDono().getIdUsuario().equals(idAutor)) {
            throw new IllegalArgumentException(
                    "Este tipo de prato não está disponível para você.");
        }
    }

    // Tags precisam ser padrão do sistema ou do próprio autor
    private List<Tag> buscarTagsDisponiveis(List<Long> tagIds, Long idAutor) {

        List<Tag> tags = tagRepository.findAllById(tagIds);

        for (Tag tag : tags) {
            if (tag.getDono() != null && !tag.getDono().getIdUsuario().equals(idAutor)) {
                throw new IllegalArgumentException(
                        "A tag \"" + tag.getNomeTag() + "\" não está disponível para você.");
            }
        }

        return tags;
    }

    private ReceitaDTO toDTO(Receita receita) {

        ReceitaDTO dto = new ReceitaDTO();

        dto.setIdReceita(receita.getIdReceita());
        dto.setIdAutor(receita.getAutor().getIdUsuario());
        dto.setIdTipoPrato(receita.getTipoPrato().getIdTipoPrato());

        dto.setTituloReceita(receita.getTituloReceita());
        dto.setDescricaoReceita(receita.getDescricaoReceita());
        dto.setTempoPreparoMin(receita.getTempoPreparoMin());
        dto.setRendimentoQtd(receita.getRendimentoQtd());
        dto.setRendimentoUnidade(receita.getRendimentoUnidade());
        dto.setUrlImagem(receita.getUrlImagem());
        dto.setDtCriacao(receita.getDtCriacao());

        List<Long> tagIds = new ArrayList<>();

        for (Tag tag : receita.getTags()) {
            tagIds.add(tag.getIdTag());
        }

        dto.setTagIds(tagIds);

        return dto;
    }
}
