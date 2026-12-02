package siagendamento.dao;

import java.util.ArrayList;
import siagendamento.modelo.Agendamento;
import siagendamento.modelo.Cidadao;

/**
 * Acesso aos cidadãos (tabela cidadao).
 */
public class CidadaoDAO {

    /**
     * Pesquisa por parte do nome ou do CPF. Texto vazio traz todos.
     */
    public ArrayList<Cidadao> pesquisar(String texto) {
        ArrayList<Cidadao> lista = new ArrayList<>();
        String procurado = texto.trim().toLowerCase();
        String numeros = procurado.replaceAll("\\D", "");   // CPF digitado com ou sem ponto e traço
        for (Cidadao c : BancoSimulado.cidadaos) {
            if (c.getNomeCompleto().toLowerCase().contains(procurado)
                    || (!numeros.isEmpty() && c.getCpf().contains(numeros))) {
                lista.add(c);
            }
        }
        return lista;
    }

    public Cidadao buscarPorCpf(String cpf) {
        for (Cidadao c : BancoSimulado.cidadaos) {
            if (c.getCpf().equals(cpf)) {
                return c;
            }
        }
        return null;
    }

    public boolean inserir(Cidadao cidadao) {
        cidadao.setIdCidadao(BancoSimulado.proximoCidadao++);
        BancoSimulado.cidadaos.add(cidadao);
        return true;
    }

    public boolean atualizar(Cidadao cidadao) {
        for (Cidadao c : BancoSimulado.cidadaos) {
            if (c.getIdCidadao() == cidadao.getIdCidadao()) {
                c.setCpf(cidadao.getCpf());
                c.setNomeCompleto(cidadao.getNomeCompleto());
                c.setDataNascimento(cidadao.getDataNascimento());
                c.setResponsavel(cidadao.getResponsavel());
                return true;
            }
        }
        return false;
    }

    public boolean excluir(int idCidadao) {
        for (int i = 0; i < BancoSimulado.cidadaos.size(); i++) {
            if (BancoSimulado.cidadaos.get(i).getIdCidadao() == idCidadao) {
                BancoSimulado.cidadaos.remove(i);
                return true;
            }
        }
        return false;
    }

    /**
     * Não pode excluir quem tem agendamentos ou é responsável por um menor.
     */
    public boolean temVinculos(int idCidadao) {
        for (Agendamento a : BancoSimulado.agendamentos) {
            if (a.getCidadao().getIdCidadao() == idCidadao) {
                return true;
            }
        }
        for (Cidadao c : BancoSimulado.cidadaos) {
            if (c.getResponsavel() != null && c.getResponsavel().getIdCidadao() == idCidadao) {
                return true;
            }
        }
        return false;
    }
}
