package br.ufes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import br.ufes.model.unidademedida.internal.UnidadeMedida;

public interface IUnidadeMedidaRepository extends JpaRepository<UnidadeMedida, Long> {}