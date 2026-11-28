package br.ufes.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import br.ufes.model.receita.internal.Receita;

public interface IReceitaRepository extends JpaRepository<Receita, Long> {
    List<Receita> findByAutorIdUsuario(Long idAutor);
    List<Receita> findByVisibilidadeReceita(String visibilidadeReceita);
}
