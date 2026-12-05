package br.ufes.model.ingrediente.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufes.model.ingrediente.IIngredienteService;
import br.ufes.model.ingrediente.IngredienteDTO;
import br.ufes.model.categoriaingrediente.internal.CategoriaIngrediente;
import br.ufes.repository.ICategoriaIngredienteRepository;
import br.ufes.repository.IIngredienteRepository;

@Service
public class IngredienteServiceImpl implements IIngredienteService {

    private final IIngredienteRepository ingredienteRepository;
    private final ICategoriaIngredienteRepository categoriaRepository;

    public IngredienteServiceImpl(
            IIngredienteRepository ingredienteRepository,
            ICategoriaIngredienteRepository categoriaRepository) {

        this.ingredienteRepository = ingredienteRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<IngredienteDTO> listarTodos() {

        List<Ingrediente> ingredientes = ingredienteRepository.findAll();
        List<IngredienteDTO> dtos = new ArrayList<>();

        for (Ingrediente ingrediente : ingredientes) {
            dtos.add(toDTO(ingrediente));
        }

        return dtos;
    }

    @Override
    @Transactional(readOnly = true)
    public List<IngredienteDTO> listarPorCategoria(Long idCategoria) {

        List<Ingrediente> ingredientes =
                ingredienteRepository.findByCategoriaIdCategoria(idCategoria);
        List<IngredienteDTO> dtos = new ArrayList<>();

        for (Ingrediente ingrediente : ingredientes) {
            dtos.add(toDTO(ingrediente));
        }

        return dtos;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<IngredienteDTO> buscarPorId(Long idIngrediente) {

        Optional<Ingrediente> ingredienteOpt =
                ingredienteRepository.findById(idIngrediente);

        if (ingredienteOpt.isPresent()) {
            return Optional.of(toDTO(ingredienteOpt.get()));
        }

        return Optional.empty();
    }

    @Override
    @Transactional
    public IngredienteDTO salvar(IngredienteDTO dto) {

        Optional<CategoriaIngrediente> categoriaOpt =
                categoriaRepository.findById(dto.getIdCategoria());

        if (categoriaOpt.isEmpty()) {
            throw new IllegalArgumentException("Categoria não encontrada.");
        }

        Ingrediente ingrediente = new Ingrediente();
        ingrediente.setCategoria(categoriaOpt.get());
        ingrediente.setNomeIngrediente(dto.getNomeIngrediente());

        Ingrediente salvo = ingredienteRepository.save(ingrediente);

        return toDTO(salvo);
    }

    @Override
    @Transactional
    public IngredienteDTO atualizar(IngredienteDTO dto) {

        Optional<Ingrediente> ingredienteOpt =
                ingredienteRepository.findById(dto.getIdIngrediente());

        if (ingredienteOpt.isEmpty()) {
            throw new IllegalArgumentException("Ingrediente não encontrado.");
        }

        Optional<CategoriaIngrediente> categoriaOpt =
                categoriaRepository.findById(dto.getIdCategoria());

        if (categoriaOpt.isEmpty()) {
            throw new IllegalArgumentException("Categoria não encontrada.");
        }

        Ingrediente ingrediente = ingredienteOpt.get();
        ingrediente.setCategoria(categoriaOpt.get());
        ingrediente.setNomeIngrediente(dto.getNomeIngrediente());

        Ingrediente atualizado = ingredienteRepository.save(ingrediente);

        return toDTO(atualizado);
    }

    @Override
    @Transactional
    public void excluir(Long idIngrediente) {

        Optional<Ingrediente> ingredienteOpt =
                ingredienteRepository.findById(idIngrediente);

        if (ingredienteOpt.isEmpty()) {
            throw new IllegalArgumentException("Ingrediente não encontrado.");
        }

        ingredienteRepository.delete(ingredienteOpt.get());
    }

    private IngredienteDTO toDTO(Ingrediente ingrediente) {

        IngredienteDTO dto = new IngredienteDTO();

        dto.setIdIngrediente(ingrediente.getIdIngrediente());
        dto.setIdCategoria(ingrediente.getCategoria().getIdCategoria());
        dto.setNomeIngrediente(ingrediente.getNomeIngrediente());

        return dto;
    }
}
