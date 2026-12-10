package persistencia;

import java.util.List;

public interface IPersistenciaArquivo {

    /**
     * Salva uma lista genérica de objetos em algum meio de persistência (arquivo, etc.).
     * @param dados A lista de objetos a ser salva.
     */
    void salvarDados(List<Object> dados);

    /**
     * Carrega uma lista genérica de objetos do meio de persistência.
     * @return A lista de objetos carregada.
     */
    List<Object> carregarDados();
}