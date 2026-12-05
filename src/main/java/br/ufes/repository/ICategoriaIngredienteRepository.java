package br.ufes.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.ufes.model.categoriaingrediente.internal.CategoriaIngrediente;

public interface ICategoriaIngredienteRepository extends JpaRepository<CategoriaIngrediente, Long> {
    List<CategoriaIngrediente> findAllByOrderByNomeCategoriaAsc();

    @Query("SELECT c FROM CategoriaIngrediente c LEFT JOIN c.dono dono "
            + "WHERE dono.idUsuario = :idUsuario OR dono IS NULL "
            + "ORDER BY c.nomeCategoria")
    List<CategoriaIngrediente> findVisiveisParaUsuario(@Param("idUsuario") Long idUsuario);

    @Query("SELECT c FROM CategoriaIngrediente c LEFT JOIN c.dono dono "
            + "WHERE LOWER(c.nomeCategoria) = LOWER(:nome) "
            + "AND (dono.idUsuario = :idUsuario OR dono IS NULL)")
    List<CategoriaIngrediente> findVisiveisPorNome(
            @Param("nome") String nome,
            @Param("idUsuario") Long idUsuario);
}
