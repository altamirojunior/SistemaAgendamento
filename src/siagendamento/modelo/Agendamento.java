package siagendamento.modelo;

import java.time.LocalDateTime;

/**
 * Liga um cidadão a um subserviço numa data e hora e guarda a senha do atendimento.
 * É a tabela associativa da relação N para M entre Cidadao e Subservico.
 */
public class Agendamento {

    public static final String PENDENTE = "pendente";
    public static final String CONFIRMADO = "confirmado";
    public static final String CANCELADO = "cancelado";
    public static final String CONCLUIDO = "concluido";

    private int idAgendamento;
    private Cidadao cidadao;
    private Subservico subservico;
    private LocalDateTime dataHora;
    private String senhaGerada;
    private String status;

    public Agendamento() {
        this.status = PENDENTE;
    }

    public Agendamento(Cidadao cidadao, Subservico subservico, LocalDateTime dataHora) {
        this.cidadao = cidadao;
        this.subservico = subservico;
        this.dataHora = dataHora;
        this.status = PENDENTE;
    }

    /**
     * RF004: monta a senha com o prefixo do serviço e um número de 3 dígitos.
     * Ex.: o 1º agendamento do Detran recebe "DET-001".
     */
    public String gerarSenha(int numero) {
        String prefixo = subservico.getServico().getPrefixoSenha();
        senhaGerada = prefixo + "-" + String.format("%03d", numero);
        return senhaGerada;
    }

    public int getIdAgendamento() {
        return idAgendamento;
    }

    public void setIdAgendamento(int idAgendamento) {
        this.idAgendamento = idAgendamento;
    }

    public Cidadao getCidadao() {
        return cidadao;
    }

    public void setCidadao(Cidadao cidadao) {
        this.cidadao = cidadao;
    }

    public Subservico getSubservico() {
        return subservico;
    }

    public void setSubservico(Subservico subservico) {
        this.subservico = subservico;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public String getSenhaGerada() {
        return senhaGerada;
    }

    public void setSenhaGerada(String senhaGerada) {
        this.senhaGerada = senhaGerada;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
