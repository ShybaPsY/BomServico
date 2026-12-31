package bomservico.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "usuario")
public class Usuario {
    @Id
    @Column(name = "usu_login")
    private String login;
    @Column(name = "usu_senha")
    private String senha;
    @Enumerated(EnumType.STRING)
    @Column(name = "usu_papel")
    private Papel papel;
    @Column(name = "usu_nome")
    private String nome;
    @Column(name = "usu_email")
    private String email;
    @Column(name = "usu_telefone")
    private String telefone;
    @Column(name = "usu_bairro")
    private String bairro;

    protected Usuario() {
    }

    public Usuario(String login, String senha, Papel papel) {
        this.login = login;
        this.senha = senha;
        this.papel = papel;
    }

    public void setDados(String nome, String email, String telefone, String bairro) {
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.bairro = bairro;
    }

    public String getLogin() { return login; }
    public String getSenha() { return senha; }
    public Papel getPapel() { return papel; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getTelefone() { return telefone; }
    public String getBairro() { return bairro; }
}
