package br.ufes.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.ufes.model.tag.internal.Tag;

public interface ITagRepository extends JpaRepository<Tag, Long> {
    List<Tag> findAllByOrderByNomeTagAsc();

    @Query("SELECT t FROM Tag t LEFT JOIN t.dono dono "
            + "WHERE dono.idUsuario = :idUsuario OR dono IS NULL "
            + "ORDER BY t.nomeTag")
    List<Tag> findVisiveisParaUsuario(@Param("idUsuario") Long idUsuario);

    @Query("SELECT t FROM Tag t LEFT JOIN t.dono dono "
            + "WHERE LOWER(t.nomeTag) = LOWER(:nome) "
            + "AND (dono.idUsuario = :idUsuario OR dono IS NULL)")
    List<Tag> findVisiveisPorNome(
            @Param("nome") String nome,
            @Param("idUsuario") Long idUsuario);
}
