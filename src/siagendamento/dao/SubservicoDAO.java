package siagendamento.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import siagendamento.modelo.Servico;
import siagendamento.modelo.Subservico;

/**
 * Acesso aos subserviços (tabela subservico).
 */
public class SubservicoDAO {

    /**
     * RF002: só os subserviços do serviço escolhido.
     */
    public ArrayList<Subservico> listarPorServico(int idServico) {
        ArrayList<Subservico> lista = new ArrayList<>();
        Connection conexao = null;
        try {
            conexao = ConexaoFactory.conectar();
            PreparedStatement sql = conexao.prepareStatement(
                    "SELECT sub.id_subservico, sub.nome, sub.tempo_estimado, s.id_servico, s.nome AS nome_servico, s.descricao "
                    + "FROM subservico sub JOIN servico s ON s.id_servico = sub.id_servico "
                    + "WHERE sub.id_servico = ? ORDER BY sub.id_subservico");
            sql.setInt(1, idServico);
            ResultSet resultado = sql.executeQuery();
            while (resultado.next()) {
                Servico servico = new Servico(resultado.getInt("id_servico"), resultado.getString("nome_servico"),
                        resultado.getString("descricao"));
                lista.add(new Subservico(resultado.getInt("id_subservico"), servico, resultado.getString("nome"),
                        resultado.getInt("tempo_estimado")));
            }
        } catch (SQLException erro) {
            ConexaoFactory.mostrarErro("listar os subserviços", erro);
        } finally {
            ConexaoFactory.fechar(conexao);
        }
        return lista;
    }

    public boolean inserir(Subservico subservico) {
        Connection conexao = null;
        try {
            conexao = ConexaoFactory.conectar();
            PreparedStatement sql = conexao.prepareStatement(
                    "INSERT INTO subservico (id_servico, nome, tempo_estimado) VALUES (?, ?, ?)", Statement.RETURN_GENERATED_KEYS);
            sql.setInt(1, subservico.getServico().getIdServico());
            sql.setString(2, subservico.getNome());
            sql.setInt(3, subservico.getTempoEstimado());
            sql.executeUpdate();
            ResultSet chave = sql.getGeneratedKeys();
            if (chave.next()) {
                subservico.setIdSubservico(chave.getInt(1));
            }
            return true;
        } catch (SQLException erro) {
            ConexaoFactory.mostrarErro("cadastrar o subserviço", erro);
            return false;
        } finally {
            ConexaoFactory.fechar(conexao);
        }
    }

    public boolean atualizar(Subservico subservico) {
        Connection conexao = null;
        try {
            conexao = ConexaoFactory.conectar();
            PreparedStatement sql = conexao.prepareStatement(
                    "UPDATE subservico SET nome = ?, tempo_estimado = ? WHERE id_subservico = ?");
            sql.setString(1, subservico.getNome());
            sql.setInt(2, subservico.getTempoEstimado());
            sql.setInt(3, subservico.getIdSubservico());
            return sql.executeUpdate() > 0;
        } catch (SQLException erro) {
            ConexaoFactory.mostrarErro("alterar o subserviço", erro);
            return false;
        } finally {
            ConexaoFactory.fechar(conexao);
        }
    }

    public boolean excluir(int idSubservico) {
        Connection conexao = null;
        try {
            conexao = ConexaoFactory.conectar();
            PreparedStatement sql = conexao.prepareStatement("DELETE FROM subservico WHERE id_subservico = ?");
            sql.setInt(1, idSubservico);
            return sql.executeUpdate() > 0;
        } catch (SQLException erro) {
            ConexaoFactory.mostrarErro("excluir o subserviço", erro);
            return false;
        } finally {
            ConexaoFactory.fechar(conexao);
        }
    }

    /**
     * Um subserviço que já tem agendamentos não pode ser excluído.
     */
    public boolean temAgendamentos(int idSubservico) {
        Connection conexao = null;
        try {
            conexao = ConexaoFactory.conectar();
            PreparedStatement sql = conexao.prepareStatement("SELECT COUNT(*) FROM agendamento WHERE id_subservico = ?");
            sql.setInt(1, idSubservico);
            ResultSet resultado = sql.executeQuery();
            resultado.next();
            return resultado.getInt(1) > 0;
        } catch (SQLException erro) {
            ConexaoFactory.mostrarErro("verificar os agendamentos", erro);
            return true;
        } finally {
            ConexaoFactory.fechar(conexao);
        }
    }
}
