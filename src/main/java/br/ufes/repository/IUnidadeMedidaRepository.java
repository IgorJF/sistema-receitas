package br.ufes.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import br.ufes.model.unidademedida.internal.UnidadeMedida;

public interface IUnidadeMedidaRepository extends JpaRepository<UnidadeMedida, Long> {
    List<UnidadeMedida> findAllByOrderByNomeUnidadeAsc();
    Optional<UnidadeMedida> findBySiglaUnidadeIgnoreCase(String siglaUnidade);
    Optional<UnidadeMedida> findByNomeUnidadeIgnoreCase(String nomeUnidade);
}
