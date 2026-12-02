package siagendamento.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import siagendamento.modelo.Agendamento;
import siagendamento.modelo.Cidadao;
import siagendamento.modelo.Servico;
import siagendamento.modelo.Subservico;

/**
 * Acesso aos agendamentos (tabela agendamento).
 */
public class AgendamentoDAO {

    /**
     * RF003/RF004 + RNF002: confere o horário, gera a senha e grava, tudo numa transação.
     * Se outro computador ocupar o horário no meio do caminho, nada é gravado.
     */
    public boolean inserir(Agendamento agendamento) {
        Connection conexao = null;
        try {
            conexao = ConexaoFactory.conectar();
            conexao.setAutoCommit(false);

            if (horarioOcupado(conexao, agendamento.getSubservico().getIdSubservico(), agendamento.getDataHora())) {
                conexao.rollback();
                return false;
            }
            int numero = contarPorServico(conexao, agendamento.getSubservico().getServico().getIdServico()) + 1;
            agendamento.gerarSenha(numero);

            PreparedStatement sql = conexao.prepareStatement(
                    "INSERT INTO agendamento (id_cidadao, id_subservico, data_hora, senha_gerada, status) VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            sql.setInt(1, agendamento.getCidadao().getIdCidadao());
            sql.setInt(2, agendamento.getSubservico().getIdSubservico());
            sql.setTimestamp(3, Timestamp.valueOf(agendamento.getDataHora()));
            sql.setString(4, agendamento.getSenhaGerada());
            sql.setString(5, agendamento.getStatus());
            sql.executeUpdate();
            ResultSet chave = sql.getGeneratedKeys();
            if (chave.next()) {
                agendamento.setIdAgendamento(chave.getInt(1));
            }
            conexao.commit();
            return true;
        } catch (SQLException erro) {
            try {
                if (conexao != null) {
                    conexao.rollback();
                }
            } catch (SQLException erroRollback) {
                System.out.println("Erro no rollback: " + erroRollback.getMessage());
            }
            ConexaoFactory.mostrarErro("gravar o agendamento", erro);
            return false;
        } finally {
            ConexaoFactory.fechar(conexao);
        }
    }

    /**
     * RN03: o horário está ocupado se já existe agendamento não cancelado no mesmo subserviço.
     */
    public boolean horarioOcupado(int idSubservico, LocalDateTime dataHora) {
        Connection conexao = null;
        try {
            conexao = ConexaoFactory.conectar();
            return horarioOcupado(conexao, idSubservico, dataHora);
        } catch (SQLException erro) {
            ConexaoFactory.mostrarErro("verificar o horário", erro);
            return true;
        } finally {
            ConexaoFactory.fechar(conexao);
        }
    }

    private boolean horarioOcupado(Connection conexao, int idSubservico, LocalDateTime dataHora) throws SQLException {
        PreparedStatement sql = conexao.prepareStatement(
                "SELECT COUNT(*) FROM agendamento WHERE id_subservico = ? AND data_hora = ? AND status <> 'cancelado'");
        sql.setInt(1, idSubservico);
        sql.setTimestamp(2, Timestamp.valueOf(dataHora));
        ResultSet resultado = sql.executeQuery();
        resultado.next();
        return resultado.getInt(1) > 0;
    }

    /**
     * RF005: agendamentos de uma data, em ordem de horário. idServico 0 traz todos os serviços.
     */
    public ArrayList<Agendamento> listarPorData(LocalDate data, int idServico) {
        ArrayList<Agendamento> lista = new ArrayList<>();
        Connection conexao = null;
        try {
            conexao = ConexaoFactory.conectar();
            PreparedStatement sql = conexao.prepareStatement(
                    "SELECT a.id_agendamento, a.data_hora, a.senha_gerada, a.status, "
                    + "c.id_cidadao, c.cpf, c.nome_completo, c.data_nascimento, "
                    + "sub.id_subservico, sub.nome AS nome_subservico, sub.tempo_estimado, "
                    + "s.id_servico, s.nome AS nome_servico, s.descricao "
                    + "FROM agendamento a "
                    + "JOIN cidadao c ON c.id_cidadao = a.id_cidadao "
                    + "JOIN subservico sub ON sub.id_subservico = a.id_subservico "
                    + "JOIN servico s ON s.id_servico = sub.id_servico "
                    + "WHERE DATE(a.data_hora) = ? AND (? = 0 OR s.id_servico = ?) "
                    + "ORDER BY a.data_hora");
            sql.setDate(1, Date.valueOf(data));
            sql.setInt(2, idServico);
            sql.setInt(3, idServico);
            ResultSet r = sql.executeQuery();
            while (r.next()) {
                Servico servico = new Servico(r.getInt("id_servico"), r.getString("nome_servico"), r.getString("descricao"));
                Subservico sub = new Subservico(r.getInt("id_subservico"), servico, r.getString("nome_subservico"),
                        r.getInt("tempo_estimado"));
                Cidadao cidadao = new Cidadao(r.getInt("id_cidadao"), r.getString("cpf"), r.getString("nome_completo"),
                        r.getDate("data_nascimento").toLocalDate(), null);
                Agendamento a = new Agendamento(cidadao, sub, r.getTimestamp("data_hora").toLocalDateTime());
                a.setIdAgendamento(r.getInt("id_agendamento"));
                a.setSenhaGerada(r.getString("senha_gerada"));
                a.setStatus(r.getString("status"));
                lista.add(a);
            }
        } catch (SQLException erro) {
            ConexaoFactory.mostrarErro("listar a fila do dia", erro);
        } finally {
            ConexaoFactory.fechar(conexao);
        }
        return lista;
    }

    public boolean atualizarStatus(int idAgendamento, String status) {
        Connection conexao = null;
        try {
            conexao = ConexaoFactory.conectar();
            PreparedStatement sql = conexao.prepareStatement("UPDATE agendamento SET status = ? WHERE id_agendamento = ?");
            sql.setString(1, status);
            sql.setInt(2, idAgendamento);
            return sql.executeUpdate() > 0;
        } catch (SQLException erro) {
            ConexaoFactory.mostrarErro("mudar o status", erro);
            return false;
        } finally {
            ConexaoFactory.fechar(conexao);
        }
    }

    private int contarPorServico(Connection conexao, int idServico) throws SQLException {
        PreparedStatement sql = conexao.prepareStatement(
                "SELECT COUNT(*) FROM agendamento a JOIN subservico sub ON sub.id_subservico = a.id_subservico "
                + "WHERE sub.id_servico = ?");
        sql.setInt(1, idServico);
        ResultSet resultado = sql.executeQuery();
        resultado.next();
        return resultado.getInt(1);
    }

    /**
     * Para a barra de resumo do menu: total do dia ou só os de um status ("" = todos).
     */
    public int contarDoDia(LocalDate data, String status) {
        Connection conexao = null;
        try {
            conexao = ConexaoFactory.conectar();
            PreparedStatement sql = conexao.prepareStatement(
                    "SELECT COUNT(*) FROM agendamento WHERE DATE(data_hora) = ? AND (? = '' OR status = ?)");
            sql.setDate(1, Date.valueOf(data));
            sql.setString(2, status);
            sql.setString(3, status);
            ResultSet resultado = sql.executeQuery();
            resultado.next();
            return resultado.getInt(1);
        } catch (SQLException erro) {
            ConexaoFactory.mostrarErro("contar os agendamentos do dia", erro);
            return 0;
        } finally {
            ConexaoFactory.fechar(conexao);
        }
    }
}
