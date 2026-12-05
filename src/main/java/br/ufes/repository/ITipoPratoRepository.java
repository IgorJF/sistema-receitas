package br.ufes.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import br.ufes.model.tipoprato.internal.TipoPrato;

public interface ITipoPratoRepository extends JpaRepository<TipoPrato, Long> {
    List<TipoPrato> findAllByOrderByNomeTipoPratoAsc();
    Optional<TipoPrato> findByNomeTipoPratoIgnoreCase(String nomeTipoPrato);
}
