package br.ufes.model.tag.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufes.model.tag.ITagService;
import br.ufes.model.tag.TagDTO;
import br.ufes.model.usuario.internal.Usuario;
import br.ufes.repository.IReceitaRepository;
import br.ufes.repository.ITagRepository;
import br.ufes.repository.IUsuarioRepository;

@Service
public class TagServiceImpl implements ITagService {

    private final ITagRepository tagRepository;
    private final IReceitaRepository receitaRepository;
    private final IUsuarioRepository usuarioRepository;

    public TagServiceImpl(
            ITagRepository tagRepository,
            IReceitaRepository receitaRepository,
            IUsuarioRepository usuarioRepository) {

        this.tagRepository = tagRepository;
        this.receitaRepository = receitaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TagDTO> listarTodos() {

        return toDTOs(tagRepository.findAllByOrderByNomeTagAsc());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TagDTO> listarVisiveisParaUsuario(Long idUsuario) {

        return toDTOs(tagRepository.findVisiveisParaUsuario(idUsuario));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TagDTO> buscarPorId(Long idTag) {

        Optional<Tag> tagOpt = tagRepository.findById(idTag);

        if (tagOpt.isPresent()) {
            return Optional.of(toDTO(tagOpt.get()));
        }

        return Optional.empty();
    }

    @Override
    @Transactional
    public TagDTO salvar(TagDTO dto, Long idDono) {

        validar(dto, idDono);

        Usuario dono = usuarioRepository.findById(idDono)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        Tag tag = new Tag();

        tag.setNomeTag(dto.getNomeTag().trim());
        tag.setDono(dono);

        Tag salva = tagRepository.save(tag);

        return toDTO(salva);
    }

    @Override
    @Transactional
    public TagDTO atualizar(TagDTO dto, Long idDono) {

        Tag tag = tagDoDono(dto.getIdTag(), idDono);

        validar(dto, idDono);

        tag.setNomeTag(dto.getNomeTag().trim());

        Tag atualizada = tagRepository.save(tag);

        return toDTO(atualizada);
    }

    @Override
    @Transactional
    public void excluir(Long idTag, Long idDono) {

        Tag tag = tagDoDono(idTag, idDono);

        // As ligações em receita_tag são removidas pelo ON DELETE CASCADE do banco
        tagRepository.delete(tag);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarReceitas(Long idTag, Long idUsuario) {

        return receitaRepository.countByTagsIdTagAndAutorIdUsuario(idTag, idUsuario);
    }

    private void validar(TagDTO dto, Long idDono) {

        if (dto.getNomeTag() == null || dto.getNomeTag().isBlank()) {
            throw new IllegalArgumentException("O nome da tag é obrigatório.");
        }

        if (dto.getNomeTag().trim().length() > 50) {
            throw new IllegalArgumentException(
                    "O nome da tag deve ter no máximo 50 caracteres.");
        }

        for (Tag existente : tagRepository.findVisiveisPorNome(dto.getNomeTag().trim(), idDono)) {

            if (!existente.getIdTag().equals(dto.getIdTag())) {
                throw new IllegalArgumentException(
                        existente.getDono() == null
                                ? "Já existe uma tag padrão do sistema com este nome."
                                : "Você já possui uma tag com este nome.");
            }
        }
    }

    private Tag tagDoDono(Long idTag, Long idDono) {

        if (idTag == null) {
            throw new IllegalArgumentException("Tag não encontrada.");
        }

        Tag tag = tagRepository.findById(idTag)
                .orElseThrow(() -> new IllegalArgumentException("Tag não encontrada."));

        if (tag.getDono() == null) {
            throw new IllegalArgumentException(
                    "Tags padrão do sistema não podem ser alteradas ou excluídas.");
        }

        if (!idDono.equals(tag.getDono().getIdUsuario())) {
            throw new IllegalArgumentException(
                    "Tag não encontrada ou não pertence ao usuário.");
        }

        return tag;
    }

    private List<TagDTO> toDTOs(List<Tag> tags) {

        List<TagDTO> dtos = new ArrayList<>();

        for (Tag tag : tags) {
            dtos.add(toDTO(tag));
        }

        return dtos;
    }

    private TagDTO toDTO(Tag tag) {

        TagDTO dto = new TagDTO();

        dto.setIdTag(tag.getIdTag());
        dto.setIdDono(tag.getDono() == null ? null : tag.getDono().getIdUsuario());
        dto.setNomeTag(tag.getNomeTag());

        return dto;
    }
}
