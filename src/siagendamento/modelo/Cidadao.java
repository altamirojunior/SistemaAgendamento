package siagendamento.modelo;

import java.time.LocalDate;
import java.time.Period;

/**
 * Pessoa atendida na unidade. Menor de idade precisa de um responsável,
 * que também é um cidadão cadastrado (autorrelacionamento).
 */
public class Cidadao {

    public static final int MAIORIDADE = 18;

    private int idCidadao;
    private String cpf;
    private String nomeCompleto;
    private LocalDate dataNascimento;
    private Cidadao responsavel;

    public Cidadao() {
    }

    public Cidadao(int idCidadao, String cpf, String nomeCompleto, LocalDate dataNascimento, Cidadao responsavel) {
        this.idCidadao = idCidadao;
        this.cpf = cpf;
        this.nomeCompleto = nomeCompleto;
        this.dataNascimento = dataNascimento;
        this.responsavel = responsavel;
    }

    /**
     * Idade em anos completos na data de hoje.
     */
    public int calcularIdade() {
        return Period.between(dataNascimento, LocalDate.now()).getYears();
    }

    public boolean isMenorDeIdade() {
        return calcularIdade() < MAIORIDADE;
    }

    /**
     * Regra do RF001: menor de idade só pode ser cadastrado e agendado
     * se tiver um responsável maior de idade.
     */
    public boolean temResponsavelValido() {
        if (!isMenorDeIdade()) {
            return true;
        }
        return responsavel != null && !responsavel.isMenorDeIdade();
    }

    public int getIdCidadao() {
        return idCidadao;
    }

    public void setIdCidadao(int idCidadao) {
        this.idCidadao = idCidadao;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public void setNomeCompleto(String nomeCompleto) {
        this.nomeCompleto = nomeCompleto;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public Cidadao getResponsavel() {
        return responsavel;
    }

    public void setResponsavel(Cidadao responsavel) {
        this.responsavel = responsavel;
    }

    @Override
    public String toString() {
        return nomeCompleto + " (CPF " + cpf + ")";
    }
}
