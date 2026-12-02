package siagendamento.telas;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import siagendamento.dao.ServicoDAO;
import siagendamento.dao.SubservicoDAO;
import siagendamento.modelo.Servico;
import siagendamento.modelo.Subservico;

/**
 * RF006: manutenção de serviços e subserviços (somente Gerente – RN07).
 */
public class TelaServicos extends JDialog {

    private final ServicoDAO servicoDAO = new ServicoDAO();
    private final SubservicoDAO subservicoDAO = new SubservicoDAO();
    private ArrayList<Servico> servicos = new ArrayList<>();
    private ArrayList<Subservico> subservicos = new ArrayList<>();
    private Servico servicoSelecionado;
    private Subservico subservicoSelecionado;

    private DefaultTableModel modeloServicos;
    private DefaultTableModel modeloSubservicos;
    private JTable tabelaServicos;
    private JTable tabelaSubservicos;
    private JTextField campoNomeServico;
    private JTextField campoDescricao;
    private JTextField campoNomeSubservico;
    private JTextField campoTempo;
    private JPanel painelSubservicos;

    public TelaServicos(JFrame dono) {
        super(dono, "Serviços e subserviços", true);
        montarTela();
        carregarServicos();
        setSize(980, 660);
        setLocationRelativeTo(dono);
        Estilo.fecharComEsc(this);
    }

    private DefaultTableModel modeloSomenteLeitura(Object[] colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    private void montarTela() {
        JPanel fundo = new JPanel(new BorderLayout(0, 12));
        fundo.setBackground(Estilo.AZUL_CLARO);
        fundo.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        fundo.add(Estilo.titulo("Serviços e subserviços  (Gerente)"), BorderLayout.NORTH);

        // painel dos serviços
        JPanel painelServicos = Estilo.painel("Serviços");
        painelServicos.setLayout(new BorderLayout(0, 8));
        modeloServicos = modeloSomenteLeitura(new Object[]{"ID", "Nome", "Descrição"});
        tabelaServicos = new JTable(modeloServicos);
        Estilo.prepararTabela(tabelaServicos, "Serviços");
        tabelaServicos.getColumnModel().getColumn(0).setPreferredWidth(30);
        painelServicos.add(new JScrollPane(tabelaServicos), BorderLayout.CENTER);
        JPanel formServico = new JPanel(new GridBagLayout());
        formServico.setOpaque(false);
        campoNomeServico = Estilo.campo(18);
        campoDescricao = Estilo.campo(18);
        Estilo.grade(formServico, Estilo.rotulo("Nome:", 'N', campoNomeServico), 0, 0, 1, false);
        Estilo.grade(formServico, campoNomeServico, 1, 0, 1, true);
        Estilo.grade(formServico, Estilo.rotulo("Descrição:", 'D', campoDescricao), 0, 1, 1, false);
        Estilo.grade(formServico, campoDescricao, 1, 1, 1, true);
        JButton novoServico = Estilo.botao("Novo", 0, false);
        JButton salvarServico = Estilo.botao("Salvar", KeyEvent.VK_S, true);
        JButton excluirServico = Estilo.botao("Excluir", 0, false);
        Estilo.grade(formServico, linhaDeBotoes(novoServico, salvarServico, excluirServico), 0, 2, 2, false);
        painelServicos.add(formServico, BorderLayout.SOUTH);

        // painel dos subserviços do serviço selecionado
        painelSubservicos = Estilo.painel("Subserviços");
        painelSubservicos.setLayout(new BorderLayout(0, 8));
        modeloSubservicos = modeloSomenteLeitura(new Object[]{"ID", "Nome", "Tempo (min)"});
        tabelaSubservicos = new JTable(modeloSubservicos);
        Estilo.prepararTabela(tabelaSubservicos, "Subserviços do serviço selecionado");
        tabelaSubservicos.getColumnModel().getColumn(0).setPreferredWidth(30);
        tabelaSubservicos.getColumnModel().getColumn(1).setPreferredWidth(220);
        painelSubservicos.add(new JScrollPane(tabelaSubservicos), BorderLayout.CENTER);
        JPanel formSub = new JPanel(new GridBagLayout());
        formSub.setOpaque(false);
        campoNomeSubservico = Estilo.campo(18);
        campoTempo = Estilo.campo(5);
        Estilo.grade(formSub, Estilo.rotulo("Nome:", 'm', campoNomeSubservico), 0, 0, 1, false);
        Estilo.grade(formSub, campoNomeSubservico, 1, 0, 1, true);
        Estilo.grade(formSub, Estilo.rotulo("Tempo (min):", 'T', campoTempo), 0, 1, 1, false);
        Estilo.grade(formSub, campoTempo, 1, 1, 1, false);
        JButton novoSub = Estilo.botao("Novo", 0, false);
        JButton salvarSub = Estilo.botao("Salvar", 0, true);
        JButton excluirSub = Estilo.botao("Excluir", 0, false);
        Estilo.grade(formSub, linhaDeBotoes(novoSub, salvarSub, excluirSub), 0, 2, 2, false);
        painelSubservicos.add(formSub, BorderLayout.SOUTH);

        JPanel centro = new JPanel(new GridLayout(1, 2, 20, 0));
        centro.setOpaque(false);
        centro.add(painelServicos);
        centro.add(painelSubservicos);
        fundo.add(centro, BorderLayout.CENTER);

        JButton botaoVoltar = Estilo.botao("Voltar", KeyEvent.VK_V, false);
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.add(Estilo.informacao("Um serviço com subserviços, ou um subserviço com agendamentos, não pode ser excluído."),
                BorderLayout.WEST);
        rodape.add(botaoVoltar, BorderLayout.EAST);
        fundo.add(rodape, BorderLayout.SOUTH);
        setContentPane(fundo);

        // eventos
        tabelaServicos.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    selecionarServico();
                }
            }
        });
        tabelaSubservicos.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && tabelaSubservicos.getSelectedRow() >= 0) {
                    subservicoSelecionado = subservicos.get(tabelaSubservicos.getSelectedRow());
                    campoNomeSubservico.setText(subservicoSelecionado.getNome());
                    campoTempo.setText(String.valueOf(subservicoSelecionado.getTempoEstimado()));
                }
            }
        });
        novoServico.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tabelaServicos.clearSelection();
                campoNomeServico.requestFocus();
            }
        });
        salvarServico.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                salvarServico();
            }
        });
        excluirServico.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                excluirServico();
            }
        });
        novoSub.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tabelaSubservicos.clearSelection();
                subservicoSelecionado = null;
                campoNomeSubservico.setText("");
                campoTempo.setText("");
                campoNomeSubservico.requestFocus();
            }
        });
        salvarSub.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                salvarSubservico();
            }
        });
        excluirSub.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                excluirSubservico();
            }
        });
        botaoVoltar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    private JPanel linhaDeBotoes(JButton a, JButton b, JButton c) {
        JPanel linha = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        linha.setOpaque(false);
        linha.add(a);
        linha.add(b);
        linha.add(c);
        return linha;
    }

    private void carregarServicos() {
        servicos = servicoDAO.listar();
        modeloServicos.setRowCount(0);
        for (Servico s : servicos) {
            modeloServicos.addRow(new Object[]{s.getIdServico(), s.getNome(), s.getDescricao()});
        }
        selecionarServico();
    }

    private void selecionarServico() {
        int linha = tabelaServicos.getSelectedRow();
        servicoSelecionado = linha >= 0 ? servicos.get(linha) : null;
        campoNomeServico.setText(servicoSelecionado == null ? "" : servicoSelecionado.getNome());
        campoDescricao.setText(servicoSelecionado == null ? "" : servicoSelecionado.getDescricao());
        ((TitledBorder) ((javax.swing.border.CompoundBorder) painelSubservicos.getBorder()).getOutsideBorder())
                .setTitle(servicoSelecionado == null ? "Subserviços (selecione um serviço)" : "Subserviços de: " + servicoSelecionado.getNome());
        painelSubservicos.repaint();
        carregarSubservicos();
    }

    private void carregarSubservicos() {
        subservicos = servicoSelecionado == null ? new ArrayList<Subservico>()
                : subservicoDAO.listarPorServico(servicoSelecionado.getIdServico());
        modeloSubservicos.setRowCount(0);
        for (Subservico s : subservicos) {
            modeloSubservicos.addRow(new Object[]{s.getIdSubservico(), s.getNome(), s.getTempoEstimado()});
        }
        subservicoSelecionado = null;
        campoNomeSubservico.setText("");
        campoTempo.setText("");
    }

    private void salvarServico() {
        String nome = campoNomeServico.getText().trim();
        if (nome.isEmpty()) {
            Estilo.erro(this, "Digite o nome do serviço.");
            campoNomeServico.requestFocus();
            return;
        }
        if (servicoSelecionado == null) {
            servicoDAO.inserir(new Servico(0, nome, campoDescricao.getText().trim()));
        } else {
            servicoDAO.atualizar(new Servico(servicoSelecionado.getIdServico(), nome, campoDescricao.getText().trim()));
        }
        Estilo.sucesso(this, "Serviço " + nome + " salvo.");
        carregarServicos();
    }

    private void excluirServico() {
        if (servicoSelecionado == null) {
            Estilo.erro(this, "Selecione o serviço que deseja excluir.");
            return;
        }
        if (servicoDAO.temSubservicos(servicoSelecionado.getIdServico())) {
            Estilo.erro(this, "Não é possível excluir " + servicoSelecionado.getNome() + ": ele tem subserviços. Exclua-os antes.");
            return;
        }
        if (Estilo.confirmar(this, "Excluir o serviço " + servicoSelecionado.getNome() + "?")) {
            servicoDAO.excluir(servicoSelecionado.getIdServico());
            carregarServicos();
        }
    }

    private void salvarSubservico() {
        if (servicoSelecionado == null) {
            Estilo.erro(this, "Selecione primeiro o serviço na tabela da esquerda.");
            return;
        }
        String nome = campoNomeSubservico.getText().trim();
        int tempo;
        try {
            tempo = Integer.parseInt(campoTempo.getText().trim());
        } catch (NumberFormatException erro) {
            tempo = 0;
        }
        if (nome.isEmpty()) {
            Estilo.erro(this, "Digite o nome do subserviço.");
            campoNomeSubservico.requestFocus();
            return;
        }
        if (tempo <= 0) {
            Estilo.erro(this, "Tempo inválido: digite os minutos como número inteiro maior que zero (ex.: 30).");
            campoTempo.requestFocus();
            return;
        }
        if (subservicoSelecionado == null) {
            subservicoDAO.inserir(new Subservico(0, servicoSelecionado, nome, tempo));
        } else {
            subservicoDAO.atualizar(new Subservico(subservicoSelecionado.getIdSubservico(), servicoSelecionado, nome, tempo));
        }
        Estilo.sucesso(this, "Subserviço " + nome + " salvo.");
        carregarSubservicos();
    }

    private void excluirSubservico() {
        if (subservicoSelecionado == null) {
            Estilo.erro(this, "Selecione o subserviço que deseja excluir.");
            return;
        }
        if (subservicoDAO.temAgendamentos(subservicoSelecionado.getIdSubservico())) {
            Estilo.erro(this, "Não é possível excluir " + subservicoSelecionado.getNome() + ": ele já tem agendamentos.");
            return;
        }
        if (Estilo.confirmar(this, "Excluir o subserviço " + subservicoSelecionado.getNome() + "?")) {
            subservicoDAO.excluir(subservicoSelecionado.getIdSubservico());
            carregarSubservicos();
        }
    }
}
