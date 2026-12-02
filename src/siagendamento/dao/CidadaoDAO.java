package siagendamento.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import siagendamento.modelo.Cidadao;

/**
 * Acesso aos cidadãos (tabela cidadao), já trazendo o responsável pelo autorrelacionamento.
 */
public class CidadaoDAO {

    // LEFT JOIN da tabela com ela mesma: r é o responsável (pode não existir)
    private static final String SELECT_COM_RESPONSAVEL =
            "SELECT c.id_cidadao, c.cpf, c.nome_completo, c.data_nascimento, "
            + "r.id_cidadao AS r_id, r.cpf AS r_cpf, r.nome_completo AS r_nome, r.data_nascimento AS r_nascimento "
            + "FROM cidadao c LEFT JOIN cidadao r ON r.id_cidadao = c.id_responsavel ";

    private Cidadao montar(ResultSet resultado) throws SQLException {
        Cidadao responsavel = null;
        if (resultado.getObject("r_id") != null) {
            responsavel = new Cidadao(resultado.getInt("r_id"), resultado.getString("r_cpf"), resultado.getString("r_nome"),
                    resultado.getDate("r_nascimento").toLocalDate(), null);
        }
        return new Cidadao(resultado.getInt("id_cidadao"), resultado.getString("cpf"), resultado.getString("nome_completo"),
                resultado.getDate("data_nascimento").toLocalDate(), responsavel);
    }

    /**
     * Pesquisa por parte do nome ou do CPF. Texto vazio traz todos.
     */
    public ArrayList<Cidadao> pesquisar(String texto) {
        ArrayList<Cidadao> lista = new ArrayList<>();
        String numeros = texto.replaceAll("\\D", "");   // CPF digitado com ou sem ponto e traço
        Connection conexao = null;
        try {
            conexao = ConexaoFactory.conectar();
            PreparedStatement sql = conexao.prepareStatement(SELECT_COM_RESPONSAVEL
                    + "WHERE c.nome_completo LIKE ? OR (? <> '' AND c.cpf LIKE ?) ORDER BY c.id_cidadao");
            sql.setString(1, "%" + texto.trim() + "%");
            sql.setString(2, numeros);
            sql.setString(3, "%" + numeros + "%");
            ResultSet resultado = sql.executeQuery();
            while (resultado.next()) {
                lista.add(montar(resultado));
            }
        } catch (SQLException erro) {
            ConexaoFactory.mostrarErro("pesquisar os cidadãos", erro);
        } finally {
            ConexaoFactory.fechar(conexao);
        }
        return lista;
    }

    public Cidadao buscarPorCpf(String cpf) {
        Connection conexao = null;
        try {
            conexao = ConexaoFactory.conectar();
            PreparedStatement sql = conexao.prepareStatement(SELECT_COM_RESPONSAVEL + "WHERE c.cpf = ?");
            sql.setString(1, cpf);
            ResultSet resultado = sql.executeQuery();
            if (resultado.next()) {
                return montar(resultado);
            }
        } catch (SQLException erro) {
            ConexaoFactory.mostrarErro("buscar o cidadão", erro);
        } finally {
            ConexaoFactory.fechar(conexao);
        }
        return null;
    }

    private void preencher(PreparedStatement sql, Cidadao cidadao) throws SQLException {
        sql.setString(1, cidadao.getCpf());
        sql.setString(2, cidadao.getNomeCompleto());
        sql.setDate(3, Date.valueOf(cidadao.getDataNascimento()));
        if (cidadao.getResponsavel() == null) {
            sql.setNull(4, Types.INTEGER);
        } else {
            sql.setInt(4, cidadao.getResponsavel().getIdCidadao());
        }
    }

    public boolean inserir(Cidadao cidadao) {
        Connection conexao = null;
        try {
            conexao = ConexaoFactory.conectar();
            PreparedStatement sql = conexao.prepareStatement(
                    "INSERT INTO cidadao (cpf, nome_completo, data_nascimento, id_responsavel) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            preencher(sql, cidadao);
            sql.executeUpdate();
            ResultSet chave = sql.getGeneratedKeys();
            if (chave.next()) {
                cidadao.setIdCidadao(chave.getInt(1));
            }
            return true;
        } catch (SQLException erro) {
            ConexaoFactory.mostrarErro("cadastrar o cidadão", erro);
            return false;
        } finally {
            ConexaoFactory.fechar(conexao);
        }
    }

    public boolean atualizar(Cidadao cidadao) {
        Connection conexao = null;
        try {
            conexao = ConexaoFactory.conectar();
            PreparedStatement sql = conexao.prepareStatement(
                    "UPDATE cidadao SET cpf = ?, nome_completo = ?, data_nascimento = ?, id_responsavel = ? WHERE id_cidadao = ?");
            preencher(sql, cidadao);
            sql.setInt(5, cidadao.getIdCidadao());
            return sql.executeUpdate() > 0;
        } catch (SQLException erro) {
            ConexaoFactory.mostrarErro("alterar o cidadão", erro);
            return false;
        } finally {
            ConexaoFactory.fechar(conexao);
        }
    }

    public boolean excluir(int idCidadao) {
        Connection conexao = null;
        try {
            conexao = ConexaoFactory.conectar();
            PreparedStatement sql = conexao.prepareStatement("DELETE FROM cidadao WHERE id_cidadao = ?");
            sql.setInt(1, idCidadao);
            return sql.executeUpdate() > 0;
        } catch (SQLException erro) {
            ConexaoFactory.mostrarErro("excluir o cidadão", erro);
            return false;
        } finally {
            ConexaoFactory.fechar(conexao);
        }
    }

    /**
     * Não pode excluir quem tem agendamentos ou é responsável por um menor.
     */
    public boolean temVinculos(int idCidadao) {
        Connection conexao = null;
        try {
            conexao = ConexaoFactory.conectar();
            PreparedStatement sql = conexao.prepareStatement(
                    "SELECT (SELECT COUNT(*) FROM agendamento WHERE id_cidadao = ?) "
                    + "+ (SELECT COUNT(*) FROM cidadao WHERE id_responsavel = ?)");
            sql.setInt(1, idCidadao);
            sql.setInt(2, idCidadao);
            ResultSet resultado = sql.executeQuery();
            resultado.next();
            return resultado.getInt(1) > 0;
        } catch (SQLException erro) {
            ConexaoFactory.mostrarErro("verificar os vínculos do cidadão", erro);
            return true;
        } finally {
            ConexaoFactory.fechar(conexao);
        }
    }
}
