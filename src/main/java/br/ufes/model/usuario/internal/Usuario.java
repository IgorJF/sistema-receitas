package br.ufes.model.usuario.internal;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuario")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idUsuario")
    private Long idUsuario;

    @Column(name = "nomeUsuario", length = 120, nullable = false)
    private String nomeUsuario;

    @Column(name = "emailUsuario", length = 180, nullable = false, unique = true)
    private String emailUsuario;

    @Column(name = "senhaUsuario", length = 255, nullable = false)
    private String senhaUsuario;

    @Column(name = "dtCadastro", nullable = false, updatable = false)
    private LocalDateTime dtCadastro;

    @Column(name = "urlAvatar", length = 255)
    private String urlAvatar;

    public Usuario() {}

    @PrePersist
    protected void onCreate() {
        if (this.dtCadastro == null) {
            this.dtCadastro = LocalDateTime.now();
        }
    }

    public Long getIdUsuario() { 
        return idUsuario; 
    }
    public void setIdUsuario(Long idUsuario) { 
        this.idUsuario = idUsuario; 
    }

    public String getNomeUsuario() { 
        return nomeUsuario; 
    }
    public void setNomeUsuario(String nomeUsuario) { 
        this.nomeUsuario = nomeUsuario; 
    }

    public String getEmailUsuario() { 
        return emailUsuario; 
    }
    public void setEmailUsuario(String emailUsuario) { 
        this.emailUsuario = emailUsuario; 
    }

    public String getSenhaUsuario() { 
        return senhaUsuario; 
    }
    public void setSenhaUsuario(String senhaUsuario) { 
        this.senhaUsuario = senhaUsuario; 
    }

    public LocalDateTime getDtCadastro() { 
        return dtCadastro; 
    }

    public String getUrlAvatar() { 
        return urlAvatar; 
    }
    public void setUrlAvatar(String urlAvatar) { 
        this.urlAvatar = urlAvatar; 
    }
}