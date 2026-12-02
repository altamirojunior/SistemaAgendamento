package siagendamento.telas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import siagendamento.dao.AgendamentoDAO;
import siagendamento.dao.ServicoDAO;
import siagendamento.modelo.Agendamento;
import siagendamento.modelo.Servico;

/**
 * RF005: agendamentos de uma data em ordem de horário, com mudança de status (RN06).
 */
public class TelaFila extends JDialog {

    private final AgendamentoDAO dao = new AgendamentoDAO();
    private ArrayList<Agendamento> fila = new ArrayList<>();

    private JFormattedTextField campoData;
    private JComboBox<Servico> comboServico;
    private DefaultTableModel modelo;
    private JTable tabela;

    public TelaFila(JFrame dono) {
        super(dono, "Fila do dia", true);
        montarTela();
        campoData.setText(LocalDate.now().format(Estilo.FORMATO_DATA));
        atualizar();
        setSize(980, 640);
        setLocationRelativeTo(dono);
        Estilo.fecharComEsc(this);
    }

    private void montarTela() {
        JPanel fundo = new JPanel(new BorderLayout(0, 10));
        fundo.setBackground(Estilo.AZUL_CLARO);
        fundo.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JPanel topo = new JPanel(new GridBagLayout());
        topo.setOpaque(false);
        Estilo.grade(topo, Estilo.titulo("Fila do dia"), 0, 0, 6, false);
        campoData = Estilo.campoMascara("##/##/####", 8);
        JButton botaoHoje = Estilo.botao("Hoje", KeyEvent.VK_J, false);
        comboServico = new JComboBox<>();
        comboServico.setFont(Estilo.NORMAL);
        comboServico.addItem(new Servico(0, "Todos", ""));
        for (Servico s : new ServicoDAO().listar()) {
            comboServico.addItem(s);
        }
        JButton botaoAtualizar = Estilo.botao("Atualizar", KeyEvent.VK_T, false);
        Estilo.grade(topo, Estilo.rotulo("Data:", 'D', campoData), 0, 1, 1, false);
        Estilo.grade(topo, campoData, 1, 1, 1, false);
        Estilo.grade(topo, botaoHoje, 2, 1, 1, false);
        Estilo.grade(topo, Estilo.rotulo("Serviço:", 'e', comboServico), 3, 1, 1, false);
        Estilo.grade(topo, comboServico, 4, 1, 1, true);
        Estilo.grade(topo, botaoAtualizar, 5, 1, 1, false);
        fundo.add(topo, BorderLayout.NORTH);

        modelo = new DefaultTableModel(new Object[]{"Hora", "Senha", "Cidadão", "Serviço / subserviço", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        tabela = new JTable(modelo);
        Estilo.prepararTabela(tabela, "Fila de agendamentos do dia");
        tabela.getColumnModel().getColumn(0).setPreferredWidth(60);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(80);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(200);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(320);
        // status com cor, mas sempre escrito por extenso (não depende só da cor)
        tabela.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean selecionada,
                    boolean foco, int linha, int coluna) {
                Component c = super.getTableCellRendererComponent(t, valor, selecionada, foco, linha, coluna);
                c.setForeground(corDoStatus(String.valueOf(valor)));
                return c;
            }
        });
        JPanel meio = new JPanel(new BorderLayout(0, 6));
        meio.setOpaque(false);
        meio.add(new JScrollPane(tabela), BorderLayout.CENTER);
        meio.add(Estilo.informacao("Pendente → Confirmar → Concluir. Agendamentos concluídos ou cancelados não mudam mais."),
                BorderLayout.SOUTH);
        fundo.add(meio, BorderLayout.CENTER);

        JButton botaoConfirmar = Estilo.botao("Confirmar", KeyEvent.VK_C, true);
        JButton botaoConcluir = Estilo.botao("Concluir", KeyEvent.VK_O, false);
        JButton botaoCancelar = Estilo.botao("Cancelar", KeyEvent.VK_A, false);
        JButton botaoVoltar = Estilo.botao("Voltar", KeyEvent.VK_V, false);
        JPanel botoes = new JPanel(new BorderLayout());
        botoes.setOpaque(false);
        JPanel esquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        esquerda.setOpaque(false);
        esquerda.add(botaoConfirmar);
        esquerda.add(botaoConcluir);
        esquerda.add(botaoCancelar);
        botoes.add(esquerda, BorderLayout.WEST);
        botoes.add(botaoVoltar, BorderLayout.EAST);
        fundo.add(botoes, BorderLayout.SOUTH);
        setContentPane(fundo);

        ActionListener atualizacao = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                atualizar();
            }
        };
        botaoAtualizar.addActionListener(atualizacao);
        campoData.addActionListener(atualizacao);
        comboServico.addActionListener(atualizacao);
        botaoHoje.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                campoData.setText(LocalDate.now().format(Estilo.FORMATO_DATA));
                atualizar();
            }
        });
        botaoConfirmar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mudarStatus(Agendamento.CONFIRMADO);
            }
        });
        botaoConcluir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mudarStatus(Agendamento.CONCLUIDO);
            }
        });
        botaoCancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mudarStatus(Agendamento.CANCELADO);
            }
        });
        botaoVoltar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    private Color corDoStatus(String status) {
        if (status.equals(Agendamento.CONFIRMADO)) {
            return Estilo.VERDE;
        } else if (status.equals(Agendamento.PENDENTE)) {
            return Estilo.LARANJA;
        } else if (status.equals(Agendamento.CANCELADO)) {
            return Estilo.VERMELHO;
        }
        return Estilo.TEXTO_SUAVE;
    }

    private void atualizar() {
        LocalDate data = Estilo.lerData(campoData.getText());
        if (data == null) {
            Estilo.erro(this, "Data inválida: use dd/mm/aaaa.");
            campoData.requestFocus();
            return;
        }
        Servico servico = (Servico) comboServico.getSelectedItem();
        fila = dao.listarPorData(data, servico == null ? 0 : servico.getIdServico());
        modelo.setRowCount(0);
        DateTimeFormatter hora = DateTimeFormatter.ofPattern("HH:mm");
        for (Agendamento a : fila) {
            modelo.addRow(new Object[]{
                a.getDataHora().format(hora),
                a.getSenhaGerada(),
                a.getCidadao().getNomeCompleto(),
                a.getSubservico().getServico().getNome() + " / " + a.getSubservico().getNome(),
                a.getStatus()
            });
        }
    }

    /**
     * RN06: só muda quem está pendente ou confirmado; confirmar só a partir de pendente.
     */
    private void mudarStatus(String novoStatus) {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            Estilo.erro(this, "Selecione um agendamento na tabela.");
            return;
        }
        Agendamento a = fila.get(linha);
        String atual = a.getStatus();
        if (atual.equals(Agendamento.CONCLUIDO) || atual.equals(Agendamento.CANCELADO)) {
            Estilo.erro(this, "O agendamento " + a.getSenhaGerada() + " já está " + atual + " e não pode mudar.");
            return;
        }
        if (novoStatus.equals(Agendamento.CONFIRMADO) && atual.equals(Agendamento.CONFIRMADO)) {
            Estilo.erro(this, "O agendamento " + a.getSenhaGerada() + " já está confirmado.");
            return;
        }
        if (novoStatus.equals(Agendamento.CANCELADO)
                && !Estilo.confirmar(this, "Cancelar o agendamento " + a.getSenhaGerada() + " de " + a.getCidadao().getNomeCompleto() + "?")) {
            return;
        }
        if (dao.atualizarStatus(a.getIdAgendamento(), novoStatus)) {
            a.setStatus(novoStatus);
            atualizar();
            if (linha < tabela.getRowCount()) {
                tabela.setRowSelectionInterval(linha, linha);
            }
        } else {
            Estilo.erro(this, "Não foi possível mudar o status.");
        }
    }
}
