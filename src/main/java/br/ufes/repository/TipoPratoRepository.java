package br.ufes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import br.ufes.model.TipoPrato;

public interface TipoPratoRepository extends JpaRepository<TipoPrato, Long> {}