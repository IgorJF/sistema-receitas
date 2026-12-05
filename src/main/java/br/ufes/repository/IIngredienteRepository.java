package br.ufes.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.ufes.model.ingrediente.internal.Ingrediente;

public interface IIngredienteRepository extends JpaRepository<Ingrediente, Long> {
    List<Ingrediente> findByDonoIdUsuario(Long idDono);

    long countByCategoriaIdCategoria(Long idCategoria);

    @Query("SELECT COUNT(i) FROM Ingrediente i LEFT JOIN i.dono dono "
            + "WHERE i.categoria.idCategoria = :idCategoria "
            + "AND (dono.idUsuario = :idUsuario OR dono IS NULL)")
    long countVisiveisPorCategoria(
            @Param("idCategoria") Long idCategoria,
            @Param("idUsuario") Long idUsuario);

    @Query("SELECT i FROM Ingrediente i LEFT JOIN i.dono dono "
            + "WHERE LOWER(i.nomeIngrediente) = LOWER(:nome) "
            + "AND (dono.idUsuario = :idUsuario OR dono IS NULL)")
    List<Ingrediente> findVisiveisPorNome(
            @Param("nome") String nome,
            @Param("idUsuario") Long idUsuario);

    @Query("SELECT i FROM Ingrediente i LEFT JOIN i.dono dono "
            + "WHERE dono.idUsuario = :idUsuario OR dono IS NULL")
    List<Ingrediente> findVisiveisParaUsuario(@Param("idUsuario") Long idUsuario);

    @Query("SELECT i FROM Ingrediente i LEFT JOIN i.dono dono "
            + "WHERE i.categoria.idCategoria = :idCategoria "
            + "AND (dono.idUsuario = :idUsuario OR dono IS NULL)")
    List<Ingrediente> findVisiveisPorCategoria(
            @Param("idCategoria") Long idCategoria,
            @Param("idUsuario") Long idUsuario);
}
