package br.ufes.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import br.ufes.model.LivroReceita;

public interface ILivroReceitaRepository extends JpaRepository<LivroReceita, Long> {
    List<LivroReceita> findByDonoIdUsuario(Long idDono);
    List<LivroReceita> findByVisibilidadeLivro(String visibilidadeLivro);
}