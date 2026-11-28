package br.ufes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import br.ufes.model.UnidadeMedida;

public interface UnidadeMedidaRepository extends JpaRepository<UnidadeMedida, Long> {}