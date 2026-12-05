package br.ufes.model.categoriaingrediente.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufes.model.categoriaingrediente.CategoriaIngredienteDTO;
import br.ufes.model.categoriaingrediente.ICategoriaIngredienteService;
import br.ufes.model.usuario.internal.Usuario;
import br.ufes.repository.ICategoriaIngredienteRepository;
import br.ufes.repository.IIngredienteRepository;
import br.ufes.repository.IUsuarioRepository;

@Service
public class CategoriaIngredienteServiceImpl implements ICategoriaIngredienteService {

    private final ICategoriaIngredienteRepository categoriaRepository;
    private final IIngredienteRepository ingredienteRepository;
    private final IUsuarioRepository usuarioRepository;

    public CategoriaIngredienteServiceImpl(
            ICategoriaIngredienteRepository categoriaRepository,
            IIngredienteRepository ingredienteRepository,
            IUsuarioRepository usuarioRepository) {

        this.categoriaRepository = categoriaRepository;
        this.ingredienteRepository = ingredienteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaIngredienteDTO> listarTodos() {

        return toDTOs(categoriaRepository.findAllByOrderByNomeCategoriaAsc());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaIngredienteDTO> listarVisiveisParaUsuario(Long idUsuario) {

        return toDTOs(categoriaRepository.findVisiveisParaUsuario(idUsuario));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CategoriaIngredienteDTO> buscarPorId(Long idCategoria) {

        Optional<CategoriaIngrediente> categoriaOpt = categoriaRepository.findById(idCategoria);

        if (categoriaOpt.isPresent()) {
            return Optional.of(toDTO(categoriaOpt.get()));
        }

        return Optional.empty();
    }

    @Override
    @Transactional
    public CategoriaIngredienteDTO salvar(CategoriaIngredienteDTO dto, Long idDono) {

        validar(dto, idDono);

        Usuario dono = usuarioRepository.findById(idDono)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        CategoriaIngrediente categoria = new CategoriaIngrediente();

        categoria.setNomeCategoria(dto.getNomeCategoria().trim());
        categoria.setDono(dono);

        CategoriaIngrediente salva = categoriaRepository.save(categoria);

        return toDTO(salva);
    }

    @Override
    @Transactional
    public CategoriaIngredienteDTO atualizar(CategoriaIngredienteDTO dto, Long idDono) {

        CategoriaIngrediente categoria = categoriaDoDono(dto.getIdCategoria(), idDono);

        validar(dto, idDono);

        categoria.setNomeCategoria(dto.getNomeCategoria().trim());

        CategoriaIngrediente atualizada = categoriaRepository.save(categoria);

        return toDTO(atualizada);
    }

    @Override
    @Transactional
    public void excluir(Long idCategoria, Long idDono) {

        CategoriaIngrediente categoria = categoriaDoDono(idCategoria, idDono);

        long qtdIngredientes = ingredienteRepository.countByCategoriaIdCategoria(idCategoria);

        if (qtdIngredientes > 0) {
            throw new IllegalArgumentException(
                    "Não é possível excluir esta categoria: existem "
                    + qtdIngredientes + " ingrediente(s) cadastrados nela.");
        }

        categoriaRepository.delete(categoria);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarIngredientes(Long idCategoria, Long idUsuario) {

        return ingredienteRepository.countVisiveisPorCategoria(idCategoria, idUsuario);
    }

    private void validar(CategoriaIngredienteDTO dto, Long idDono) {

        if (dto.getNomeCategoria() == null || dto.getNomeCategoria().isBlank()) {
            throw new IllegalArgumentException("O nome da categoria é obrigatório.");
        }

        if (dto.getNomeCategoria().trim().length() > 60) {
            throw new IllegalArgumentException(
                    "O nome da categoria deve ter no máximo 60 caracteres.");
        }

        for (CategoriaIngrediente existente : categoriaRepository.findVisiveisPorNome(
                dto.getNomeCategoria().trim(), idDono)) {

            if (!existente.getIdCategoria().equals(dto.getIdCategoria())) {
                throw new IllegalArgumentException(
                        existente.getDono() == null
                                ? "Já existe uma categoria padrão do sistema com este nome."
                                : "Você já possui uma categoria com este nome.");
            }
        }
    }

    private CategoriaIngrediente categoriaDoDono(Long idCategoria, Long idDono) {

        if (idCategoria == null) {
            throw new IllegalArgumentException("Categoria não encontrada.");
        }

        CategoriaIngrediente categoria = categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada."));

        if (categoria.getDono() == null) {
            throw new IllegalArgumentException(
                    "Categorias padrão do sistema não podem ser alteradas ou excluídas.");
        }

        if (!idDono.equals(categoria.getDono().getIdUsuario())) {
            throw new IllegalArgumentException(
                    "Categoria não encontrada ou não pertence ao usuário.");
        }

        return categoria;
    }

    private List<CategoriaIngredienteDTO> toDTOs(List<CategoriaIngrediente> categorias) {

        List<CategoriaIngredienteDTO> dtos = new ArrayList<>();

        for (CategoriaIngrediente categoria : categorias) {
            dtos.add(toDTO(categoria));
        }

        return dtos;
    }

    private CategoriaIngredienteDTO toDTO(CategoriaIngrediente categoria) {

        CategoriaIngredienteDTO dto = new CategoriaIngredienteDTO();

        dto.setIdCategoria(categoria.getIdCategoria());
        dto.setIdDono(categoria.getDono() == null ? null : categoria.getDono().getIdUsuario());
        dto.setNomeCategoria(categoria.getNomeCategoria());

        return dto;
    }
}
