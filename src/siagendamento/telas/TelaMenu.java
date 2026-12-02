package siagendamento.telas;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import siagendamento.dao.AgendamentoDAO;
import siagendamento.modelo.Agendamento;
import siagendamento.modelo.Usuario;

/**
 * Menu principal: libera as telas de acordo com o perfil do usuário (RNF003 / RN07).
 */
public class TelaMenu extends JFrame {

    private final Usuario usuario;
    private JLabel resumoDoDia;

    public TelaMenu(Usuario usuario) {
        this.usuario = usuario;
        setTitle("Sistema Integrado de Agendamento");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        montarTela();
        atualizarResumo();
        setSize(960, 620);
        setLocationRelativeTo(null);
    }

    private void montarTela() {
        JPanel fundo = new JPanel(new BorderLayout());
        fundo.setBackground(Estilo.AZUL_CLARO);

        // barra superior com o usuário logado
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Estilo.BRANCO);
        barra.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        JLabel quem = new JLabel("Usuário: " + usuario.getNome() + "  (" + usuario.getPerfil() + ")");
        quem.setFont(Estilo.NEGRITO);
        barra.add(quem, BorderLayout.WEST);
        JButton botaoSair = Estilo.botao("Sair", KeyEvent.VK_S, false);
        barra.add(botaoSair, BorderLayout.EAST);
        fundo.add(barra, BorderLayout.NORTH);

        // centro com os 4 botões grandes
        JPanel centro = new JPanel(new BorderLayout(0, 20));
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));
        centro.add(Estilo.titulo("O que você quer fazer?"), BorderLayout.NORTH);
        JPanel grade = new JPanel(new GridLayout(2, 2, 30, 25));
        grade.setOpaque(false);
        JButton botaoAgendar = botaoGrande("Novo agendamento  (F2)", "Marcar atendimento e emitir senha", true);
        JButton botaoFila = botaoGrande("Fila do dia  (F3)", "Confirmar, concluir ou cancelar", false);
        JButton botaoCidadaos = botaoGrande("Cidadãos  (F4)", "Cadastrar e pesquisar cidadãos", false);
        JButton botaoServicos = botaoGrande("Serviços e subserviços  (F5)", "Somente para o perfil Gerente", false);
        grade.add(botaoAgendar);
        grade.add(botaoFila);
        grade.add(botaoCidadaos);
        grade.add(botaoServicos);
        centro.add(grade, BorderLayout.CENTER);
        fundo.add(centro, BorderLayout.CENTER);

        // barra inferior com o resumo do dia
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBackground(Estilo.BRANCO);
        rodape.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        resumoDoDia = new JLabel();
        resumoDoDia.setFont(Estilo.NORMAL);
        rodape.add(resumoDoDia, BorderLayout.WEST);
        fundo.add(rodape, BorderLayout.SOUTH);
        setContentPane(fundo);

        // RN07: só o Gerente mantém serviços e subserviços
        if (!usuario.isGerente()) {
            botaoServicos.setEnabled(false);
        }

        ligar(botaoAgendar, "F2", KeyEvent.VK_F2);
        ligar(botaoFila, "F3", KeyEvent.VK_F3);
        ligar(botaoCidadaos, "F4", KeyEvent.VK_F4);
        if (usuario.isGerente()) {
            ligar(botaoServicos, "F5", KeyEvent.VK_F5);
        }
        botaoSair.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (Estilo.confirmar(TelaMenu.this, "Deseja sair do sistema?")) {
                    new TelaLogin().setVisible(true);
                    dispose();
                }
            }
        });
    }

    private JButton botaoGrande(String texto, String descricao, boolean principal) {
        JButton botao = Estilo.botao("<html><center>" + texto + "<br><span style='font-size:11px'>" + descricao
                + "</span></center></html>", 0, principal);
        botao.setFont(new Font("Segoe UI", principal ? Font.BOLD : Font.PLAIN, 20));
        botao.setToolTipText(descricao);
        botao.getAccessibleContext().setAccessibleName(texto + ". " + descricao);
        return botao;
    }

    /**
     * Liga o botão e a tecla de função à abertura da tela correspondente.
     */
    private void ligar(JButton botao, String nomeTecla, int tecla) {
        final String acao = nomeTecla;
        AbstractAction abrir = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirTela(acao);
            }
        };
        botao.addActionListener(abrir);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tecla, 0), acao);
        getRootPane().getActionMap().put(acao, abrir);
    }

    private void abrirTela(String tecla) {
        JDialog tela;
        if (tecla.equals("F2")) {
            tela = new TelaAgendamento(this);
        } else if (tecla.equals("F3")) {
            tela = new TelaFila(this);
        } else if (tecla.equals("F4")) {
            tela = new TelaCidadaos(this);
        } else {
            tela = new TelaServicos(this);
        }
        tela.setVisible(true);      // as telas são modais: o código segue quando ela fecha
        atualizarResumo();
    }

    private void atualizarResumo() {
        LocalDate hoje = LocalDate.now();
        AgendamentoDAO dao = new AgendamentoDAO();
        resumoDoDia.setText("Hoje: " + hoje.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                + "      Agendamentos do dia: " + dao.contarDoDia(hoje, "")
                + "      Pendentes: " + dao.contarDoDia(hoje, Agendamento.PENDENTE));
    }
}
