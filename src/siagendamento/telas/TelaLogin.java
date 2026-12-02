package siagendamento.telas;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import siagendamento.dao.UsuarioDAO;
import siagendamento.modelo.Usuario;

/**
 * RF007: entrada no sistema com login e senha. Enter entra e Esc sai.
 */
public class TelaLogin extends JFrame {

    private JTextField campoLogin;
    private JPasswordField campoSenha;

    public TelaLogin() {
        setTitle("Sistema Integrado de Agendamento – Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        montarTela();
        setResizable(false);   // antes do pack(), senão o Windows pode encolher a janela
        pack();
        setLocationRelativeTo(null);
    }

    private void montarTela() {
        JPanel fundo = new JPanel(new BorderLayout(0, 10));
        fundo.setBackground(Estilo.AZUL_CLARO);
        fundo.setBorder(BorderFactory.createEmptyBorder(25, 35, 20, 35));

        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setOpaque(false);
        cabecalho.add(Estilo.titulo("Sistema Integrado de Agendamento"), BorderLayout.NORTH);
        cabecalho.add(Estilo.informacao("Acesso dos funcionários da unidade"), BorderLayout.SOUTH);
        fundo.add(cabecalho, BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setOpaque(false);
        campoLogin = Estilo.campo(20);
        campoSenha = Estilo.campoSenha(20);
        Estilo.grade(formulario, Estilo.rotulo("Login:", 'L', campoLogin), 0, 0, 1, false);
        Estilo.grade(formulario, campoLogin, 1, 0, 1, true);
        Estilo.grade(formulario, Estilo.rotulo("Senha:", 'S', campoSenha), 0, 1, 1, false);
        Estilo.grade(formulario, campoSenha, 1, 1, 1, true);

        JButton botaoEntrar = Estilo.botao("Entrar", KeyEvent.VK_E, true);
        JButton botaoSair = Estilo.botao("Sair", KeyEvent.VK_R, false);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        botoes.setOpaque(false);
        botoes.add(botaoEntrar);
        botoes.add(new JLabel("   "));
        botoes.add(botaoSair);
        Estilo.grade(formulario, botoes, 1, 2, 1, false);
        fundo.add(formulario, BorderLayout.CENTER);
        fundo.add(Estilo.informacao("Enter = Entrar     Esc = Sair     Tab = próximo campo"), BorderLayout.SOUTH);
        setContentPane(fundo);

        botaoEntrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                entrar();
            }
        });
        botaoSair.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        getRootPane().setDefaultButton(botaoEntrar);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "sair");
        getRootPane().getActionMap().put("sair", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
    }

    private void entrar() {
        String login = campoLogin.getText().trim();
        String senha = new String(campoSenha.getPassword());
        if (login.isEmpty() || senha.isEmpty()) {
            Estilo.erro(this, "Preencha o login e a senha.");
            campoLogin.requestFocus();
            return;
        }
        Usuario usuario = new UsuarioDAO().autenticar(login, senha);
        if (usuario == null) {
            Estilo.erro(this, "Login ou senha incorretos. Confira e tente de novo.");
            campoSenha.setText("");
            campoSenha.requestFocus();
            return;
        }
        new TelaMenu(usuario).setVisible(true);
        dispose();
    }
}
