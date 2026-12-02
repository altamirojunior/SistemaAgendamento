package siagendamento.telas;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyEvent;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javax.swing.AbstractAction;
import javax.swing.JFormattedTextField;
import javax.swing.text.MaskFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;

/**
 * Cores, fontes e componentes padronizados conforme o projeto de interfaces (Etapa 2).
 * Todas as telas usam estes métodos para ficarem iguais e acessíveis.
 */
public class Estilo {

    // paleta (contraste conferido pela WCAG 2.1)
    public static final Color AZUL = new Color(0x1F4E79);
    public static final Color AZUL_CLARO = new Color(0xEAF1F8);
    public static final Color BRANCO = Color.WHITE;
    public static final Color TEXTO = new Color(0x1E1E1E);
    public static final Color TEXTO_SUAVE = new Color(0x555555);
    public static final Color BORDA = new Color(0x8C96A0);
    public static final Color VERDE = new Color(0x2E7D32);
    public static final Color LARANJA = new Color(0xA65200);
    public static final Color VERMELHO = new Color(0xC62828);
    public static final Color FOCO = new Color(0x005AB4);
    public static final Color SELECAO = new Color(0xC6DBEF);

    public static final Font TITULO = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 16);
    public static final Font NEGRITO = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font PEQUENA = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font SENHA = new Font("Segoe UI", Font.BOLD, 52);

    private static final Border BORDA_CAMPO = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDA, 1), BorderFactory.createEmptyBorder(4, 6, 4, 6));
    private static final Border BORDA_FOCO = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(FOCO, 3), BorderFactory.createEmptyBorder(2, 4, 2, 4));

    public static JLabel titulo(String texto) {
        JLabel titulo = new JLabel(texto);
        titulo.setFont(TITULO);
        titulo.setForeground(AZUL);
        // folga à direita: a última letra em negrito passa um pouco da largura calculada
        titulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
        return titulo;
    }

    /**
     * Rótulo ligado ao campo: Alt+atalho leva o foco ao campo e o leitor de tela anuncia o nome.
     */
    public static JLabel rotulo(String texto, char atalho, JComponent campo) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(NORMAL);
        rotulo.setForeground(TEXTO);
        rotulo.setDisplayedMnemonic(atalho);
        rotulo.setLabelFor(campo);
        return rotulo;
    }

    public static JLabel informacao(String texto) {
        JLabel info = new JLabel(texto);
        info.setFont(PEQUENA);
        info.setForeground(TEXTO_SUAVE);
        return info;
    }

    public static JTextField campo(int colunas) {
        JTextField campo = new JTextField(colunas);
        prepararCampo(campo);
        return campo;
    }

    /**
     * Campo com máscara, ex.: "###.###.###-##" para CPF e "##/##/####" para data.
     * COMMIT mantém o que foi digitado mesmo incompleto (a validação avisa depois).
     */
    public static JFormattedTextField campoMascara(String mascara, int colunas) {
        JFormattedTextField campo;
        try {
            MaskFormatter formato = new MaskFormatter(mascara);
            formato.setPlaceholderCharacter('_');
            campo = new JFormattedTextField(formato);
        } catch (ParseException erro) {
            campo = new JFormattedTextField();
        }
        campo.setColumns(colunas);
        campo.setFocusLostBehavior(JFormattedTextField.COMMIT);
        prepararCampo(campo);
        return campo;
    }

    public static JPasswordField campoSenha(int colunas) {
        JPasswordField campo = new JPasswordField(colunas);
        prepararCampo(campo);
        return campo;
    }

    /**
     * Fonte, borda e o contorno azul de 3 px quando o campo recebe o foco.
     */
    public static void prepararCampo(final JComponent campo) {
        campo.setFont(NORMAL);
        campo.setBorder(BORDA_CAMPO);
        campo.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                campo.setBorder(BORDA_FOCO);
            }

            @Override
            public void focusLost(FocusEvent e) {
                campo.setBorder(BORDA_CAMPO);
            }
        });
    }

    public static JButton botao(String texto, int atalho, boolean principal) {
        JButton botao = new JButton(texto);
        botao.setFont(principal ? NEGRITO : NORMAL);
        botao.setMnemonic(atalho);
        botao.setFocusPainted(true);
        if (principal) {
            botao.setBackground(AZUL);
            botao.setForeground(BRANCO);
        } else {
            botao.setBackground(BRANCO);
            botao.setForeground(TEXTO);
        }
        botao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDA, 1), BorderFactory.createEmptyBorder(8, 18, 8, 18)));
        return botao;
    }

    public static JPanel painel(String titulo) {
        JPanel painel = new JPanel();
        painel.setBackground(BRANCO);
        if (titulo != null) {
            javax.swing.border.TitledBorder borda = BorderFactory.createTitledBorder(
                    BorderFactory.createLineBorder(BORDA, 1), titulo);
            borda.setTitleFont(NEGRITO);
            borda.setTitleColor(AZUL);
            painel.setBorder(BorderFactory.createCompoundBorder(borda, BorderFactory.createEmptyBorder(6, 10, 10, 10)));
        }
        return painel;
    }

    public static void prepararTabela(JTable tabela, String nomeAcessivel) {
        tabela.setFont(PEQUENA);
        tabela.setRowHeight(26);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setSelectionBackground(SELECAO);
        tabela.setSelectionForeground(TEXTO);
        tabela.setGridColor(new Color(0xDDDDDD));
        tabela.getAccessibleContext().setAccessibleName(nomeAcessivel);
        JTableHeader cabecalho = tabela.getTableHeader();
        cabecalho.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cabecalho.setBackground(AZUL);
        cabecalho.setForeground(BRANCO);
        cabecalho.setReorderingAllowed(false);
    }

    /**
     * Coloca o componente na grade (GridBagLayout) do painel, na coluna e linha indicadas.
     * largura = quantas colunas ocupa; esticar = ocupa o espaço que sobra na horizontal.
     */
    public static void grade(JPanel painel, Component componente, int coluna, int linha, int largura, boolean esticar) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = coluna;
        g.gridy = linha;
        g.gridwidth = largura;
        g.insets = new Insets(6, 6, 6, 6);
        g.anchor = GridBagConstraints.WEST;
        if (esticar) {
            g.fill = GridBagConstraints.HORIZONTAL;
            g.weightx = 1;
        }
        painel.add(componente, g);
    }

    /**
     * Esc fecha a janela (mesmo efeito do botão Voltar).
     */
    public static void fecharComEsc(final JDialog janela) {
        janela.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "fechar");
        janela.getRootPane().getActionMap().put("fechar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                janela.dispose();
            }
        });
    }

    public static void erro(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    public static void sucesso(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Pronto", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component pai, String pergunta) {
        int resposta = JOptionPane.showConfirmDialog(pai, pergunta, "Confirmar", JOptionPane.YES_NO_OPTION);
        return resposta == JOptionPane.YES_OPTION;
    }

    /**
     * Deixa só os números de um texto (para CPF digitado com ponto e traço).
     */
    public static String somenteNumeros(String texto) {
        return texto.replaceAll("\\D", "");
    }

    public static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Converte o texto "dd/mm/aaaa" em data. Devolve null se estiver incompleto ou inválido.
     */
    public static LocalDate lerData(String texto) {
        if (somenteNumeros(texto).length() != 8) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim(), FORMATO_DATA);
        } catch (DateTimeParseException erro) {
            return null;
        }
    }

    public static String formatarCpf(String cpf) {
        if (cpf == null || cpf.length() != 11) {
            return cpf;
        }
        return cpf.substring(0, 3) + "." + cpf.substring(3, 6) + "." + cpf.substring(6, 9) + "-" + cpf.substring(9);
    }
}
