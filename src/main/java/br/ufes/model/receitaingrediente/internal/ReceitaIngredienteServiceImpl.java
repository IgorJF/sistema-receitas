package br.ufes.model.receitaingrediente.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufes.model.ingrediente.internal.Ingrediente;
import br.ufes.model.receita.internal.Receita;
import br.ufes.model.receitaingrediente.IReceitaIngredienteService;
import br.ufes.model.receitaingrediente.ReceitaIngredienteDTO;
import br.ufes.model.unidademedida.internal.UnidadeMedida;
import br.ufes.repository.IIngredienteRepository;
import br.ufes.repository.IReceitaIngredienteRepository;
import br.ufes.repository.IReceitaRepository;
import br.ufes.repository.IUnidadeMedidaRepository;

@Service
public class ReceitaIngredienteServiceImpl implements IReceitaIngredienteService {

    private final IReceitaIngredienteRepository receitaIngredienteRepository;
    private final IReceitaRepository receitaRepository;
    private final IIngredienteRepository ingredienteRepository;
    private final IUnidadeMedidaRepository unidadeRepository;

    public ReceitaIngredienteServiceImpl(
            IReceitaIngredienteRepository receitaIngredienteRepository,
            IReceitaRepository receitaRepository,
            IIngredienteRepository ingredienteRepository,
            IUnidadeMedidaRepository unidadeRepository) {

        this.receitaIngredienteRepository = receitaIngredienteRepository;
        this.receitaRepository = receitaRepository;
        this.ingredienteRepository = ingredienteRepository;
        this.unidadeRepository = unidadeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReceitaIngredienteDTO> listarPorReceita(Long idReceita) {

        List<ReceitaIngrediente> itens =
                receitaIngredienteRepository.findByReceitaIdReceita(idReceita);
        List<ReceitaIngredienteDTO> dtos = new ArrayList<>();

        for (ReceitaIngrediente item : itens) {
            dtos.add(toDTO(item));
        }

        return dtos;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ReceitaIngredienteDTO> buscarPorId(Long idReceitaIngrediente) {

        Optional<ReceitaIngrediente> itemOpt =
                receitaIngredienteRepository.findById(idReceitaIngrediente);

        if (itemOpt.isPresent()) {
            return Optional.of(toDTO(itemOpt.get()));
        }

        return Optional.empty();
    }

    @Override
    @Transactional
    public ReceitaIngredienteDTO salvar(ReceitaIngredienteDTO dto) {

        validar(dto);

        if (dto.getIdReceita() == null) {
            throw new IllegalArgumentException("Receita não informada.");
        }

        Optional<Receita> receitaOpt = receitaRepository.findById(dto.getIdReceita());

        if (receitaOpt.isEmpty()) {
            throw new IllegalArgumentException("Receita não encontrada.");
        }

        Receita receita = receitaOpt.get();

        Ingrediente ingrediente = buscarIngrediente(dto.getIdIngrediente(), receita);
        UnidadeMedida unidade = buscarUnidade(dto.getIdUnidade(), receita);

        verificarDuplicado(receita.getIdReceita(), ingrediente.getIdIngrediente(), null);

        ReceitaIngrediente item = new ReceitaIngrediente();

        item.setReceita(receita);
        item.setIngrediente(ingrediente);
        item.setUnidade(unidade);
        item.setQuantidade(dto.getQuantidade());

        ReceitaIngrediente salvo = receitaIngredienteRepository.save(item);

        // Mantém a coleção da receita sincronizada (cascade/orphanRemoval)
        receita.getIngredientes().add(salvo);

        return toDTO(salvo);
    }

    @Override
    @Transactional
    public ReceitaIngredienteDTO atualizar(ReceitaIngredienteDTO dto) {

        validar(dto);

        Optional<ReceitaIngrediente> itemOpt =
                receitaIngredienteRepository.findById(dto.getIdReceitaIngrediente());

        if (itemOpt.isEmpty()) {
            throw new IllegalArgumentException("Ingrediente da receita não encontrado.");
        }

        ReceitaIngrediente item = itemOpt.get();
        Receita receita = item.getReceita();

        Ingrediente ingrediente = buscarIngrediente(dto.getIdIngrediente(), receita);
        UnidadeMedida unidade = buscarUnidade(dto.getIdUnidade(), receita);

        verificarDuplicado(
                receita.getIdReceita(),
                ingrediente.getIdIngrediente(),
                item.getIdReceitaIngrediente());

        item.setIngrediente(ingrediente);
        item.setUnidade(unidade);
        item.setQuantidade(dto.getQuantidade());

        ReceitaIngrediente atualizado = receitaIngredienteRepository.save(item);

        return toDTO(atualizado);
    }

    @Override
    @Transactional
    public void excluir(Long idReceitaIngrediente) {

        Optional<ReceitaIngrediente> itemOpt =
                receitaIngredienteRepository.findById(idReceitaIngrediente);

        if (itemOpt.isEmpty()) {
            throw new IllegalArgumentException("Ingrediente da receita não encontrado.");
        }

        ReceitaIngrediente item = itemOpt.get();

        // Remove pela coleção da receita (orphanRemoval apaga o registro)
        item.getReceita().getIngredientes().remove(item);

        receitaIngredienteRepository.delete(item);
    }

    private void validar(ReceitaIngredienteDTO dto) {

        if (dto.getIdIngrediente() == null) {
            throw new IllegalArgumentException("Selecione o ingrediente.");
        }

        if (dto.getIdUnidade() == null) {
            throw new IllegalArgumentException("Selecione a unidade de medida.");
        }

        if (dto.getQuantidade() <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }

        if (dto.getQuantidade() >= 100000000) {
            throw new IllegalArgumentException("A quantidade informada é grande demais.");
        }
    }

    private Ingrediente buscarIngrediente(Long idIngrediente, Receita receita) {

        Optional<Ingrediente> ingredienteOpt = ingredienteRepository.findById(idIngrediente);

        if (ingredienteOpt.isEmpty()) {
            throw new IllegalArgumentException("Ingrediente não encontrado.");
        }

        Ingrediente ingrediente = ingredienteOpt.get();

        // Só pode usar ingrediente padrão do sistema ou do próprio autor da receita
        if (ingrediente.getDono() != null
                && !ingrediente.getDono().getIdUsuario()
                        .equals(receita.getAutor().getIdUsuario())) {
            throw new IllegalArgumentException(
                    "Este ingrediente não está disponível para esta receita.");
        }

        return ingrediente;
    }

    private UnidadeMedida buscarUnidade(Long idUnidade, Receita receita) {

        Optional<UnidadeMedida> unidadeOpt = unidadeRepository.findById(idUnidade);

        if (unidadeOpt.isEmpty()) {
            throw new IllegalArgumentException("Unidade de medida não encontrada.");
        }

        UnidadeMedida unidade = unidadeOpt.get();

        // Só pode usar unidade padrão do sistema ou do próprio autor da receita
        if (unidade.getDono() != null
                && !unidade.getDono().getIdUsuario()
                        .equals(receita.getAutor().getIdUsuario())) {
            throw new IllegalArgumentException(
                    "Esta unidade de medida não está disponível para esta receita.");
        }

        return unidade;
    }

    private void verificarDuplicado(Long idReceita, Long idIngrediente, Long idIgnorar) {

        for (ReceitaIngrediente existente :
                receitaIngredienteRepository.findByReceitaIdReceita(idReceita)) {

            if (existente.getIngrediente().getIdIngrediente().equals(idIngrediente)
                    && !existente.getIdReceitaIngrediente().equals(idIgnorar)) {
                throw new IllegalArgumentException(
                        "Este ingrediente já foi adicionado à receita.");
            }
        }
    }

    private ReceitaIngredienteDTO toDTO(ReceitaIngrediente item) {

        ReceitaIngredienteDTO dto = new ReceitaIngredienteDTO();

        dto.setIdReceitaIngrediente(item.getIdReceitaIngrediente());
        dto.setIdReceita(item.getReceita().getIdReceita());
        dto.setIdIngrediente(item.getIngrediente().getIdIngrediente());
        dto.setIdUnidade(item.getUnidade().getIdUnidade());
        dto.setQuantidade(item.getQuantidade());

        return dto;
    }
}
