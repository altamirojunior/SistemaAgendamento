package siagendamento.modelo;

/**
 * Serviço público atendido na unidade (ex.: Detran, Identidade, Procon).
 * Cada serviço tem vários subserviços (relação 1 para N).
 */
public class Servico {

    private int idServico;
    private String nome;
    private String descricao;

    public Servico() {
    }

    public Servico(int idServico, String nome, String descricao) {
        this.idServico = idServico;
        this.nome = nome;
        this.descricao = descricao;
    }

    /**
     * Prefixo usado na senha do agendamento: as 3 primeiras letras do nome em maiúsculas.
     * Ex.: Detran gera "DET", Procon gera "PRO".
     */
    public String getPrefixoSenha() {
        if (nome.length() < 3) {
            return nome.toUpperCase();
        }
        return nome.substring(0, 3).toUpperCase();
    }

    public int getIdServico() {
        return idServico;
    }

    public void setIdServico(int idServico) {
        this.idServico = idServico;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    /**
     * O nome aparece direto nas listas e caixas de seleção das telas.
     */
    @Override
    public String toString() {
        return nome;
    }
}
