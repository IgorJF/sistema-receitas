package br.ufes.model.tipoprato.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufes.model.tipoprato.ITipoPratoService;
import br.ufes.model.tipoprato.TipoPratoDTO;
import br.ufes.repository.IReceitaRepository;
import br.ufes.repository.ITipoPratoRepository;

@Service
public class TipoPratoServiceImpl implements ITipoPratoService {

    private final ITipoPratoRepository tipoPratoRepository;
    private final IReceitaRepository receitaRepository;

    public TipoPratoServiceImpl(
            ITipoPratoRepository tipoPratoRepository,
            IReceitaRepository receitaRepository) {

        this.tipoPratoRepository = tipoPratoRepository;
        this.receitaRepository = receitaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TipoPratoDTO> listarTodos() {

        List<TipoPrato> tipos = tipoPratoRepository.findAllByOrderByNomeTipoPratoAsc();
        List<TipoPratoDTO> dtos = new ArrayList<>();

        for (TipoPrato tipo : tipos) {
            dtos.add(toDTO(tipo));
        }

        return dtos;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TipoPratoDTO> buscarPorId(Long idTipoPrato) {

        Optional<TipoPrato> tipoOpt = tipoPratoRepository.findById(idTipoPrato);

        if (tipoOpt.isPresent()) {
            return Optional.of(toDTO(tipoOpt.get()));
        }

        return Optional.empty();
    }

    @Override
    @Transactional
    public TipoPratoDTO salvar(TipoPratoDTO dto) {

        validar(dto);

        Optional<TipoPrato> existente =
                tipoPratoRepository.findByNomeTipoPratoIgnoreCase(dto.getNomeTipoPrato().trim());

        if (existente.isPresent()) {
            throw new IllegalArgumentException("Já existe um tipo de prato com este nome.");
        }

        TipoPrato tipo = new TipoPrato();

        tipo.setNomeTipoPrato(dto.getNomeTipoPrato().trim());

        TipoPrato salvo = tipoPratoRepository.save(tipo);

        return toDTO(salvo);
    }

    @Override
    @Transactional
    public TipoPratoDTO atualizar(TipoPratoDTO dto) {

        validar(dto);

        Optional<TipoPrato> tipoOpt = tipoPratoRepository.findById(dto.getIdTipoPrato());

        if (tipoOpt.isEmpty()) {
            throw new IllegalArgumentException("Tipo de prato não encontrado.");
        }

        Optional<TipoPrato> existente =
                tipoPratoRepository.findByNomeTipoPratoIgnoreCase(dto.getNomeTipoPrato().trim());

        if (existente.isPresent()
                && !existente.get().getIdTipoPrato().equals(dto.getIdTipoPrato())) {
            throw new IllegalArgumentException("Já existe um tipo de prato com este nome.");
        }

        TipoPrato tipo = tipoOpt.get();

        tipo.setNomeTipoPrato(dto.getNomeTipoPrato().trim());

        TipoPrato atualizado = tipoPratoRepository.save(tipo);

        return toDTO(atualizado);
    }

    @Override
    @Transactional
    public void excluir(Long idTipoPrato) {

        Optional<TipoPrato> tipoOpt = tipoPratoRepository.findById(idTipoPrato);

        if (tipoOpt.isEmpty()) {
            throw new IllegalArgumentException("Tipo de prato não encontrado.");
        }

        long qtdReceitas = receitaRepository.countByTipoPratoIdTipoPrato(idTipoPrato);

        if (qtdReceitas > 0) {
            throw new IllegalArgumentException(
                    "Não é possível excluir este tipo de prato: existem "
                    + qtdReceitas + " receita(s) que o utilizam.");
        }

        tipoPratoRepository.delete(tipoOpt.get());
    }

    @Override
    @Transactional(readOnly = true)
    public long contarReceitas(Long idTipoPrato) {

        return receitaRepository.countByTipoPratoIdTipoPrato(idTipoPrato);
    }

    private void validar(TipoPratoDTO dto) {

        if (dto.getNomeTipoPrato() == null || dto.getNomeTipoPrato().isBlank()) {
            throw new IllegalArgumentException("O nome do tipo de prato é obrigatório.");
        }

        if (dto.getNomeTipoPrato().trim().length() > 60) {
            throw new IllegalArgumentException(
                    "O nome do tipo de prato deve ter no máximo 60 caracteres.");
        }
    }

    private TipoPratoDTO toDTO(TipoPrato tipo) {

        TipoPratoDTO dto = new TipoPratoDTO();

        dto.setIdTipoPrato(tipo.getIdTipoPrato());
        dto.setNomeTipoPrato(tipo.getNomeTipoPrato());

        return dto;
    }
}
