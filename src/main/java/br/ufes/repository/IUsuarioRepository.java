package br.ufes.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufes.model.Usuario;

public interface IUsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmailUsuario(String emailUsuario);
    boolean existsByEmailUsuario(String emailUsuario);
}