package siagendamento.dao;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import javax.swing.JOptionPane;

/**
 * Abre a conexão JDBC com o banco si_agendamento no MySQL.
 * Usuário e senha do MySQL ficam no arquivo db.properties (na pasta do projeto), que não vai para o GitHub.
 */
public class ConexaoFactory {

    private static final String URL = "jdbc:mysql://localhost:3306/si_agendamento"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo";

    public static Connection conectar() throws SQLException {
        String usuario = "root";
        String senha = "";
        try {
            Properties config = new Properties();
            FileInputStream arquivo = new FileInputStream("db.properties");
            config.load(arquivo);
            arquivo.close();
            usuario = config.getProperty("usuario", usuario);
            senha = config.getProperty("senha", senha);
        } catch (IOException erro) {
            // sem o arquivo, tenta root sem senha
        }
        return DriverManager.getConnection(URL, usuario, senha);
    }

    public static void fechar(Connection conexao) {
        if (conexao != null) {
            try {
                conexao.close();
            } catch (SQLException erro) {
                System.out.println("Erro ao fechar a conexão: " + erro.getMessage());
            }
        }
    }

    /**
     * Mostra o erro do banco para o usuário e registra no console para quem for corrigir.
     */
    public static void mostrarErro(String acao, SQLException erro) {
        System.out.println("Erro ao " + acao + ": " + erro.getMessage());
        JOptionPane.showMessageDialog(null, "Erro no banco de dados ao " + acao + ".\n" + erro.getMessage()
                + "\n\nConfira se o MySQL está ligado e se o arquivo db.properties está correto.",
                "Erro no banco de dados", JOptionPane.ERROR_MESSAGE);
    }
}
