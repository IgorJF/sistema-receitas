package br.ufes.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import br.ufes.model.tag.internal.Tag;

public interface ITagRepository extends JpaRepository<Tag, Long> {
    Optional<Tag> findByNomeTagIgnoreCase(String nomeTag);
}