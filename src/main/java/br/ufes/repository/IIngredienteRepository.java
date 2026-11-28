package br.ufes.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import br.ufes.model.ingrediente.internal.Ingrediente;

public interface IIngredienteRepository extends JpaRepository<Ingrediente, Long> {
    List<Ingrediente> findByCategoriaIdCategoria(Long idCategoria);
}
