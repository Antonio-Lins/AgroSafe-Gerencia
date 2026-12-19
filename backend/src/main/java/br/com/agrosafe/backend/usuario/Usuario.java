package br.com.agrosafe.backend.usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Usuário do sistema (seção 9.1 do documento do projeto).
 * A senha nunca é guardada em texto puro: só o hash BCrypt (RNF03).
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "senha_hash", nullable = false, length = 100)
    private String senhaHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Perfil perfil;

    @Column(nullable = false)
    private boolean ativo = true;

    @Column(name = "versao_autenticacao", nullable = false)
    private long versaoAutenticacao = 0L;

    protected Usuario() {
        // exigido pelo JPA
    }

    public Usuario(String nome, String email, String senhaHash, Perfil perfil) {
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
        this.perfil = perfil;
    }

    public void desativar() {
        if (!ativo) {
            return;
        }

        this.ativo = false;
        invalidarAutenticacao();
    }

    /**
     * Atualiza os dados cadastrais (US-30). Se o e-mail ou o perfil mudam,
     * as sessões abertas deixam de valer e o usuário precisa entrar de novo.
     */
    public void atualizar(String nome, String email, Perfil perfil) {
        boolean acessoMudou = !this.email.equals(email) || this.perfil != perfil;

        this.nome = nome;
        this.email = email;
        this.perfil = perfil;

        if (acessoMudou) {
            invalidarAutenticacao();
        }
    }

    public void invalidarAutenticacao() {
        this.versaoAutenticacao++;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public long getVersaoAutenticacao() {
        return versaoAutenticacao;
    }
}