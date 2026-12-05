package br.ufes.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.ufes.model.unidademedida.internal.UnidadeMedida;

public interface IUnidadeMedidaRepository extends JpaRepository<UnidadeMedida, Long> {
    List<UnidadeMedida> findAllByOrderByNomeUnidadeAsc();

    @Query("SELECT u FROM UnidadeMedida u LEFT JOIN u.dono dono "
            + "WHERE dono.idUsuario = :idUsuario OR dono IS NULL "
            + "ORDER BY u.nomeUnidade")
    List<UnidadeMedida> findVisiveisParaUsuario(@Param("idUsuario") Long idUsuario);

    @Query("SELECT u FROM UnidadeMedida u LEFT JOIN u.dono dono "
            + "WHERE LOWER(u.siglaUnidade) = LOWER(:sigla) "
            + "AND (dono.idUsuario = :idUsuario OR dono IS NULL)")
    List<UnidadeMedida> findVisiveisPorSigla(
            @Param("sigla") String sigla,
            @Param("idUsuario") Long idUsuario);

    @Query("SELECT u FROM UnidadeMedida u LEFT JOIN u.dono dono "
            + "WHERE LOWER(u.nomeUnidade) = LOWER(:nome) "
            + "AND (dono.idUsuario = :idUsuario OR dono IS NULL)")
    List<UnidadeMedida> findVisiveisPorNome(
            @Param("nome") String nome,
            @Param("idUsuario") Long idUsuario);
}
