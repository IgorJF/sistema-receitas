package br.ufes.model.tipoprato.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufes.model.tipoprato.ITipoPratoService;
import br.ufes.model.tipoprato.TipoPratoDTO;
import br.ufes.model.usuario.internal.Usuario;
import br.ufes.repository.IReceitaRepository;
import br.ufes.repository.ITipoPratoRepository;
import br.ufes.repository.IUsuarioRepository;

@Service
public class TipoPratoServiceImpl implements ITipoPratoService {

    private final ITipoPratoRepository tipoPratoRepository;
    private final IReceitaRepository receitaRepository;
    private final IUsuarioRepository usuarioRepository;

    public TipoPratoServiceImpl(
            ITipoPratoRepository tipoPratoRepository,
            IReceitaRepository receitaRepository,
            IUsuarioRepository usuarioRepository) {

        this.tipoPratoRepository = tipoPratoRepository;
        this.receitaRepository = receitaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TipoPratoDTO> listarTodos() {

        return toDTOs(tipoPratoRepository.findAllByOrderByNomeTipoPratoAsc());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TipoPratoDTO> listarVisiveisParaUsuario(Long idUsuario) {

        return toDTOs(tipoPratoRepository.findVisiveisParaUsuario(idUsuario));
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
    public TipoPratoDTO salvar(TipoPratoDTO dto, Long idDono) {

        validar(dto, idDono);

        Usuario dono = usuarioRepository.findById(idDono)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        TipoPrato tipo = new TipoPrato();

        tipo.setNomeTipoPrato(dto.getNomeTipoPrato().trim());
        tipo.setDono(dono);

        TipoPrato salvo = tipoPratoRepository.save(tipo);

        return toDTO(salvo);
    }

    @Override
    @Transactional
    public TipoPratoDTO atualizar(TipoPratoDTO dto, Long idDono) {

        TipoPrato tipo = tipoDoDono(dto.getIdTipoPrato(), idDono);

        validar(dto, idDono);

        tipo.setNomeTipoPrato(dto.getNomeTipoPrato().trim());

        TipoPrato atualizado = tipoPratoRepository.save(tipo);

        return toDTO(atualizado);
    }

    @Override
    @Transactional
    public void excluir(Long idTipoPrato, Long idDono) {

        TipoPrato tipo = tipoDoDono(idTipoPrato, idDono);

        long qtdReceitas = receitaRepository.countByTipoPratoIdTipoPrato(idTipoPrato);

        if (qtdReceitas > 0) {
            throw new IllegalArgumentException(
                    "Não é possível excluir este tipo de prato: existem "
                    + qtdReceitas + " receita(s) que o utilizam.");
        }

        tipoPratoRepository.delete(tipo);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarReceitas(Long idTipoPrato, Long idUsuario) {

        return receitaRepository.countByTipoPratoIdTipoPratoAndAutorIdUsuario(
                idTipoPrato, idUsuario);
    }

    private void validar(TipoPratoDTO dto, Long idDono) {

        if (dto.getNomeTipoPrato() == null || dto.getNomeTipoPrato().isBlank()) {
            throw new IllegalArgumentException("O nome do tipo de prato é obrigatório.");
        }

        if (dto.getNomeTipoPrato().trim().length() > 60) {
            throw new IllegalArgumentException(
                    "O nome do tipo de prato deve ter no máximo 60 caracteres.");
        }

        for (TipoPrato existente : tipoPratoRepository.findVisiveisPorNome(
                dto.getNomeTipoPrato().trim(), idDono)) {

            if (!existente.getIdTipoPrato().equals(dto.getIdTipoPrato())) {
                throw new IllegalArgumentException(
                        existente.getDono() == null
                                ? "Já existe um tipo de prato padrão do sistema com este nome."
                                : "Você já possui um tipo de prato com este nome.");
            }
        }
    }

    private TipoPrato tipoDoDono(Long idTipoPrato, Long idDono) {

        if (idTipoPrato == null) {
            throw new IllegalArgumentException("Tipo de prato não encontrado.");
        }

        TipoPrato tipo = tipoPratoRepository.findById(idTipoPrato)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de prato não encontrado."));

        if (tipo.getDono() == null) {
            throw new IllegalArgumentException(
                    "Tipos de prato padrão do sistema não podem ser alterados ou excluídos.");
        }

        if (!idDono.equals(tipo.getDono().getIdUsuario())) {
            throw new IllegalArgumentException(
                    "Tipo de prato não encontrado ou não pertence ao usuário.");
        }

        return tipo;
    }

    private List<TipoPratoDTO> toDTOs(List<TipoPrato> tipos) {

        List<TipoPratoDTO> dtos = new ArrayList<>();

        for (TipoPrato tipo : tipos) {
            dtos.add(toDTO(tipo));
        }

        return dtos;
    }

    private TipoPratoDTO toDTO(TipoPrato tipo) {

        TipoPratoDTO dto = new TipoPratoDTO();

        dto.setIdTipoPrato(tipo.getIdTipoPrato());
        dto.setIdDono(tipo.getDono() == null ? null : tipo.getDono().getIdUsuario());
        dto.setNomeTipoPrato(tipo.getNomeTipoPrato());

        return dto;
    }
}
