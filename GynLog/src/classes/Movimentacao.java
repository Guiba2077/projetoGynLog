package classes;

// RF011: Registrar Despesa
public class Movimentacao {

    private int id;
    private String data; // Formato "dd/MM/yyyy"
    private double valor;
    private String observacao;
    private Veiculo veiculo;
    private TipoDespesa tipo;

    public Movimentacao(int id, String data, double valor, String observacao, Veiculo veiculo, TipoDespesa tipo) {
        this.id = id;
        this.data = data;
        this.valor = valor;
        this.observacao = observacao;
        this.veiculo = veiculo;
        this.tipo = tipo;
    }
    
    public Movimentacao(){}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public void setVeiculo(Veiculo veiculo) {
        this.veiculo = veiculo;
    }

    public TipoDespesa getTipo() {
        return tipo;
    }

    public void setTipo(TipoDespesa tipo) {
        this.tipo = tipo;
    }
}
