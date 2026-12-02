package siagendamento.dao;

import siagendamento.modelo.Usuario;

/**
 * Acesso aos usuários do sistema (login).
 */
public class UsuarioDAO {

    /**
     * RF007: devolve o usuário se login e senha conferem, ou null.
     */
    public Usuario autenticar(String login, String senha) {
        for (Usuario u : BancoSimulado.usuarios) {
            if (u.getLogin().equals(login) && u.getSenha().equals(senha)) {
                return u;
            }
        }
        return null;
    }
}
