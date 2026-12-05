package br.ufes.model.ingrediente.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufes.model.ingrediente.IIngredienteService;
import br.ufes.model.ingrediente.IngredienteDTO;
import br.ufes.model.categoriaingrediente.internal.CategoriaIngrediente;
import br.ufes.model.usuario.internal.Usuario;
import br.ufes.repository.ICategoriaIngredienteRepository;
import br.ufes.repository.IIngredienteRepository;
import br.ufes.repository.IUsuarioRepository;

@Service
public class IngredienteServiceImpl implements IIngredienteService {

    private final IIngredienteRepository ingredienteRepository;
    private final ICategoriaIngredienteRepository categoriaRepository;
    private final IUsuarioRepository usuarioRepository;

    public IngredienteServiceImpl(
            IIngredienteRepository ingredienteRepository,
            ICategoriaIngredienteRepository categoriaRepository,
            IUsuarioRepository usuarioRepository) {

        this.ingredienteRepository = ingredienteRepository;
        this.categoriaRepository = categoriaRepository;
        this.usuarioRepository = usuarioRepository;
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

        Optional<CategoriaIngrediente> categoriaOpt =
                categoriaRepository.findById(dto.getIdCategoria());

        if (categoriaOpt.isEmpty()) {
            throw new IllegalArgumentException("Categoria não encontrada.");
        }

        Usuario dono = usuarioRepository.findById(idDono)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        Ingrediente ingrediente = new Ingrediente();
        ingrediente.setCategoria(categoriaOpt.get());
        ingrediente.setDono(dono);
        ingrediente.setNomeIngrediente(dto.getNomeIngrediente());

        Ingrediente salvo = ingredienteRepository.save(ingrediente);

        return toDTO(salvo);
    }

    @Override
    @Transactional
    public IngredienteDTO atualizar(IngredienteDTO dto, Long idDono) {

        Ingrediente ingrediente = ingredienteDoDono(dto.getIdIngrediente(), idDono);

        Optional<CategoriaIngrediente> categoriaOpt =
                categoriaRepository.findById(dto.getIdCategoria());

        if (categoriaOpt.isEmpty()) {
            throw new IllegalArgumentException("Categoria não encontrada.");
        }

        ingrediente.setCategoria(categoriaOpt.get());
        ingrediente.setNomeIngrediente(dto.getNomeIngrediente());

        Ingrediente atualizado = ingredienteRepository.save(ingrediente);

        return toDTO(atualizado);
    }

    @Override
    @Transactional
    public void excluir(Long idIngrediente, Long idDono) {
        Ingrediente ingrediente = ingredienteDoDono(idIngrediente, idDono);
        ingredienteRepository.delete(ingrediente);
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
