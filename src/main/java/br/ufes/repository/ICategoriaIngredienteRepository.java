package br.ufes.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufes.model.categoriaingrediente.internal.CategoriaIngrediente;

public interface ICategoriaIngredienteRepository extends JpaRepository<CategoriaIngrediente, Long> {}
