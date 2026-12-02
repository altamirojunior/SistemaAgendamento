package siagendamento.dao;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import siagendamento.modelo.Agendamento;
import siagendamento.modelo.Cidadao;
import siagendamento.modelo.Servico;
import siagendamento.modelo.Subservico;
import siagendamento.modelo.Usuario;

/**
 * Etapa 3: simula o banco de dados com listas na memória, para as telas funcionarem
 * antes da conexão com o MySQL (Etapa 4). Os registros são os mesmos do script si_agendamento.
 */
public class BancoSimulado {

    static ArrayList<Servico> servicos = new ArrayList<>();
    static ArrayList<Subservico> subservicos = new ArrayList<>();
    static ArrayList<Cidadao> cidadaos = new ArrayList<>();
    static ArrayList<Agendamento> agendamentos = new ArrayList<>();
    static ArrayList<Usuario> usuarios = new ArrayList<>();

    static int proximoServico = 1;
    static int proximoSubservico = 1;
    static int proximoCidadao = 1;
    static int proximoAgendamento = 1;

    static {
        Servico detran = new Servico(proximoServico++, "Detran", "Serviços relacionados a trânsito e veículos");
        Servico identidade = new Servico(proximoServico++, "Identidade", "Emissão de carteiras de identidade (RG)");
        Servico naf = new Servico(proximoServico++, "NAF", "Núcleo de Assistência às Famílias");
        Servico procon = new Servico(proximoServico++, "Procon", "Defesa do consumidor e direitos");
        Servico social = new Servico(proximoServico++, "Assistência Social", "Serviços de amparo social");
        servicos.add(detran);
        servicos.add(identidade);
        servicos.add(naf);
        servicos.add(procon);
        servicos.add(social);

        Subservico transferencia = new Subservico(proximoSubservico++, detran, "Transferência de Veículos", 35);
        Subservico rg = new Subservico(proximoSubservico++, identidade, "1ª Via RG", 20);
        Subservico ciptea = new Subservico(proximoSubservico++, naf, "Emissão do CIPTEA", 40);
        Subservico reclamacao = new Subservico(proximoSubservico++, procon, "Abertura de Reclamação", 45);
        Subservico visita = new Subservico(proximoSubservico++, naf, "Carteira de Visita Social", 25);
        subservicos.add(transferencia);
        subservicos.add(rg);
        subservicos.add(ciptea);
        subservicos.add(reclamacao);
        subservicos.add(visita);

        Cidadao carlos = new Cidadao(proximoCidadao++, "11111111111", "Carlos Alberto Silva", LocalDate.of(1985, 5, 20), null);
        Cidadao mariana = new Cidadao(proximoCidadao++, "22222222222", "Mariana Souza", LocalDate.of(1990, 10, 15), null);
        Cidadao roberto = new Cidadao(proximoCidadao++, "33333333333", "Roberto Alves", LocalDate.of(1978, 2, 10), null);
        Cidadao enzo = new Cidadao(proximoCidadao++, "44444444444", "Enzo Silva", LocalDate.of(2015, 8, 30), carlos);
        Cidadao fernanda = new Cidadao(proximoCidadao++, "55555555555", "Fernanda Lima", LocalDate.of(1995, 12, 5), null);
        cidadaos.add(carlos);
        cidadaos.add(mariana);
        cidadaos.add(roberto);
        cidadaos.add(enzo);
        cidadaos.add(fernanda);

        // agendamentos de hoje, para a fila do dia já ter movimento
        LocalDate hoje = LocalDate.now();
        agendar(carlos, transferencia, hoje.atTime(LocalTime.of(9, 0)), "DET-001", Agendamento.CONFIRMADO);
        agendar(mariana, rg, hoje.atTime(LocalTime.of(9, 30)), "IDE-001", Agendamento.PENDENTE);
        agendar(enzo, ciptea, hoje.atTime(LocalTime.of(10, 0)), "NAF-001", Agendamento.CONFIRMADO);
        agendar(roberto, reclamacao, hoje.atTime(LocalTime.of(10, 30)), "PRO-001", Agendamento.PENDENTE);
        agendar(fernanda, visita, hoje.atTime(LocalTime.of(11, 0)), "NAF-002", Agendamento.CONFIRMADO);

        // usuários de teste do sistema
        usuarios.add(new Usuario(1, "Maria Oliveira", "maria", "maria123", Usuario.ATENDENTE));
        usuarios.add(new Usuario(2, "João Pereira", "joao", "joao123", Usuario.GERENTE));
    }

    private static void agendar(Cidadao c, Subservico s, java.time.LocalDateTime dataHora, String senha, String status) {
        Agendamento a = new Agendamento(c, s, dataHora);
        a.setIdAgendamento(proximoAgendamento++);
        a.setSenhaGerada(senha);
        a.setStatus(status);
        agendamentos.add(a);
    }
}
