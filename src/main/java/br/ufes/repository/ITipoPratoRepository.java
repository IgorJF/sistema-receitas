package br.ufes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import br.ufes.model.TipoPrato;

public interface ITipoPratoRepository extends JpaRepository<TipoPrato, Long> {}