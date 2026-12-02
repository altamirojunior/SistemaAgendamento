package siagendamento.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import siagendamento.modelo.Servico;

/**
 * Acesso aos serviços (tabela servico).
 */
public class ServicoDAO {

    public ArrayList<Servico> listar() {
        ArrayList<Servico> lista = new ArrayList<>();
        Connection conexao = null;
        try {
            conexao = ConexaoFactory.conectar();
            PreparedStatement sql = conexao.prepareStatement("SELECT id_servico, nome, descricao FROM servico ORDER BY id_servico");
            ResultSet resultado = sql.executeQuery();
            while (resultado.next()) {
                lista.add(new Servico(resultado.getInt("id_servico"), resultado.getString("nome"), resultado.getString("descricao")));
            }
        } catch (SQLException erro) {
            ConexaoFactory.mostrarErro("listar os serviços", erro);
        } finally {
            ConexaoFactory.fechar(conexao);
        }
        return lista;
    }

    public boolean inserir(Servico servico) {
        Connection conexao = null;
        try {
            conexao = ConexaoFactory.conectar();
            PreparedStatement sql = conexao.prepareStatement(
                    "INSERT INTO servico (nome, descricao) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS);
            sql.setString(1, servico.getNome());
            sql.setString(2, servico.getDescricao());
            sql.executeUpdate();
            ResultSet chave = sql.getGeneratedKeys();
            if (chave.next()) {
                servico.setIdServico(chave.getInt(1));
            }
            return true;
        } catch (SQLException erro) {
            ConexaoFactory.mostrarErro("cadastrar o serviço", erro);
            return false;
        } finally {
            ConexaoFactory.fechar(conexao);
        }
    }

    public boolean atualizar(Servico servico) {
        Connection conexao = null;
        try {
            conexao = ConexaoFactory.conectar();
            PreparedStatement sql = conexao.prepareStatement("UPDATE servico SET nome = ?, descricao = ? WHERE id_servico = ?");
            sql.setString(1, servico.getNome());
            sql.setString(2, servico.getDescricao());
            sql.setInt(3, servico.getIdServico());
            return sql.executeUpdate() > 0;
        } catch (SQLException erro) {
            ConexaoFactory.mostrarErro("alterar o serviço", erro);
            return false;
        } finally {
            ConexaoFactory.fechar(conexao);
        }
    }

    public boolean excluir(int idServico) {
        Connection conexao = null;
        try {
            conexao = ConexaoFactory.conectar();
            PreparedStatement sql = conexao.prepareStatement("DELETE FROM servico WHERE id_servico = ?");
            sql.setInt(1, idServico);
            return sql.executeUpdate() > 0;
        } catch (SQLException erro) {
            ConexaoFactory.mostrarErro("excluir o serviço", erro);
            return false;
        } finally {
            ConexaoFactory.fechar(conexao);
        }
    }

    /**
     * Um serviço com subserviços não pode ser excluído (chave estrangeira).
     */
    public boolean temSubservicos(int idServico) {
        Connection conexao = null;
        try {
            conexao = ConexaoFactory.conectar();
            PreparedStatement sql = conexao.prepareStatement("SELECT COUNT(*) FROM subservico WHERE id_servico = ?");
            sql.setInt(1, idServico);
            ResultSet resultado = sql.executeQuery();
            resultado.next();
            return resultado.getInt(1) > 0;
        } catch (SQLException erro) {
            ConexaoFactory.mostrarErro("verificar os subserviços", erro);
            return true;    // na dúvida, não deixa excluir
        } finally {
            ConexaoFactory.fechar(conexao);
        }
    }
}
