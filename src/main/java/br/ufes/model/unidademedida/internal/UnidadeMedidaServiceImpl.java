package br.ufes.model.unidademedida.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufes.model.unidademedida.IUnidadeMedidaService;
import br.ufes.model.unidademedida.UnidadeMedidaDTO;
import br.ufes.model.usuario.internal.Usuario;
import br.ufes.repository.IReceitaIngredienteRepository;
import br.ufes.repository.IUnidadeMedidaRepository;
import br.ufes.repository.IUsuarioRepository;

@Service
public class UnidadeMedidaServiceImpl implements IUnidadeMedidaService {

    private final IUnidadeMedidaRepository unidadeRepository;
    private final IReceitaIngredienteRepository receitaIngredienteRepository;
    private final IUsuarioRepository usuarioRepository;

    public UnidadeMedidaServiceImpl(
            IUnidadeMedidaRepository unidadeRepository,
            IReceitaIngredienteRepository receitaIngredienteRepository,
            IUsuarioRepository usuarioRepository) {

        this.unidadeRepository = unidadeRepository;
        this.receitaIngredienteRepository = receitaIngredienteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UnidadeMedidaDTO> listarTodos() {

        return toDTOs(unidadeRepository.findAllByOrderByNomeUnidadeAsc());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UnidadeMedidaDTO> listarVisiveisParaUsuario(Long idUsuario) {

        return toDTOs(unidadeRepository.findVisiveisParaUsuario(idUsuario));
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
    public UnidadeMedidaDTO salvar(UnidadeMedidaDTO dto, Long idDono) {

        validar(dto);
        verificarDuplicados(dto, idDono);

        Usuario dono = usuarioRepository.findById(idDono)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        UnidadeMedida unidade = new UnidadeMedida();

        unidade.setNomeUnidade(dto.getNomeUnidade().trim());
        unidade.setSiglaUnidade(dto.getSiglaUnidade().trim());
        unidade.setDono(dono);

        UnidadeMedida salva = unidadeRepository.save(unidade);

        return toDTO(salva);
    }

    @Override
    @Transactional
    public UnidadeMedidaDTO atualizar(UnidadeMedidaDTO dto, Long idDono) {

        UnidadeMedida unidade = unidadeDoDono(dto.getIdUnidade(), idDono);

        validar(dto);
        verificarDuplicados(dto, idDono);

        unidade.setNomeUnidade(dto.getNomeUnidade().trim());
        unidade.setSiglaUnidade(dto.getSiglaUnidade().trim());

        UnidadeMedida atualizada = unidadeRepository.save(unidade);

        return toDTO(atualizada);
    }

    @Override
    @Transactional
    public void excluir(Long idUnidade, Long idDono) {

        UnidadeMedida unidade = unidadeDoDono(idUnidade, idDono);

        long qtdUso = receitaIngredienteRepository.countByUnidadeIdUnidade(idUnidade);

        if (qtdUso > 0) {
            throw new IllegalArgumentException(
                    "Não é possível excluir esta unidade de medida: ela é usada em "
                    + qtdUso + " ingrediente(s) de receitas.");
        }

        unidadeRepository.delete(unidade);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarUso(Long idUnidade, Long idUsuario) {

        return receitaIngredienteRepository
                .countByUnidadeIdUnidadeAndReceitaAutorIdUsuario(idUnidade, idUsuario);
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

    private void verificarDuplicados(UnidadeMedidaDTO dto, Long idDono) {

        for (UnidadeMedida existente : unidadeRepository.findVisiveisPorSigla(
                dto.getSiglaUnidade().trim(), idDono)) {

            if (!existente.getIdUnidade().equals(dto.getIdUnidade())) {
                throw new IllegalArgumentException(
                        existente.getDono() == null
                                ? "Já existe uma unidade padrão do sistema com esta sigla."
                                : "Você já possui uma unidade de medida com esta sigla.");
            }
        }

        for (UnidadeMedida existente : unidadeRepository.findVisiveisPorNome(
                dto.getNomeUnidade().trim(), idDono)) {

            if (!existente.getIdUnidade().equals(dto.getIdUnidade())) {
                throw new IllegalArgumentException(
                        existente.getDono() == null
                                ? "Já existe uma unidade padrão do sistema com este nome."
                                : "Você já possui uma unidade de medida com este nome.");
            }
        }
    }

    private UnidadeMedida unidadeDoDono(Long idUnidade, Long idDono) {

        if (idUnidade == null) {
            throw new IllegalArgumentException("Unidade de medida não encontrada.");
        }

        UnidadeMedida unidade = unidadeRepository.findById(idUnidade)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unidade de medida não encontrada."));

        if (unidade.getDono() == null) {
            throw new IllegalArgumentException(
                    "Unidades de medida padrão do sistema não podem ser alteradas ou excluídas.");
        }

        if (!idDono.equals(unidade.getDono().getIdUsuario())) {
            throw new IllegalArgumentException(
                    "Unidade de medida não encontrada ou não pertence ao usuário.");
        }

        return unidade;
    }

    private List<UnidadeMedidaDTO> toDTOs(List<UnidadeMedida> unidades) {

        List<UnidadeMedidaDTO> dtos = new ArrayList<>();

        for (UnidadeMedida unidade : unidades) {
            dtos.add(toDTO(unidade));
        }

        return dtos;
    }

    private UnidadeMedidaDTO toDTO(UnidadeMedida unidade) {

        UnidadeMedidaDTO dto = new UnidadeMedidaDTO();

        dto.setIdUnidade(unidade.getIdUnidade());
        dto.setIdDono(unidade.getDono() == null ? null : unidade.getDono().getIdUsuario());
        dto.setNomeUnidade(unidade.getNomeUnidade());
        dto.setSiglaUnidade(unidade.getSiglaUnidade());

        return dto;
    }
}
