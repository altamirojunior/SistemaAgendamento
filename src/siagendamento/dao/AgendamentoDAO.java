package siagendamento.dao;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import siagendamento.modelo.Agendamento;

/**
 * Acesso aos agendamentos (tabela agendamento).
 */
public class AgendamentoDAO {

    /**
     * RF003/RF004: grava o agendamento já com a senha gerada.
     */
    public boolean inserir(Agendamento agendamento) {
        int numero = contarPorServico(agendamento.getSubservico().getServico().getIdServico()) + 1;
        agendamento.gerarSenha(numero);
        agendamento.setIdAgendamento(BancoSimulado.proximoAgendamento++);
        BancoSimulado.agendamentos.add(agendamento);
        return true;
    }

    /**
     * RN03: o horário está ocupado se já existe agendamento não cancelado no mesmo subserviço.
     */
    public boolean horarioOcupado(int idSubservico, LocalDateTime dataHora) {
        for (Agendamento a : BancoSimulado.agendamentos) {
            if (a.getSubservico().getIdSubservico() == idSubservico && a.getDataHora().equals(dataHora)
                    && !a.getStatus().equals(Agendamento.CANCELADO)) {
                return true;
            }
        }
        return false;
    }

    /**
     * RF005: agendamentos de uma data, em ordem de horário. idServico 0 traz todos os serviços.
     */
    public ArrayList<Agendamento> listarPorData(LocalDate data, int idServico) {
        ArrayList<Agendamento> lista = new ArrayList<>();
        for (Agendamento a : BancoSimulado.agendamentos) {
            boolean mesmaData = a.getDataHora().toLocalDate().equals(data);
            boolean mesmoServico = idServico == 0 || a.getSubservico().getServico().getIdServico() == idServico;
            if (mesmaData && mesmoServico) {
                lista.add(a);
            }
        }
        // ordena pelo horário (ordenação por inserção, como visto em estruturas de dados)
        for (int i = 1; i < lista.size(); i++) {
            Agendamento atual = lista.get(i);
            int j = i - 1;
            while (j >= 0 && lista.get(j).getDataHora().isAfter(atual.getDataHora())) {
                lista.set(j + 1, lista.get(j));
                j--;
            }
            lista.set(j + 1, atual);
        }
        return lista;
    }

    public boolean atualizarStatus(int idAgendamento, String status) {
        for (Agendamento a : BancoSimulado.agendamentos) {
            if (a.getIdAgendamento() == idAgendamento) {
                a.setStatus(status);
                return true;
            }
        }
        return false;
    }

    public int contarPorServico(int idServico) {
        int total = 0;
        for (Agendamento a : BancoSimulado.agendamentos) {
            if (a.getSubservico().getServico().getIdServico() == idServico) {
                total++;
            }
        }
        return total;
    }

    /**
     * Para a barra de resumo do menu: total do dia ou só os de um status ("" = todos).
     */
    public int contarDoDia(LocalDate data, String status) {
        int total = 0;
        for (Agendamento a : BancoSimulado.agendamentos) {
            if (a.getDataHora().toLocalDate().equals(data) && (status.isEmpty() || a.getStatus().equals(status))) {
                total++;
            }
        }
        return total;
    }
}
