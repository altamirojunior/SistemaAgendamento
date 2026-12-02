package siagendamento.telas;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import siagendamento.dao.CidadaoDAO;
import siagendamento.modelo.Cidadao;

/**
 * RF001: cadastro, pesquisa, alteração e exclusão de cidadãos.
 * Menor de idade precisa de responsável maior de idade (RN01) e o CPF é único (RN02).
 */
public class TelaCidadaos extends JDialog {

    private final CidadaoDAO dao = new CidadaoDAO();
    private ArrayList<Cidadao> resultado = new ArrayList<>();
    private Cidadao selecionado;       // null = cadastro novo
    private Cidadao responsavel;       // responsável encontrado pelo botão Buscar

    private JTextField campoPesquisa;
    private DefaultTableModel modelo;
    private JTable tabela;
    private JFormattedTextField campoCpf;
    private JFormattedTextField campoNascimento;
    private JTextField campoNome;
    private JFormattedTextField campoCpfResponsavel;
    private JLabel textoIdade;
    private JLabel textoResponsavel;
    private JButton botaoBuscarResponsavel;

    public TelaCidadaos(JFrame dono) {
        super(dono, "Cidadãos", true);
        montarTela();
        pesquisar();
        limparFormulario();
        setSize(960, 680);
        setLocationRelativeTo(dono);
        Estilo.fecharComEsc(this);
    }

    private void montarTela() {
        JPanel fundo = new JPanel(new BorderLayout(0, 10));
        fundo.setBackground(Estilo.AZUL_CLARO);
        fundo.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        // topo: título e pesquisa
        JPanel topo = new JPanel(new GridBagLayout());
        topo.setOpaque(false);
        Estilo.grade(topo, Estilo.titulo("Cadastro de cidadãos"), 0, 0, 3, false);
        campoPesquisa = Estilo.campo(30);
        JButton botaoPesquisar = Estilo.botao("Pesquisar", KeyEvent.VK_P, false);
        Estilo.grade(topo, Estilo.rotulo("Pesquisar (CPF ou nome):", 'q', campoPesquisa), 0, 1, 1, false);
        Estilo.grade(topo, campoPesquisa, 1, 1, 1, true);
        Estilo.grade(topo, botaoPesquisar, 2, 1, 1, false);
        fundo.add(topo, BorderLayout.NORTH);

        // meio: tabela de resultados
        modelo = new DefaultTableModel(new Object[]{"ID", "CPF", "Nome completo", "Nascimento", "Responsável"}, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        tabela = new JTable(modelo);
        Estilo.prepararTabela(tabela, "Cidadãos encontrados");
        tabela.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(260);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(220);
        fundo.add(new JScrollPane(tabela), BorderLayout.CENTER);

        // baixo: formulário e botões
        JPanel baixo = new JPanel(new BorderLayout(0, 10));
        baixo.setOpaque(false);
        JPanel formulario = Estilo.painel("Dados do cidadão");
        formulario.setLayout(new GridBagLayout());
        campoCpf = Estilo.campoMascara("###.###.###-##", 11);
        campoNascimento = Estilo.campoMascara("##/##/####", 8);
        campoNome = Estilo.campo(30);
        campoCpfResponsavel = Estilo.campoMascara("###.###.###-##", 11);
        textoIdade = new JLabel(" ");
        textoIdade.setFont(Estilo.NEGRITO);
        textoResponsavel = new JLabel(" ");
        textoResponsavel.setFont(Estilo.NEGRITO);
        botaoBuscarResponsavel = Estilo.botao("Buscar", KeyEvent.VK_B, false);

        Estilo.grade(formulario, Estilo.rotulo("CPF:", 'C', campoCpf), 0, 0, 1, false);
        Estilo.grade(formulario, campoCpf, 1, 0, 1, false);
        Estilo.grade(formulario, Estilo.rotulo("Nascimento:", 'N', campoNascimento), 2, 0, 1, false);
        Estilo.grade(formulario, campoNascimento, 3, 0, 1, false);
        Estilo.grade(formulario, textoIdade, 4, 0, 1, true);
        Estilo.grade(formulario, Estilo.rotulo("Nome completo:", 'o', campoNome), 0, 1, 1, false);
        Estilo.grade(formulario, campoNome, 1, 1, 4, true);
        Estilo.grade(formulario, Estilo.rotulo("CPF do responsável:", 'R', campoCpfResponsavel), 0, 2, 1, false);
        Estilo.grade(formulario, campoCpfResponsavel, 1, 2, 1, false);
        Estilo.grade(formulario, botaoBuscarResponsavel, 2, 2, 1, false);
        Estilo.grade(formulario, textoResponsavel, 3, 2, 2, true);
        Estilo.grade(formulario, Estilo.informacao("Menor de 18 anos: o responsável é obrigatório (RN01)."), 0, 3, 5, false);
        baixo.add(formulario, BorderLayout.CENTER);

        JButton botaoNovo = Estilo.botao("Novo", KeyEvent.VK_N, false);
        JButton botaoSalvar = Estilo.botao("Salvar", KeyEvent.VK_S, true);
        JButton botaoExcluir = Estilo.botao("Excluir", KeyEvent.VK_X, false);
        JButton botaoVoltar = Estilo.botao("Voltar", KeyEvent.VK_V, false);
        JPanel botoes = new JPanel(new BorderLayout());
        botoes.setOpaque(false);
        JPanel esquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        esquerda.setOpaque(false);
        esquerda.add(botaoNovo);
        esquerda.add(botaoSalvar);
        esquerda.add(botaoExcluir);
        botoes.add(esquerda, BorderLayout.WEST);
        botoes.add(botaoVoltar, BorderLayout.EAST);
        baixo.add(botoes, BorderLayout.SOUTH);
        fundo.add(baixo, BorderLayout.SOUTH);
        setContentPane(fundo);

        // eventos
        ActionListener pesquisa = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pesquisar();
            }
        };
        botaoPesquisar.addActionListener(pesquisa);
        campoPesquisa.addActionListener(pesquisa);
        tabela.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0) {
                    mostrarCidadao(resultado.get(tabela.getSelectedRow()));
                }
            }
        });
        campoNascimento.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                atualizarIdade();
            }
        });
        botaoBuscarResponsavel.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                buscarResponsavel();
            }
        });
        botaoNovo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tabela.clearSelection();
                limparFormulario();
                campoCpf.requestFocus();
            }
        });
        botaoSalvar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                salvar();
            }
        });
        botaoExcluir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                excluir();
            }
        });
        botaoVoltar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    private void pesquisar() {
        resultado = dao.pesquisar(campoPesquisa.getText());
        modelo.setRowCount(0);
        for (Cidadao c : resultado) {
            modelo.addRow(new Object[]{
                c.getIdCidadao(),
                Estilo.formatarCpf(c.getCpf()),
                c.getNomeCompleto(),
                c.getDataNascimento().format(Estilo.FORMATO_DATA),
                c.getResponsavel() == null ? "—" : c.getResponsavel().getNomeCompleto()
            });
        }
    }

    private void mostrarCidadao(Cidadao c) {
        selecionado = c;
        campoCpf.setText(Estilo.formatarCpf(c.getCpf()));
        campoNascimento.setText(c.getDataNascimento().format(Estilo.FORMATO_DATA));
        campoNome.setText(c.getNomeCompleto());
        responsavel = c.getResponsavel();
        campoCpfResponsavel.setValue(null);
        if (responsavel != null) {
            campoCpfResponsavel.setText(Estilo.formatarCpf(responsavel.getCpf()));
            textoResponsavel.setForeground(Estilo.VERDE);
            textoResponsavel.setText(responsavel.getNomeCompleto());
        } else {
            textoResponsavel.setText(" ");
        }
        atualizarIdade();
    }

    private void limparFormulario() {
        selecionado = null;
        responsavel = null;
        campoCpf.setValue(null);
        campoNascimento.setValue(null);
        campoNome.setText("");
        campoCpfResponsavel.setValue(null);
        textoIdade.setText(" ");
        textoResponsavel.setText(" ");
        campoCpfResponsavel.setEnabled(false);
        botaoBuscarResponsavel.setEnabled(false);
    }

    /**
     * Mostra a idade e só libera o responsável quando o cidadão é menor de idade.
     */
    private void atualizarIdade() {
        LocalDate nascimento = Estilo.lerData(campoNascimento.getText());
        if (nascimento == null || nascimento.isAfter(LocalDate.now())) {
            textoIdade.setText(" ");
            return;
        }
        Cidadao teste = new Cidadao(0, "", "", nascimento, null);
        int idade = teste.calcularIdade();
        textoIdade.setText(idade + " anos" + (teste.isMenorDeIdade() ? " – menor de idade" : ""));
        textoIdade.setForeground(teste.isMenorDeIdade() ? Estilo.LARANJA : Estilo.TEXTO);
        campoCpfResponsavel.setEnabled(teste.isMenorDeIdade());
        botaoBuscarResponsavel.setEnabled(teste.isMenorDeIdade());
        if (!teste.isMenorDeIdade()) {
            responsavel = null;
            campoCpfResponsavel.setValue(null);
            textoResponsavel.setText(" ");
        }
    }

    private void buscarResponsavel() {
        String cpf = Estilo.somenteNumeros(campoCpfResponsavel.getText());
        responsavel = null;
        textoResponsavel.setForeground(Estilo.VERMELHO);
        if (cpf.length() != 11) {
            textoResponsavel.setText("Digite os 11 números do CPF");
            return;
        }
        Cidadao encontrado = dao.buscarPorCpf(cpf);
        if (encontrado == null) {
            textoResponsavel.setText("Responsável não cadastrado");
        } else if (encontrado.isMenorDeIdade()) {
            textoResponsavel.setText("O responsável também é menor de idade");
        } else if (selecionado != null && encontrado.getIdCidadao() == selecionado.getIdCidadao()) {
            textoResponsavel.setText("O cidadão não pode ser responsável por ele mesmo");
        } else {
            responsavel = encontrado;
            textoResponsavel.setForeground(Estilo.VERDE);
            textoResponsavel.setText(encontrado.getNomeCompleto());
        }
    }

    private void salvar() {
        String cpf = Estilo.somenteNumeros(campoCpf.getText());
        String nome = campoNome.getText().trim();
        LocalDate nascimento = Estilo.lerData(campoNascimento.getText());

        if (cpf.length() != 11) {
            Estilo.erro(this, "CPF inválido: digite os 11 números.");
            campoCpf.requestFocus();
            return;
        }
        Cidadao mesmoCpf = dao.buscarPorCpf(cpf);
        if (mesmoCpf != null && (selecionado == null || mesmoCpf.getIdCidadao() != selecionado.getIdCidadao())) {
            Estilo.erro(this, "Já existe um cidadão com este CPF: " + mesmoCpf.getNomeCompleto() + ".");
            campoCpf.requestFocus();
            return;
        }
        if (nome.isEmpty()) {
            Estilo.erro(this, "Digite o nome completo.");
            campoNome.requestFocus();
            return;
        }
        if (nascimento == null || nascimento.isAfter(LocalDate.now())) {
            Estilo.erro(this, "Data de nascimento inválida: use dd/mm/aaaa e uma data que não seja no futuro.");
            campoNascimento.requestFocus();
            return;
        }

        Cidadao cidadao = selecionado == null ? new Cidadao() : selecionado;
        Cidadao dados = new Cidadao(cidadao.getIdCidadao(), cpf, nome, nascimento, responsavel);
        if (!dados.temResponsavelValido()) {
            Estilo.erro(this, "Cidadão menor de idade: informe o CPF de um responsável maior de idade e clique em Buscar.");
            campoCpfResponsavel.requestFocus();
            return;
        }

        boolean deuCerto;
        if (selecionado == null) {
            deuCerto = dao.inserir(dados);
        } else {
            deuCerto = dao.atualizar(dados);
        }
        if (deuCerto) {
            Estilo.sucesso(this, "Cidadão " + nome + " salvo com sucesso.");
            pesquisar();
            limparFormulario();
        } else {
            Estilo.erro(this, "Não foi possível salvar o cidadão.");
        }
    }

    private void excluir() {
        if (selecionado == null) {
            Estilo.erro(this, "Selecione na tabela o cidadão que deseja excluir.");
            return;
        }
        if (dao.temVinculos(selecionado.getIdCidadao())) {
            Estilo.erro(this, "Não é possível excluir: o cidadão tem agendamentos ou é responsável por um menor de idade.");
            return;
        }
        if (Estilo.confirmar(this, "Excluir o cidadão " + selecionado.getNomeCompleto() + "?")) {
            dao.excluir(selecionado.getIdCidadao());
            pesquisar();
            limparFormulario();
        }
    }
}
