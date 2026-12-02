package siagendamento.dao;

import java.util.ArrayList;
import siagendamento.modelo.Servico;
import siagendamento.modelo.Subservico;

/**
 * Acesso aos serviços (tabela servico).
 */
public class ServicoDAO {

    public ArrayList<Servico> listar() {
        return new ArrayList<>(BancoSimulado.servicos);
    }

    public boolean inserir(Servico servico) {
        servico.setIdServico(BancoSimulado.proximoServico++);
        BancoSimulado.servicos.add(servico);
        return true;
    }

    public boolean atualizar(Servico servico) {
        for (Servico s : BancoSimulado.servicos) {
            if (s.getIdServico() == servico.getIdServico()) {
                s.setNome(servico.getNome());
                s.setDescricao(servico.getDescricao());
                return true;
            }
        }
        return false;
    }

    public boolean excluir(int idServico) {
        for (int i = 0; i < BancoSimulado.servicos.size(); i++) {
            if (BancoSimulado.servicos.get(i).getIdServico() == idServico) {
                BancoSimulado.servicos.remove(i);
                return true;
            }
        }
        return false;
    }

    /**
     * Um serviço com subserviços não pode ser excluído (chave estrangeira).
     */
    public boolean temSubservicos(int idServico) {
        for (Subservico s : BancoSimulado.subservicos) {
            if (s.getServico().getIdServico() == idServico) {
                return true;
            }
        }
        return false;
    }
}
