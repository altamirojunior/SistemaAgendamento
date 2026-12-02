package siagendamento.modelo;

/**
 * Atendimento específico dentro de um serviço (ex.: "1ª Via RG" dentro de Identidade).
 */
public class Subservico {

    private int idSubservico;
    private Servico servico;
    private String nome;
    private int tempoEstimado; // em minutos

    public Subservico() {
    }

    public Subservico(int idSubservico, Servico servico, String nome, int tempoEstimado) {
        this.idSubservico = idSubservico;
        this.servico = servico;
        this.nome = nome;
        this.tempoEstimado = tempoEstimado;
    }

    public int getIdSubservico() {
        return idSubservico;
    }

    public void setIdSubservico(int idSubservico) {
        this.idSubservico = idSubservico;
    }

    public Servico getServico() {
        return servico;
    }

    public void setServico(Servico servico) {
        this.servico = servico;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getTempoEstimado() {
        return tempoEstimado;
    }

    public void setTempoEstimado(int tempoEstimado) {
        this.tempoEstimado = tempoEstimado;
    }

    @Override
    public String toString() {
        return nome;
    }
}
