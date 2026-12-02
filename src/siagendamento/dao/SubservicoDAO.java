package siagendamento.dao;

import java.util.ArrayList;
import siagendamento.modelo.Agendamento;
import siagendamento.modelo.Subservico;

/**
 * Acesso aos subserviços (tabela subservico).
 */
public class SubservicoDAO {

    /**
     * RF002: só os subserviços do serviço escolhido.
     */
    public ArrayList<Subservico> listarPorServico(int idServico) {
        ArrayList<Subservico> lista = new ArrayList<>();
        for (Subservico s : BancoSimulado.subservicos) {
            if (s.getServico().getIdServico() == idServico) {
                lista.add(s);
            }
        }
        return lista;
    }

    public boolean inserir(Subservico subservico) {
        subservico.setIdSubservico(BancoSimulado.proximoSubservico++);
        BancoSimulado.subservicos.add(subservico);
        return true;
    }

    public boolean atualizar(Subservico subservico) {
        for (Subservico s : BancoSimulado.subservicos) {
            if (s.getIdSubservico() == subservico.getIdSubservico()) {
                s.setNome(subservico.getNome());
                s.setTempoEstimado(subservico.getTempoEstimado());
                return true;
            }
        }
        return false;
    }

    public boolean excluir(int idSubservico) {
        for (int i = 0; i < BancoSimulado.subservicos.size(); i++) {
            if (BancoSimulado.subservicos.get(i).getIdSubservico() == idSubservico) {
                BancoSimulado.subservicos.remove(i);
                return true;
            }
        }
        return false;
    }

    /**
     * Um subserviço que já tem agendamentos não pode ser excluído.
     */
    public boolean temAgendamentos(int idSubservico) {
        for (Agendamento a : BancoSimulado.agendamentos) {
            if (a.getSubservico().getIdSubservico() == idSubservico) {
                return true;
            }
        }
        return false;
    }
}
