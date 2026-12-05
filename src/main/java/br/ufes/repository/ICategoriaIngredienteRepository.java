package br.ufes.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufes.model.categoriaingrediente.internal.CategoriaIngrediente;

public interface ICategoriaIngredienteRepository extends JpaRepository<CategoriaIngrediente, Long> {
    List<CategoriaIngrediente> findAllByOrderByNomeCategoriaAsc();
    Optional<CategoriaIngrediente> findByNomeCategoriaIgnoreCase(String nomeCategoria);
}
