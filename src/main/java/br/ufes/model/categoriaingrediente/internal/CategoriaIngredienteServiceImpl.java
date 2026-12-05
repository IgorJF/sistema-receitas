package br.ufes.model.categoriaingrediente.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufes.model.categoriaingrediente.CategoriaIngredienteDTO;
import br.ufes.model.categoriaingrediente.ICategoriaIngredienteService;
import br.ufes.repository.ICategoriaIngredienteRepository;
import br.ufes.repository.IIngredienteRepository;

@Service
public class CategoriaIngredienteServiceImpl implements ICategoriaIngredienteService {

    private final ICategoriaIngredienteRepository categoriaRepository;
    private final IIngredienteRepository ingredienteRepository;

    public CategoriaIngredienteServiceImpl(
            ICategoriaIngredienteRepository categoriaRepository,
            IIngredienteRepository ingredienteRepository) {

        this.categoriaRepository = categoriaRepository;
        this.ingredienteRepository = ingredienteRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaIngredienteDTO> listarTodos() {

        List<CategoriaIngrediente> categorias =
                categoriaRepository.findAllByOrderByNomeCategoriaAsc();
        List<CategoriaIngredienteDTO> dtos = new ArrayList<>();

        for (CategoriaIngrediente categoria : categorias) {
            dtos.add(toDTO(categoria));
        }

        return dtos;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CategoriaIngredienteDTO> buscarPorId(Long idCategoria) {

        Optional<CategoriaIngrediente> categoriaOpt =
                categoriaRepository.findById(idCategoria);

        if (categoriaOpt.isPresent()) {
            return Optional.of(toDTO(categoriaOpt.get()));
        }

        return Optional.empty();
    }

    @Override
    @Transactional
    public CategoriaIngredienteDTO salvar(CategoriaIngredienteDTO dto) {

        validar(dto);

        Optional<CategoriaIngrediente> existente =
                categoriaRepository.findByNomeCategoriaIgnoreCase(dto.getNomeCategoria().trim());

        if (existente.isPresent()) {
            throw new IllegalArgumentException("Já existe uma categoria com este nome.");
        }

        CategoriaIngrediente categoria = new CategoriaIngrediente();

        categoria.setNomeCategoria(dto.getNomeCategoria().trim());

        CategoriaIngrediente salva = categoriaRepository.save(categoria);

        return toDTO(salva);
    }

    @Override
    @Transactional
    public CategoriaIngredienteDTO atualizar(CategoriaIngredienteDTO dto) {

        validar(dto);

        Optional<CategoriaIngrediente> categoriaOpt =
                categoriaRepository.findById(dto.getIdCategoria());

        if (categoriaOpt.isEmpty()) {
            throw new IllegalArgumentException("Categoria não encontrada.");
        }

        Optional<CategoriaIngrediente> existente =
                categoriaRepository.findByNomeCategoriaIgnoreCase(dto.getNomeCategoria().trim());

        if (existente.isPresent()
                && !existente.get().getIdCategoria().equals(dto.getIdCategoria())) {
            throw new IllegalArgumentException("Já existe uma categoria com este nome.");
        }

        CategoriaIngrediente categoria = categoriaOpt.get();

        categoria.setNomeCategoria(dto.getNomeCategoria().trim());

        CategoriaIngrediente atualizada = categoriaRepository.save(categoria);

        return toDTO(atualizada);
    }

    @Override
    @Transactional
    public void excluir(Long idCategoria) {

        Optional<CategoriaIngrediente> categoriaOpt =
                categoriaRepository.findById(idCategoria);

        if (categoriaOpt.isEmpty()) {
            throw new IllegalArgumentException("Categoria não encontrada.");
        }

        long qtdIngredientes = ingredienteRepository.countByCategoriaIdCategoria(idCategoria);

        if (qtdIngredientes > 0) {
            throw new IllegalArgumentException(
                    "Não é possível excluir esta categoria: existem "
                    + qtdIngredientes + " ingrediente(s) cadastrados nela.");
        }

        categoriaRepository.delete(categoriaOpt.get());
    }

    @Override
    @Transactional(readOnly = true)
    public long contarIngredientes(Long idCategoria) {

        return ingredienteRepository.countByCategoriaIdCategoria(idCategoria);
    }

    private void validar(CategoriaIngredienteDTO dto) {

        if (dto.getNomeCategoria() == null || dto.getNomeCategoria().isBlank()) {
            throw new IllegalArgumentException("O nome da categoria é obrigatório.");
        }

        if (dto.getNomeCategoria().trim().length() > 60) {
            throw new IllegalArgumentException(
                    "O nome da categoria deve ter no máximo 60 caracteres.");
        }
    }

    private CategoriaIngredienteDTO toDTO(CategoriaIngrediente categoria) {

        CategoriaIngredienteDTO dto = new CategoriaIngredienteDTO();

        dto.setIdCategoria(categoria.getIdCategoria());
        dto.setNomeCategoria(categoria.getNomeCategoria());

        return dto;
    }
}
