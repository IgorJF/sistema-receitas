package br.ufes.model.unidademedida.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufes.model.unidademedida.IUnidadeMedidaService;
import br.ufes.model.unidademedida.UnidadeMedidaDTO;
import br.ufes.repository.IReceitaIngredienteRepository;
import br.ufes.repository.IUnidadeMedidaRepository;

@Service
public class UnidadeMedidaServiceImpl implements IUnidadeMedidaService {

    private final IUnidadeMedidaRepository unidadeRepository;
    private final IReceitaIngredienteRepository receitaIngredienteRepository;

    public UnidadeMedidaServiceImpl(
            IUnidadeMedidaRepository unidadeRepository,
            IReceitaIngredienteRepository receitaIngredienteRepository) {

        this.unidadeRepository = unidadeRepository;
        this.receitaIngredienteRepository = receitaIngredienteRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UnidadeMedidaDTO> listarTodos() {

        List<UnidadeMedida> unidades = unidadeRepository.findAllByOrderByNomeUnidadeAsc();
        List<UnidadeMedidaDTO> dtos = new ArrayList<>();

        for (UnidadeMedida unidade : unidades) {
            dtos.add(toDTO(unidade));
        }

        return dtos;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UnidadeMedidaDTO> buscarPorId(Long idUnidade) {

        Optional<UnidadeMedida> unidadeOpt = unidadeRepository.findById(idUnidade);

        if (unidadeOpt.isPresent()) {
            return Optional.of(toDTO(unidadeOpt.get()));
        }

        return Optional.empty();
    }

    @Override
    @Transactional
    public UnidadeMedidaDTO salvar(UnidadeMedidaDTO dto) {

        validar(dto);
        verificarDuplicados(dto, null);

        UnidadeMedida unidade = new UnidadeMedida();

        unidade.setNomeUnidade(dto.getNomeUnidade().trim());
        unidade.setSiglaUnidade(dto.getSiglaUnidade().trim());

        UnidadeMedida salva = unidadeRepository.save(unidade);

        return toDTO(salva);
    }

    @Override
    @Transactional
    public UnidadeMedidaDTO atualizar(UnidadeMedidaDTO dto) {

        validar(dto);

        Optional<UnidadeMedida> unidadeOpt = unidadeRepository.findById(dto.getIdUnidade());

        if (unidadeOpt.isEmpty()) {
            throw new IllegalArgumentException("Unidade de medida não encontrada.");
        }

        verificarDuplicados(dto, dto.getIdUnidade());

        UnidadeMedida unidade = unidadeOpt.get();

        unidade.setNomeUnidade(dto.getNomeUnidade().trim());
        unidade.setSiglaUnidade(dto.getSiglaUnidade().trim());

        UnidadeMedida atualizada = unidadeRepository.save(unidade);

        return toDTO(atualizada);
    }

    @Override
    @Transactional
    public void excluir(Long idUnidade) {

        Optional<UnidadeMedida> unidadeOpt = unidadeRepository.findById(idUnidade);

        if (unidadeOpt.isEmpty()) {
            throw new IllegalArgumentException("Unidade de medida não encontrada.");
        }

        long qtdUso = receitaIngredienteRepository.countByUnidadeIdUnidade(idUnidade);

        if (qtdUso > 0) {
            throw new IllegalArgumentException(
                    "Não é possível excluir esta unidade de medida: ela é usada em "
                    + qtdUso + " ingrediente(s) de receitas.");
        }

        unidadeRepository.delete(unidadeOpt.get());
    }

    @Override
    @Transactional(readOnly = true)
    public long contarUso(Long idUnidade) {

        return receitaIngredienteRepository.countByUnidadeIdUnidade(idUnidade);
    }

    private void validar(UnidadeMedidaDTO dto) {

        if (dto.getNomeUnidade() == null || dto.getNomeUnidade().isBlank()) {
            throw new IllegalArgumentException("O nome da unidade de medida é obrigatório.");
        }

        if (dto.getNomeUnidade().trim().length() > 40) {
            throw new IllegalArgumentException(
                    "O nome da unidade de medida deve ter no máximo 40 caracteres.");
        }

        if (dto.getSiglaUnidade() == null || dto.getSiglaUnidade().isBlank()) {
            throw new IllegalArgumentException("A sigla da unidade de medida é obrigatória.");
        }

        if (dto.getSiglaUnidade().trim().length() > 15) {
            throw new IllegalArgumentException(
                    "A sigla da unidade de medida deve ter no máximo 15 caracteres.");
        }
    }

    private void verificarDuplicados(UnidadeMedidaDTO dto, Long idIgnorar) {

        Optional<UnidadeMedida> mesmaSigla =
                unidadeRepository.findBySiglaUnidadeIgnoreCase(dto.getSiglaUnidade().trim());

        if (mesmaSigla.isPresent() && !mesmaSigla.get().getIdUnidade().equals(idIgnorar)) {
            throw new IllegalArgumentException(
                    "Já existe uma unidade de medida com esta sigla.");
        }

        Optional<UnidadeMedida> mesmoNome =
                unidadeRepository.findByNomeUnidadeIgnoreCase(dto.getNomeUnidade().trim());

        if (mesmoNome.isPresent() && !mesmoNome.get().getIdUnidade().equals(idIgnorar)) {
            throw new IllegalArgumentException(
                    "Já existe uma unidade de medida com este nome.");
        }
    }

    private UnidadeMedidaDTO toDTO(UnidadeMedida unidade) {

        UnidadeMedidaDTO dto = new UnidadeMedidaDTO();

        dto.setIdUnidade(unidade.getIdUnidade());
        dto.setNomeUnidade(unidade.getNomeUnidade());
        dto.setSiglaUnidade(unidade.getSiglaUnidade());

        return dto;
    }
}
