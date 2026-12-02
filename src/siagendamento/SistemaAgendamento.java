package siagendamento;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;
import siagendamento.modelo.Agendamento;
import siagendamento.modelo.Cidadao;
import siagendamento.modelo.Servico;
import siagendamento.modelo.Subservico;

/**
 * Sistema Integrado de Agendamento - classe principal.
 *
 * Etapa 1: protótipo no console do agendamento de atendimento (RF001 a RF004).
 * Os dados ficam em listas na memória, com os mesmos registros do banco do PI anterior.
 */
public class SistemaAgendamento {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static ArrayList<Servico> servicos = new ArrayList<>();
    private static ArrayList<Subservico> subservicos = new ArrayList<>();
    private static ArrayList<Cidadao> cidadaos = new ArrayList<>();
    private static ArrayList<Agendamento> agendamentos = new ArrayList<>();

    public static void main(String[] args) {
        carregarDadosIniciais();
        Scanner teclado = new Scanner(System.in);

        System.out.println("=== SISTEMA INTEGRADO DE AGENDAMENTO ===");
        String resposta = "S";
        while (resposta.equalsIgnoreCase("S")) {
            fazerAgendamento(teclado);
            System.out.print("\nDeseja fazer outro agendamento? (S/N): ");
            resposta = teclado.nextLine().trim();
        }
        System.out.println("Sistema encerrado.");
    }

    /**
     * Protótipo do fluxo de agendamento: serviço, subserviço, cidadão, data/hora e senha.
     */
    private static void fazerAgendamento(Scanner teclado) {
        // RF002: o usuário escolhe o serviço e só vê os subserviços dele
        System.out.println("\nServiços disponíveis:");
        for (int i = 0; i < servicos.size(); i++) {
            System.out.println("  " + (i + 1) + " - " + servicos.get(i).getNome() + ": " + servicos.get(i).getDescricao());
        }
        Servico servico = servicos.get(lerInteiro(teclado, "Escolha o serviço: ", 1, servicos.size()) - 1);

        ArrayList<Subservico> opcoes = new ArrayList<>();
        for (Subservico sub : subservicos) {
            if (sub.getServico().getIdServico() == servico.getIdServico()) {
                opcoes.add(sub);
            }
        }
        if (opcoes.isEmpty()) {
            System.out.println("Este serviço ainda não tem subserviços cadastrados.");
            return;
        }
        System.out.println("Subserviços de " + servico.getNome() + ":");
        for (int i = 0; i < opcoes.size(); i++) {
            System.out.println("  " + (i + 1) + " - " + opcoes.get(i).getNome() + " (cerca de " + opcoes.get(i).getTempoEstimado() + " min)");
        }
        Subservico subservico = opcoes.get(lerInteiro(teclado, "Escolha o subserviço: ", 1, opcoes.size()) - 1);

        // RF001: identifica o cidadão; se for novo, cadastra
        Cidadao cidadao = identificarCidadao(teclado);
        if (cidadao == null) {
            System.out.println("Agendamento cancelado: menor de idade sem responsável válido.");
            return;
        }

        // RF003 + RNF002: data e hora sem conflito no mesmo subserviço
        LocalDateTime dataHora = lerDataHora(teclado, "Data e hora do atendimento (dd/mm/aaaa hh:mm): ");
        while (horarioOcupado(subservico, dataHora)) {
            System.out.println("Esse horário já está reservado para " + subservico.getNome() + ". Escolha outro.");
            dataHora = lerDataHora(teclado, "Data e hora do atendimento (dd/mm/aaaa hh:mm): ");
        }

        // RF004: grava o agendamento e gera a senha
        Agendamento agendamento = new Agendamento(cidadao, subservico, dataHora);
        agendamento.setIdAgendamento(agendamentos.size() + 1);
        agendamento.gerarSenha(contarAgendamentosDoServico(servico) + 1);
        agendamentos.add(agendamento);

        System.out.println("\n----- COMPROVANTE DE AGENDAMENTO -----");
        System.out.println("Senha:      " + agendamento.getSenhaGerada());
        System.out.println("Cidadão:    " + cidadao.getNomeCompleto());
        if (cidadao.getResponsavel() != null) {
            System.out.println("Responsável: " + cidadao.getResponsavel().getNomeCompleto());
        }
        System.out.println("Serviço:    " + servico.getNome() + " / " + subservico.getNome());
        System.out.println("Data/hora:  " + dataHora.format(FORMATO_DATA_HORA));
        System.out.println("Status:     " + agendamento.getStatus());
        System.out.println("--------------------------------------");
    }

    /**
     * Procura o cidadão pelo CPF. Se não existir, cadastra pedindo nome e nascimento.
     * Retorna null se for menor de idade sem responsável maior de idade.
     */
    private static Cidadao identificarCidadao(Scanner teclado) {
        String cpf = lerCpf(teclado, "CPF do cidadão (11 números): ");
        Cidadao cidadao = buscarPorCpf(cpf);
        if (cidadao != null) {
            System.out.println("Cidadão encontrado: " + cidadao.getNomeCompleto());
            return cidadao;
        }

        System.out.println("CPF não cadastrado. Vamos cadastrar o cidadão.");
        System.out.print("Nome completo: ");
        String nome = teclado.nextLine().trim();
        while (nome.isEmpty()) {
            System.out.print("O nome é obrigatório. Nome completo: ");
            nome = teclado.nextLine().trim();
        }
        LocalDate nascimento = lerData(teclado, "Data de nascimento (dd/mm/aaaa): ");

        cidadao = new Cidadao(cidadaos.size() + 1, cpf, nome, nascimento, null);
        if (cidadao.isMenorDeIdade()) {
            System.out.println(nome + " tem " + cidadao.calcularIdade() + " anos: é preciso informar um responsável já cadastrado.");
            String cpfResponsavel = lerCpf(teclado, "CPF do responsável: ");
            cidadao.setResponsavel(buscarPorCpf(cpfResponsavel));
            if (!cidadao.temResponsavelValido()) {
                System.out.println("Responsável não encontrado ou também é menor de idade.");
                return null;
            }
        }
        cidadaos.add(cidadao);
        System.out.println("Cidadão cadastrado com sucesso.");
        return cidadao;
    }

    private static Cidadao buscarPorCpf(String cpf) {
        for (Cidadao c : cidadaos) {
            if (c.getCpf().equals(cpf)) {
                return c;
            }
        }
        return null;
    }

    private static boolean horarioOcupado(Subservico subservico, LocalDateTime dataHora) {
        for (Agendamento a : agendamentos) {
            if (a.getSubservico().getIdSubservico() == subservico.getIdSubservico()
                    && a.getDataHora().equals(dataHora)
                    && !a.getStatus().equals(Agendamento.CANCELADO)) {
                return true;
            }
        }
        return false;
    }

    private static int contarAgendamentosDoServico(Servico servico) {
        int total = 0;
        for (Agendamento a : agendamentos) {
            if (a.getSubservico().getServico().getIdServico() == servico.getIdServico()) {
                total++;
            }
        }
        return total;
    }

    // ---------- leitura com validação ----------

    private static int lerInteiro(Scanner teclado, String mensagem, int minimo, int maximo) {
        while (true) {
            System.out.print(mensagem);
            try {
                int numero = Integer.parseInt(teclado.nextLine().trim());
                if (numero >= minimo && numero <= maximo) {
                    return numero;
                }
            } catch (NumberFormatException erro) {
                // cai na mensagem abaixo
            }
            System.out.println("Opção inválida: digite um número de " + minimo + " a " + maximo + ".");
        }
    }

    private static String lerCpf(Scanner teclado, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String cpf = teclado.nextLine().trim().replace(".", "").replace("-", "");
            if (cpf.matches("\\d{11}")) {
                return cpf;
            }
            System.out.println("CPF inválido: digite os 11 números.");
        }
    }

    private static LocalDate lerData(Scanner teclado, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            try {
                LocalDate data = LocalDate.parse(teclado.nextLine().trim(), FORMATO_DATA);
                if (!data.isAfter(LocalDate.now())) {
                    return data;
                }
                System.out.println("A data de nascimento não pode ser no futuro.");
            } catch (DateTimeParseException erro) {
                System.out.println("Data inválida: use o formato dd/mm/aaaa.");
            }
        }
    }

    private static LocalDateTime lerDataHora(Scanner teclado, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            try {
                LocalDateTime dataHora = LocalDateTime.parse(teclado.nextLine().trim(), FORMATO_DATA_HORA);
                if (dataHora.isAfter(LocalDateTime.now())) {
                    return dataHora;
                }
                System.out.println("O agendamento precisa ser para uma data futura.");
            } catch (DateTimeParseException erro) {
                System.out.println("Data/hora inválida: use o formato dd/mm/aaaa hh:mm.");
            }
        }
    }

    /**
     * Mesmos registros do script do banco si_agendamento (PI anterior).
     */
    private static void carregarDadosIniciais() {
        Servico detran = new Servico(1, "Detran", "Serviços relacionados a trânsito e veículos");
        Servico identidade = new Servico(2, "Identidade", "Emissão de carteiras de identidade (RG)");
        Servico naf = new Servico(3, "NAF", "Núcleo de Assistência às Famílias");
        Servico procon = new Servico(4, "Procon", "Defesa do consumidor e direitos");
        Servico social = new Servico(5, "Assistência Social", "Serviços de amparo social");
        servicos.add(detran);
        servicos.add(identidade);
        servicos.add(naf);
        servicos.add(procon);
        servicos.add(social);

        subservicos.add(new Subservico(1, detran, "Transferência de Veículos", 35));
        subservicos.add(new Subservico(2, identidade, "1ª Via RG", 20));
        subservicos.add(new Subservico(3, naf, "Emissão do CIPTEA", 40));
        subservicos.add(new Subservico(4, procon, "Abertura de Reclamação", 45));
        subservicos.add(new Subservico(5, naf, "Carteira de Visita Social", 25));

        Cidadao carlos = new Cidadao(1, "11111111111", "Carlos Alberto Silva", LocalDate.of(1985, 5, 20), null);
        cidadaos.add(carlos);
        cidadaos.add(new Cidadao(2, "22222222222", "Mariana Souza", LocalDate.of(1990, 10, 15), null));
        cidadaos.add(new Cidadao(3, "33333333333", "Roberto Alves", LocalDate.of(1978, 2, 10), null));
        cidadaos.add(new Cidadao(4, "44444444444", "Enzo Silva", LocalDate.of(2015, 8, 30), carlos));
        cidadaos.add(new Cidadao(5, "55555555555", "Fernanda Lima", LocalDate.of(1995, 12, 5), null));
    }
}
