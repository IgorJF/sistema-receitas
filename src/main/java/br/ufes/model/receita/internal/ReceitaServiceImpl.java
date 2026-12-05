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
    public List<ReceitaDTO> listarPublicas() {

        List<Receita> receitas =
                receitaRepository.findByVisibilidadeReceita("PUBLICO");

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

        receita.setAutor(autorOpt.get());
        receita.setTipoPrato(tipoOpt.get());

        receita.setTituloReceita(dto.getTituloReceita());
        receita.setDescricaoReceita(dto.getDescricaoReceita());
        receita.setTempoPreparoMin(dto.getTempoPreparoMin());
        receita.setRendimentoQtd(dto.getRendimentoQtd());
        receita.setRendimentoUnidade(dto.getRendimentoUnidade());
        receita.setUrlImagem(dto.getUrlImagem());
        receita.setVisibilidadeReceita(dto.getVisibilidadeReceita());

        if (dto.getTagIds() != null) {
            List<Tag> tags = tagRepository.findAllById(dto.getTagIds());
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

        Optional<Receita> receitaOpt =
                receitaRepository.findById(dto.getIdReceita());

        if (receitaOpt.isEmpty()) {
            throw new IllegalArgumentException("Receita não encontrada.");
        }

        Receita receita = receitaOpt.get();

        Optional<TipoPrato> tipoOpt =
                tipoPratoRepository.findById(dto.getIdTipoPrato());

        if (tipoOpt.isEmpty()) {
            throw new IllegalArgumentException("Tipo de prato não encontrado.");
        }

        receita.setTipoPrato(tipoOpt.get());

        receita.setTituloReceita(dto.getTituloReceita());
        receita.setDescricaoReceita(dto.getDescricaoReceita());
        receita.setTempoPreparoMin(dto.getTempoPreparoMin());
        receita.setRendimentoQtd(dto.getRendimentoQtd());
        receita.setRendimentoUnidade(dto.getRendimentoUnidade());
        receita.setUrlImagem(dto.getUrlImagem());
        receita.setVisibilidadeReceita(dto.getVisibilidadeReceita());

        if (dto.getTagIds() != null) {
            List<Tag> tags = tagRepository.findAllById(dto.getTagIds());
            receita.setTags(tags);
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

        receitaRepository.delete(receitaOpt.get());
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
        dto.setVisibilidadeReceita(receita.getVisibilidadeReceita());
        dto.setDtCriacao(receita.getDtCriacao());

        List<Long> tagIds = new ArrayList<>();

        for (Tag tag : receita.getTags()) {
            tagIds.add(tag.getIdTag());
        }

        dto.setTagIds(tagIds);

        return dto;
    }
}
