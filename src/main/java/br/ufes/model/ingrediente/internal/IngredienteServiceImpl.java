package br.ufes.model.ingrediente.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufes.model.categoriaingrediente.internal.CategoriaIngrediente;
import br.ufes.model.ingrediente.IIngredienteService;
import br.ufes.model.ingrediente.IngredienteDTO;
import br.ufes.model.usuario.internal.Usuario;
import br.ufes.repository.ICategoriaIngredienteRepository;
import br.ufes.repository.IIngredienteRepository;
import br.ufes.repository.IReceitaIngredienteRepository;
import br.ufes.repository.IUsuarioRepository;

@Service
public class IngredienteServiceImpl implements IIngredienteService {

    private final IIngredienteRepository ingredienteRepository;
    private final ICategoriaIngredienteRepository categoriaRepository;
    private final IUsuarioRepository usuarioRepository;
    private final IReceitaIngredienteRepository receitaIngredienteRepository;

    public IngredienteServiceImpl(
            IIngredienteRepository ingredienteRepository,
            ICategoriaIngredienteRepository categoriaRepository,
            IUsuarioRepository usuarioRepository,
            IReceitaIngredienteRepository receitaIngredienteRepository) {

        this.ingredienteRepository = ingredienteRepository;
        this.categoriaRepository = categoriaRepository;
        this.usuarioRepository = usuarioRepository;
        this.receitaIngredienteRepository = receitaIngredienteRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<IngredienteDTO> listarDoDono(Long idDono) {

        return toDTOs(ingredienteRepository.findByDonoIdUsuario(idDono));
    }

    @Override
    @Transactional(readOnly = true)
    public List<IngredienteDTO> listarVisiveisParaUsuario(Long idUsuario) {

        return toDTOs(ingredienteRepository.findVisiveisParaUsuario(idUsuario));
    }

    @Override
    @Transactional(readOnly = true)
    public List<IngredienteDTO> listarVisiveisPorCategoria(
            Long idCategoria,
            Long idUsuario) {

        return toDTOs(
                ingredienteRepository.findVisiveisPorCategoria(idCategoria, idUsuario));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<IngredienteDTO> buscarDoDono(Long idIngrediente, Long idDono) {

        Optional<Ingrediente> ingredienteOpt =
                ingredienteRepository.findById(idIngrediente);

        if (ingredienteOpt.isPresent()
                && ingredienteOpt.get().getDono() != null
                && idDono.equals(ingredienteOpt.get().getDono().getIdUsuario())) {
            return Optional.of(toDTO(ingredienteOpt.get()));
        }

        return Optional.empty();
    }

    @Override
    @Transactional
    public IngredienteDTO salvar(IngredienteDTO dto, Long idDono) {

        validar(dto, idDono);

        Optional<CategoriaIngrediente> categoriaOpt =
                categoriaRepository.findById(dto.getIdCategoria());

        if (categoriaOpt.isEmpty()) {
            throw new IllegalArgumentException("Categoria não encontrada.");
        }

        verificarCategoriaDisponivel(categoriaOpt.get(), idDono);

        Usuario dono = usuarioRepository.findById(idDono)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        Ingrediente ingrediente = new Ingrediente();
        ingrediente.setCategoria(categoriaOpt.get());
        ingrediente.setDono(dono);
        ingrediente.setNomeIngrediente(dto.getNomeIngrediente().trim());

        Ingrediente salvo = ingredienteRepository.save(ingrediente);

        return toDTO(salvo);
    }

    @Override
    @Transactional
    public IngredienteDTO atualizar(IngredienteDTO dto, Long idDono) {

        Ingrediente ingrediente = ingredienteDoDono(dto.getIdIngrediente(), idDono);

        validar(dto, idDono);

        Optional<CategoriaIngrediente> categoriaOpt =
                categoriaRepository.findById(dto.getIdCategoria());

        if (categoriaOpt.isEmpty()) {
            throw new IllegalArgumentException("Categoria não encontrada.");
        }

        verificarCategoriaDisponivel(categoriaOpt.get(), idDono);

        ingrediente.setCategoria(categoriaOpt.get());
        ingrediente.setNomeIngrediente(dto.getNomeIngrediente().trim());

        Ingrediente atualizado = ingredienteRepository.save(ingrediente);

        return toDTO(atualizado);
    }

    @Override
    @Transactional
    public void excluir(Long idIngrediente, Long idDono) {
        Ingrediente ingrediente = ingredienteDoDono(idIngrediente, idDono);

        long qtdReceitas =
                receitaIngredienteRepository.countByIngredienteIdIngrediente(idIngrediente);

        if (qtdReceitas > 0) {
            throw new IllegalArgumentException(
                    "Não é possível excluir este ingrediente: ele é usado em "
                    + qtdReceitas + " receita(s).");
        }

        ingredienteRepository.delete(ingrediente);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarUsoEmReceitas(Long idIngrediente, Long idUsuario) {

        return receitaIngredienteRepository
                .countByIngredienteIdIngredienteAndReceitaAutorIdUsuario(
                        idIngrediente, idUsuario);
    }

    private void validar(IngredienteDTO dto, Long idDono) {

        if (dto.getNomeIngrediente() == null || dto.getNomeIngrediente().isBlank()) {
            throw new IllegalArgumentException("O nome do ingrediente é obrigatório.");
        }

        if (dto.getNomeIngrediente().trim().length() > 100) {
            throw new IllegalArgumentException(
                    "O nome do ingrediente deve ter no máximo 100 caracteres.");
        }

        if (dto.getIdCategoria() == null) {
            throw new IllegalArgumentException("Selecione a categoria do ingrediente.");
        }

        for (Ingrediente existente : ingredienteRepository.findVisiveisPorNome(
                dto.getNomeIngrediente().trim(), idDono)) {

            if (!existente.getIdIngrediente().equals(dto.getIdIngrediente())) {
                throw new IllegalArgumentException(
                        existente.getDono() == null
                                ? "Já existe um ingrediente padrão do sistema com este nome."
                                : "Você já possui um ingrediente com este nome.");
            }
        }
    }

    // Categoria precisa ser padrão do sistema ou do próprio dono do ingrediente
    private void verificarCategoriaDisponivel(CategoriaIngrediente categoria, Long idDono) {

        if (categoria.getDono() != null && !categoria.getDono().getIdUsuario().equals(idDono)) {
            throw new IllegalArgumentException(
                    "Esta categoria não está disponível para você.");
        }
    }

    private Ingrediente ingredienteDoDono(Long idIngrediente, Long idDono) {
        return ingredienteRepository.findById(idIngrediente)
                .filter(ingrediente -> ingrediente.getDono() != null
                        && idDono.equals(ingrediente.getDono().getIdUsuario()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Ingrediente não encontrado ou não pertence ao usuário."));
    }

    private List<IngredienteDTO> toDTOs(List<Ingrediente> ingredientes) {
        List<IngredienteDTO> dtos = new ArrayList<>();
        for (Ingrediente ingrediente : ingredientes) {
            dtos.add(toDTO(ingrediente));
        }
        return dtos;
    }

    private IngredienteDTO toDTO(Ingrediente ingrediente) {

        IngredienteDTO dto = new IngredienteDTO();

        dto.setIdIngrediente(ingrediente.getIdIngrediente());
        dto.setIdCategoria(ingrediente.getCategoria().getIdCategoria());
        dto.setIdDono(ingrediente.getDono() == null
                ? null
                : ingrediente.getDono().getIdUsuario());
        dto.setNomeIngrediente(ingrediente.getNomeIngrediente());

        return dto;
    }
}
