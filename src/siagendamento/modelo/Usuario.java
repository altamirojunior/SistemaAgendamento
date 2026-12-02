package siagendamento.modelo;

/**
 * Funcionário que usa o sistema na unidade. O perfil define o que ele pode fazer (RNF003):
 * Atendente cadastra cidadãos, agenda e atende a fila; Gerente faz tudo isso
 * e também mantém os serviços e subserviços.
 */
public class Usuario {

    public static final String ATENDENTE = "Atendente";
    public static final String GERENTE = "Gerente";

    private int idUsuario;
    private String nome;
    private String login;
    private String senha;
    private String perfil;

    public Usuario() {
    }

    public Usuario(int idUsuario, String nome, String login, String senha, String perfil) {
        this.idUsuario = idUsuario;
        this.nome = nome;
        this.login = login;
        this.senha = senha;
        this.perfil = perfil;
    }

    public boolean isGerente() {
        return GERENTE.equals(perfil);
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getPerfil() {
        return perfil;
    }

    public void setPerfil(String perfil) {
        this.perfil = perfil;
    }
}
