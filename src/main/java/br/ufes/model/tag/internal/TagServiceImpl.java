package br.ufes.model.tag.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufes.model.tag.ITagService;
import br.ufes.model.tag.TagDTO;
import br.ufes.repository.IReceitaRepository;
import br.ufes.repository.ITagRepository;

@Service
public class TagServiceImpl implements ITagService {

    private final ITagRepository tagRepository;
    private final IReceitaRepository receitaRepository;

    public TagServiceImpl(
            ITagRepository tagRepository,
            IReceitaRepository receitaRepository) {

        this.tagRepository = tagRepository;
        this.receitaRepository = receitaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TagDTO> listarTodos() {

        List<Tag> tags = tagRepository.findAllByOrderByNomeTagAsc();
        List<TagDTO> dtos = new ArrayList<>();

        for (Tag tag : tags) {
            dtos.add(toDTO(tag));
        }

        return dtos;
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
    public TagDTO salvar(TagDTO dto) {

        validar(dto);

        Optional<Tag> existente =
                tagRepository.findByNomeTagIgnoreCase(dto.getNomeTag().trim());

        if (existente.isPresent()) {
            throw new IllegalArgumentException("Já existe uma tag com este nome.");
        }

        Tag tag = new Tag();

        tag.setNomeTag(dto.getNomeTag().trim());

        Tag salva = tagRepository.save(tag);

        return toDTO(salva);
    }

    @Override
    @Transactional
    public TagDTO atualizar(TagDTO dto) {

        validar(dto);

        Optional<Tag> tagOpt = tagRepository.findById(dto.getIdTag());

        if (tagOpt.isEmpty()) {
            throw new IllegalArgumentException("Tag não encontrada.");
        }

        Optional<Tag> existente =
                tagRepository.findByNomeTagIgnoreCase(dto.getNomeTag().trim());

        if (existente.isPresent()
                && !existente.get().getIdTag().equals(dto.getIdTag())) {
            throw new IllegalArgumentException("Já existe uma tag com este nome.");
        }

        Tag tag = tagOpt.get();

        tag.setNomeTag(dto.getNomeTag().trim());

        Tag atualizada = tagRepository.save(tag);

        return toDTO(atualizada);
    }

    @Override
    @Transactional
    public void excluir(Long idTag) {

        Optional<Tag> tagOpt = tagRepository.findById(idTag);

        if (tagOpt.isEmpty()) {
            throw new IllegalArgumentException("Tag não encontrada.");
        }

        // As ligações em receita_tag são removidas pelo ON DELETE CASCADE do banco
        tagRepository.delete(tagOpt.get());
    }

    @Override
    @Transactional(readOnly = true)
    public long contarReceitas(Long idTag) {

        return receitaRepository.countByTagsIdTag(idTag);
    }

    private void validar(TagDTO dto) {

        if (dto.getNomeTag() == null || dto.getNomeTag().isBlank()) {
            throw new IllegalArgumentException("O nome da tag é obrigatório.");
        }

        if (dto.getNomeTag().trim().length() > 50) {
            throw new IllegalArgumentException(
                    "O nome da tag deve ter no máximo 50 caracteres.");
        }
    }

    private TagDTO toDTO(Tag tag) {

        TagDTO dto = new TagDTO();

        dto.setIdTag(tag.getIdTag());
        dto.setNomeTag(tag.getNomeTag());

        return dto;
    }
}
