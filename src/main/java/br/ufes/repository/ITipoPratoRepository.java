package br.ufes.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.ufes.model.tipoprato.internal.TipoPrato;

public interface ITipoPratoRepository extends JpaRepository<TipoPrato, Long> {
    List<TipoPrato> findAllByOrderByNomeTipoPratoAsc();

    @Query("SELECT t FROM TipoPrato t LEFT JOIN t.dono dono "
            + "WHERE dono.idUsuario = :idUsuario OR dono IS NULL "
            + "ORDER BY t.nomeTipoPrato")
    List<TipoPrato> findVisiveisParaUsuario(@Param("idUsuario") Long idUsuario);

    @Query("SELECT t FROM TipoPrato t LEFT JOIN t.dono dono "
            + "WHERE LOWER(t.nomeTipoPrato) = LOWER(:nome) "
            + "AND (dono.idUsuario = :idUsuario OR dono IS NULL)")
    List<TipoPrato> findVisiveisPorNome(
            @Param("nome") String nome,
            @Param("idUsuario") Long idUsuario);
}
