package classes;

// RF009: Categoria de Despesa
public class CategoriaPrincipal {

    private int id;
    private String nome;

    public CategoriaPrincipal(int id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    @Override
    public String toString() {
        return this.nome;
    }
}