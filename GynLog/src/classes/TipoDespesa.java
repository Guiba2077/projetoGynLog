package classes;

// RF006: Tipo de informação da Despesa
public class TipoDespesa {

    private int id;
    private String descricao;
    private CategoriaPrincipal categoria;

    public TipoDespesa(int id, String descricao, CategoriaPrincipal categoria) {
        this.id = id;
        this.descricao = descricao;
        this.categoria = categoria;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public CategoriaPrincipal getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaPrincipal categoria) {
        this.categoria = categoria;
    }
}
