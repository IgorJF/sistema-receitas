package br.ufes.model.usuario.internal;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.ufes.repository.IUsuarioRepository;

@Configuration
public class SegurancaConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CommandLineRunner migrarSenhasExistentes(IUsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            List<Usuario> usuarios = usuarioRepository.findAll();
            int atualizados = 0;

            for (Usuario usuario : usuarios) {
                String senhaAtual = usuario.getSenhaUsuario();
                if (senhaAtual != null && !senhaAtual.startsWith("$2")) {
                    usuario.setSenhaUsuario(passwordEncoder.encode(senhaAtual));
                    atualizados++;
                }
            }

            if (atualizados > 0) {
                usuarioRepository.saveAll(usuarios);
            }

            System.out.println("Senhas criptografadas: " + atualizados);
        };
    }
}