package br.ufes.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufes.model.receitaingrediente.internal.ReceitaIngrediente;

public interface IReceitaIngredienteRepository extends JpaRepository<ReceitaIngrediente, Long> {
    List<ReceitaIngrediente> findByReceitaIdReceita(Long idReceita);
    long countByIngredienteIdIngrediente(Long idIngrediente);
    long countByUnidadeIdUnidade(Long idUnidade);
    long countByUnidadeIdUnidadeAndReceitaAutorIdUsuario(Long idUnidade, Long idAutor);
    long countByIngredienteIdIngredienteAndReceitaAutorIdUsuario(Long idIngrediente, Long idAutor);
}
