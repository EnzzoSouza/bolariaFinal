package br.unifei.bolaria.model;

public class Usuario {

    private Long id;
    private String nome;
    private String senhaHash;
    private Perfil perfil;

    public Usuario() {
    }

    public Usuario(Long id, String nome, String senhaHash, Perfil perfil) {
        this.id = id;
        this.nome = nome;
        this.senhaHash = senhaHash;
        this.perfil = perfil;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }
    public Perfil getPerfil() { return perfil; }
    public void setPerfil(Perfil perfil) { this.perfil = perfil; }

    public boolean isAdministrador() {
        return perfil == Perfil.ADMINISTRADOR;
    }
}
