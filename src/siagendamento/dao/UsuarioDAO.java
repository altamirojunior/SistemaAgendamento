package siagendamento.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import siagendamento.modelo.Usuario;
import siagendamento.util.SenhaUtil;

/**
 * Acesso aos usuários do sistema (login).
 */
public class UsuarioDAO {

    /**
     * RF007: devolve o usuário se login e senha conferem, ou null.
     * A senha digitada vira hash SHA-256 e é comparada com o hash guardado (RNF003).
     */
    public Usuario autenticar(String login, String senha) {
        Connection conexao = null;
        try {
            conexao = ConexaoFactory.conectar();
            PreparedStatement sql = conexao.prepareStatement(
                    "SELECT id_usuario, nome, login, senha_hash, perfil FROM usuario WHERE login = ? AND senha_hash = ?");
            sql.setString(1, login);
            sql.setString(2, SenhaUtil.gerarHash(senha));
            ResultSet resultado = sql.executeQuery();
            if (resultado.next()) {
                return new Usuario(resultado.getInt("id_usuario"), resultado.getString("nome"), resultado.getString("login"),
                        resultado.getString("senha_hash"), resultado.getString("perfil"));
            }
        } catch (SQLException erro) {
            ConexaoFactory.mostrarErro("entrar no sistema", erro);
        } finally {
            ConexaoFactory.fechar(conexao);
        }
        return null;
    }
}
