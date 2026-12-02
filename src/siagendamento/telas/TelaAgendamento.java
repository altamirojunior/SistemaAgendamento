package siagendamento.telas;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import siagendamento.dao.AgendamentoDAO;
import siagendamento.dao.CidadaoDAO;
import siagendamento.dao.ServicoDAO;
import siagendamento.dao.SubservicoDAO;
import siagendamento.modelo.Agendamento;
import siagendamento.modelo.Cidadao;
import siagendamento.modelo.Servico;
import siagendamento.modelo.Subservico;

/**
 * RF002, RF003 e RF004: escolhe serviço e subserviço, identifica o cidadão,
 * escolhe um horário livre e emite a senha do atendimento.
 */
public class TelaAgendamento extends JDialog {

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final AgendamentoDAO agendamentoDAO = new AgendamentoDAO();
    private Cidadao cidadao;

    private JComboBox<Servico> comboServico;
    private JComboBox<Subservico> comboSubservico;
    private JLabel textoTempo;
    private JFormattedTextField campoCpf;
    private JLabel textoCidadao;
    private JFormattedTextField campoData;
    private JComboBox<String> comboHorario;
    private JLabel textoSenha;
    private JLabel[] dadosComprovante;

    public TelaAgendamento(JFrame dono) {
        super(dono, "Novo agendamento", true);
        montarTela();
        carregarServicos();
        campoData.setText(LocalDate.now().format(Estilo.FORMATO_DATA));
        atualizarHorarios();
        setSize(980, 640);
        setLocationRelativeTo(dono);
        Estilo.fecharComEsc(this);
    }

    private void montarTela() {
        JPanel fundo = new JPanel(new BorderLayout(0, 12));
        fundo.setBackground(Estilo.AZUL_CLARO);
        fundo.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        fundo.add(Estilo.titulo("Novo agendamento"), BorderLayout.NORTH);

        // formulário em 3 passos, na ordem do atendimento
        JPanel formulario = Estilo.painel("1. Atendimento");
        formulario.setLayout(new GridBagLayout());
        comboServico = new JComboBox<>();
        comboSubservico = new JComboBox<>();
        comboServico.setFont(Estilo.NORMAL);
        comboSubservico.setFont(Estilo.NORMAL);
        textoTempo = Estilo.informacao(" ");
        campoCpf = Estilo.campoMascara("###.###.###-##", 11);
        JButton botaoBuscar = Estilo.botao("Buscar", KeyEvent.VK_B, false);
        textoCidadao = new JLabel(" ");
        textoCidadao.setFont(Estilo.NEGRITO);
        campoData = Estilo.campoMascara("##/##/####", 8);
        comboHorario = new JComboBox<>();
        comboHorario.setFont(Estilo.NORMAL);

        Estilo.grade(formulario, Estilo.rotulo("Serviço:", 'e', comboServico), 0, 0, 1, false);
        Estilo.grade(formulario, comboServico, 1, 0, 3, true);
        Estilo.grade(formulario, Estilo.rotulo("Subserviço:", 'u', comboSubservico), 0, 1, 1, false);
        Estilo.grade(formulario, comboSubservico, 1, 1, 3, true);
        Estilo.grade(formulario, textoTempo, 1, 2, 3, false);
        Estilo.grade(formulario, secao("2. Cidadão"), 0, 3, 4, false);
        Estilo.grade(formulario, Estilo.rotulo("CPF:", 'C', campoCpf), 0, 4, 1, false);
        Estilo.grade(formulario, campoCpf, 1, 4, 2, true);
        Estilo.grade(formulario, botaoBuscar, 3, 4, 1, false);
        Estilo.grade(formulario, textoCidadao, 1, 5, 3, false);
        Estilo.grade(formulario, secao("3. Data e horário"), 0, 6, 4, false);
        Estilo.grade(formulario, Estilo.rotulo("Data:", 'D', campoData), 0, 7, 1, false);
        Estilo.grade(formulario, campoData, 1, 7, 1, true);
        Estilo.grade(formulario, Estilo.rotulo("Horário:", 'H', comboHorario), 2, 7, 1, false);
        Estilo.grade(formulario, comboHorario, 3, 7, 1, true);
        Estilo.grade(formulario, Estilo.informacao("Horários ocupados não aparecem na lista (RN03)."), 1, 8, 3, false);

        // comprovante com a senha em destaque
        JPanel comprovante = Estilo.painel("Comprovante");
        comprovante.setLayout(new BorderLayout(0, 10));
        JPanel topoSenha = new JPanel(new BorderLayout());
        topoSenha.setOpaque(false);
        topoSenha.add(Estilo.informacao("Senha"), BorderLayout.NORTH);
        textoSenha = new JLabel("—");
        textoSenha.setFont(Estilo.SENHA);
        textoSenha.setForeground(Estilo.AZUL);
        topoSenha.add(textoSenha, BorderLayout.CENTER);
        comprovante.add(topoSenha, BorderLayout.NORTH);
        JPanel listaDados = new JPanel(new GridLayout(5, 1, 0, 6));
        listaDados.setOpaque(false);
        dadosComprovante = new JLabel[5];
        for (int i = 0; i < 5; i++) {
            dadosComprovante[i] = new JLabel(" ");
            dadosComprovante[i].setFont(Estilo.PEQUENA);
            listaDados.add(dadosComprovante[i]);
        }
        JPanel dadosNoTopo = new JPanel(new BorderLayout());
        dadosNoTopo.setOpaque(false);
        dadosNoTopo.add(listaDados, BorderLayout.NORTH);
        comprovante.add(dadosNoTopo, BorderLayout.CENTER);
        comprovante.setPreferredSize(new java.awt.Dimension(320, 100));

        JPanel centro = new JPanel(new BorderLayout(20, 0));
        centro.setOpaque(false);
        centro.add(formulario, BorderLayout.CENTER);
        centro.add(comprovante, BorderLayout.EAST);
        fundo.add(centro, BorderLayout.CENTER);

        JButton botaoAgendar = Estilo.botao("Agendar", KeyEvent.VK_A, true);
        JButton botaoLimpar = Estilo.botao("Limpar", KeyEvent.VK_L, false);
        JButton botaoVoltar = Estilo.botao("Voltar", KeyEvent.VK_V, false);
        JPanel botoes = new JPanel(new BorderLayout());
        botoes.setOpaque(false);
        JPanel esquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        esquerda.setOpaque(false);
        esquerda.add(botaoAgendar);
        esquerda.add(botaoLimpar);
        botoes.add(esquerda, BorderLayout.WEST);
        botoes.add(botaoVoltar, BorderLayout.EAST);
        fundo.add(botoes, BorderLayout.SOUTH);
        setContentPane(fundo);

        // eventos
        comboServico.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                carregarSubservicos();
            }
        });
        comboSubservico.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Subservico sub = (Subservico) comboSubservico.getSelectedItem();
                textoTempo.setText(sub == null ? " " : "Tempo estimado: " + sub.getTempoEstimado() + " minutos");
                atualizarHorarios();
            }
        });
        ActionListener buscar = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                buscarCidadao();
            }
        };
        botaoBuscar.addActionListener(buscar);
        campoCpf.addActionListener(buscar);
        campoData.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                atualizarHorarios();
            }
        });
        campoData.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                atualizarHorarios();
            }
        });
        botaoAgendar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                agendar();
            }
        });
        botaoLimpar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                limpar();
            }
        });
        botaoVoltar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    private JLabel secao(String texto) {
        JLabel secao = new JLabel(texto);
        secao.setFont(Estilo.NEGRITO);
        secao.setForeground(Estilo.AZUL);
        return secao;
    }

    private void carregarServicos() {
        comboServico.removeAllItems();
        for (Servico s : new ServicoDAO().listar()) {
            comboServico.addItem(s);
        }
    }

    /**
     * RF002: o combo de subserviços mostra só os do serviço escolhido.
     */
    private void carregarSubservicos() {
        comboSubservico.removeAllItems();
        Servico servico = (Servico) comboServico.getSelectedItem();
        if (servico == null) {
            return;
        }
        for (Subservico s : new SubservicoDAO().listarPorServico(servico.getIdServico())) {
            comboSubservico.addItem(s);
        }
        if (comboSubservico.getItemCount() == 0) {
            textoTempo.setText("Este serviço ainda não tem subserviços.");
        }
    }

    /**
     * Monta a lista de horários livres: de 30 em 30 minutos, das 8h às 17h30,
     * sem os ocupados (RN03) e sem os que já passaram (RN04).
     */
    private void atualizarHorarios() {
        comboHorario.removeAllItems();
        Subservico sub = (Subservico) comboSubservico.getSelectedItem();
        LocalDate data = Estilo.lerData(campoData.getText());
        if (sub == null || data == null || data.isBefore(LocalDate.now())) {
            return;
        }
        LocalTime horario = LocalTime.of(8, 0);
        while (!horario.isAfter(LocalTime.of(17, 30))) {
            LocalDateTime dataHora = data.atTime(horario);
            if (dataHora.isAfter(LocalDateTime.now()) && !agendamentoDAO.horarioOcupado(sub.getIdSubservico(), dataHora)) {
                comboHorario.addItem(horario.format(FORMATO_HORA));
            }
            horario = horario.plusMinutes(30);
        }
    }

    private void buscarCidadao() {
        cidadao = null;
        textoCidadao.setForeground(Estilo.VERMELHO);
        String cpf = Estilo.somenteNumeros(campoCpf.getText());
        if (cpf.length() != 11) {
            textoCidadao.setText("Digite os 11 números do CPF.");
            return;
        }
        Cidadao encontrado = new CidadaoDAO().buscarPorCpf(cpf);
        if (encontrado == null) {
            textoCidadao.setText("CPF não cadastrado: cadastre na tela Cidadãos (F4).");
        } else if (!encontrado.temResponsavelValido()) {
            textoCidadao.setText(encontrado.getNomeCompleto() + ": menor de idade sem responsável (RN01).");
        } else {
            cidadao = encontrado;
            textoCidadao.setForeground(Estilo.VERDE);
            String texto = encontrado.getNomeCompleto() + " – " + encontrado.calcularIdade() + " anos";
            if (encontrado.getResponsavel() != null) {
                texto += " (resp.: " + encontrado.getResponsavel().getNomeCompleto() + ")";
            }
            textoCidadao.setText(texto);
        }
    }

    private void agendar() {
        Subservico sub = (Subservico) comboSubservico.getSelectedItem();
        LocalDate data = Estilo.lerData(campoData.getText());
        if (sub == null) {
            Estilo.erro(this, "Escolha o serviço e o subserviço.");
            comboServico.requestFocus();
            return;
        }
        if (cidadao == null) {
            Estilo.erro(this, "Informe o CPF do cidadão e clique em Buscar.");
            campoCpf.requestFocus();
            return;
        }
        if (data == null || data.isBefore(LocalDate.now())) {
            Estilo.erro(this, "Data inválida: use dd/mm/aaaa, a partir de hoje.");
            campoData.requestFocus();
            return;
        }
        if (comboHorario.getSelectedItem() == null) {
            Estilo.erro(this, "Não há horário livre nesta data para " + sub.getNome() + ". Escolha outra data.");
            campoData.requestFocus();
            return;
        }
        LocalTime hora = LocalTime.parse((String) comboHorario.getSelectedItem(), FORMATO_HORA);
        LocalDateTime dataHora = data.atTime(hora);
        if (agendamentoDAO.horarioOcupado(sub.getIdSubservico(), dataHora)) {
            Estilo.erro(this, "Esse horário acabou de ser ocupado. Escolha outro.");
            atualizarHorarios();
            return;
        }

        Agendamento agendamento = new Agendamento(cidadao, sub, dataHora);
        if (agendamentoDAO.inserir(agendamento)) {
            mostrarComprovante(agendamento);
            atualizarHorarios();
            Estilo.sucesso(this, "Agendamento realizado. Senha: " + agendamento.getSenhaGerada());
        } else {
            Estilo.erro(this, "Não foi possível gravar o agendamento.");
        }
    }

    private void mostrarComprovante(Agendamento a) {
        textoSenha.setText(a.getSenhaGerada());
        dadosComprovante[0].setText("Cidadão: " + a.getCidadao().getNomeCompleto());
        dadosComprovante[1].setText("Serviço: " + a.getSubservico().getServico().getNome());
        dadosComprovante[2].setText("Subserviço: " + a.getSubservico().getNome());
        dadosComprovante[3].setText("Data/hora: " + a.getDataHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        dadosComprovante[4].setText("Status: " + a.getStatus());
    }

    private void limpar() {
        cidadao = null;
        campoCpf.setValue(null);
        textoCidadao.setText(" ");
        textoSenha.setText("—");
        for (JLabel l : dadosComprovante) {
            l.setText(" ");
        }
        campoData.setText(LocalDate.now().format(Estilo.FORMATO_DATA));
        atualizarHorarios();
        comboServico.requestFocus();
    }
}
