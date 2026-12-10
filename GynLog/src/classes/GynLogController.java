package classes;

import bancodedados.MockBancoDados;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.swing.JOptionPane;
import persistencia.PersistenciaCSV;

public class GynLogController {

    private List<Veiculo> veiculos;
    private List<Movimentacao> movimentacoes;
    private List<CategoriaPrincipal> categorias;
    private List<TipoDespesa> tiposDeDespesa;
    private List<Usuario> usuarios;
    
    private final PersistenciaCSV persistencia;

    public GynLogController() {
        this.persistencia = new PersistenciaCSV();
        try {
            // Se qualquer um dos arquivos de dados estiver faltando, recria todos do zero.
            if (!persistencia.existemTodosOsArquivos()) {
                // Apaga os arquivos restantes para garantir um estado limpo
                new File("usuarios.csv").delete();
                new File("categorias.csv").delete();
                new File("tipos_despesa.csv").delete();
                new File("veiculos.csv").delete();
                new File("movimentacoes.csv").delete();
                
                // Primeira execução: cria dados padrão e salva nos arquivos
                inicializarDadosPadrao();
                salvarTodosOsDados();
            } else {
                
                // Carrega dados dos arquivos CSV
                this.usuarios = persistencia.carregarUsuarios();
                this.categorias = persistencia.carregarCategorias();
                this.tiposDeDespesa = persistencia.carregarTiposDespesa(this.categorias);
                this.veiculos = persistencia.carregarVeiculos();
                this.movimentacoes = persistencia.carregarMovimentacoes(this.veiculos, this.tiposDeDespesa);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Erro crítico ao ler ou escrever nos arquivos de dados:\n" + e.getMessage(), "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
            System.exit(1); // Fecha a aplicação em caso de erro crítico de I/O.
        }
    }
    
    private void inicializarDadosPadrao() {
        this.categorias = new ArrayList<>();
        this.tiposDeDespesa = new ArrayList<>();
        
        // RF009: As 6 categorias padrão
        // RNF006: Restrição Excluir Categoria de Despesa - As categorias são fixas e inicializadas aqui. Não há tela para gerenciá-las.
        CategoriaPrincipal catCombustivel = new CategoriaPrincipal(1, "Combustível e Rodagem");
        CategoriaPrincipal catManutencao = new CategoriaPrincipal(2, "Manutenção e Reparos");
        CategoriaPrincipal catDocumentacao = new CategoriaPrincipal(3, "Documentação e Impostos");
        CategoriaPrincipal catSeguro = new CategoriaPrincipal(4, "Seguro");
        CategoriaPrincipal catDesvalorizacao = new CategoriaPrincipal(5, "Desvalorização / Custo de Aquisição");
        CategoriaPrincipal catMultas = new CategoriaPrincipal(6, "Multas");
        
        this.categorias.add(catCombustivel);
        this.categorias.add(catManutencao);
        this.categorias.add(catDocumentacao);
        this.categorias.add(catSeguro);
        this.categorias.add(catDesvalorizacao);
        this.categorias.add(catMultas);
        

        // RF020: 20 usuários iniciais
        this.usuarios = MockBancoDados.getUsuariosIniciais();
        
        // Inicia listas vazias
        this.veiculos = new ArrayList<>();
        this.movimentacoes = new ArrayList<>();
    }
    
    private void salvarTodosOsDados() throws IOException {
        persistencia.salvarUsuarios(usuarios);
        persistencia.salvarCategorias(categorias);
        persistencia.salvarTiposDespesa(tiposDeDespesa);
        persistencia.salvarVeiculos(veiculos);
        persistencia.salvarMovimentacoes(movimentacoes);
    }
    
    // --- MÉTODOS MODIFICADOS PARA PERSISTIR ---

    // RF001: Cadastro de Veículo
    public boolean cadastrarVeiculo(Veiculo v) {
        if (findVeiculoByPlaca(v.getPlaca()).isPresent()) {
            JOptionPane.showMessageDialog(null, "Já existe um veículo cadastrado com esta placa.", "Erro de Cadastro", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        this.veiculos.add(v);
        try {
            persistencia.salvarVeiculos(this.veiculos);
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Erro ao salvar veículo: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    // RF003: Alterar Veículo
    public boolean atualizarVeiculo(String placaOriginal, Veiculo veiculoAtualizado) {
        Optional<Veiculo> veiculoOpt = findVeiculoByPlaca(placaOriginal);
        if (veiculoOpt.isPresent()) {
            Veiculo veiculoExistente = veiculoOpt.get();
            veiculoExistente.setPlaca(veiculoAtualizado.getPlaca());
            veiculoExistente.setMarca(veiculoAtualizado.getMarca());
            veiculoExistente.setModelo(veiculoAtualizado.getModelo());
            veiculoExistente.setCor(veiculoAtualizado.getCor());
            veiculoExistente.setAnoFabricacao(veiculoAtualizado.getAnoFabricacao());
            veiculoExistente.setAtivo(veiculoAtualizado.isAtivo());
            try {
                persistencia.salvarVeiculos(this.veiculos);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Erro ao salvar veículo: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
            return true;
        }
        return false;
    }

    // RF005: Mudar Status Veículo
    public boolean setVeiculoStatus(String placa, boolean status) {
        Optional<Veiculo> veiculoOpt = findVeiculoByPlaca(placa);
        if (veiculoOpt.isPresent()) {
            veiculoOpt.get().setAtivo(status);
            try {
                persistencia.salvarVeiculos(this.veiculos);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Erro ao salvar veículo: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
            return true;
        }
        return false;
    }

    // RF002: Excluir Veículo
    // RNF008: Restrição Excluir Veículo
    public String excluirVeiculoSeNaoTiverDespesas(String placa) {
        boolean temDespesas = this.movimentacoes.stream()
            .anyMatch(m -> m.getVeiculo().getPlaca().equalsIgnoreCase(placa));

        if (temDespesas) {
            return "Não é possível excluir este veículo, pois ele possui despesas vinculadas.";
        }
        
        // Se não houver despesas, procede com a exclusão permanente
        boolean removed = this.veiculos.removeIf(v -> v.getPlaca().equalsIgnoreCase(placa));
        
        if (removed) {
            try {
                persistencia.salvarVeiculos(this.veiculos); // Salva a lista sem o veículo
                return "Veículo excluído com sucesso!";
            } catch (IOException e) {
               
                JOptionPane.showMessageDialog(null, "Erro ao salvar a exclusão do veículo: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
                return "Ocorreu um erro ao salvar o arquivo após a exclusão.";
            }
        } else {
            return "Erro: Veículo não encontrado para exclusão.";
        }
    }

    // RF011: Registrar Despesa
    public void registrarDespesa(Movimentacao m) {
        this.movimentacoes.add(m);
        try {
            persistencia.salvarMovimentacoes(this.movimentacoes);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Erro ao registrar despesa: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // RF012: Editar Despesa
    public boolean updateMovimentacao(int id, double novoValor, String novaObservacao) {
        Optional<Movimentacao> movOpt = findMovimentacaoById(id);
        if (movOpt.isPresent()) {
            Movimentacao mov = movOpt.get();
            mov.setValor(novoValor);
            mov.setObservacao(novaObservacao);
            try {
                persistencia.salvarMovimentacoes(this.movimentacoes);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Erro ao alterar despesa: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
            return true;
        }
        return false;
    }
    
    public boolean deleteMovimentacao(int id) {
        boolean removed = this.movimentacoes.removeIf(m -> m.getId() == id);
        if (removed) {
            try {
                persistencia.salvarMovimentacoes(this.movimentacoes);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Erro ao salvar exclusão de despesa: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
        return removed;
    }
    
    public boolean existsTipoDespesa(CategoriaPrincipal categoria, String descricao) {
        return tiposDeDespesa.stream()
                .anyMatch(td -> td.getCategoria().getId() == categoria.getId() &&
                                td.getDescricao().equalsIgnoreCase(descricao));
    }

    // RF006: Tipo de informação da Despesa
    public boolean addTipoDespesa(TipoDespesa td) {
        if (existsTipoDespesa(td.getCategoria(), td.getDescricao())) {
            JOptionPane.showMessageDialog(null, "Já existe um tipo de despesa com esta categoria e descrição.", "Erro de Cadastro", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        int proximoId = tiposDeDespesa.stream().mapToInt(TipoDespesa::getId).max().orElse(0) + 1;
        td.setId(proximoId);
        this.tiposDeDespesa.add(td);
        try {
            persistencia.salvarTiposDespesa(this.tiposDeDespesa);
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Erro ao salvar tipo de despesa: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    // RNF009: Restrição Excluir Despesa
    private boolean isTipoDespesaEmUso(int id) {
        return this.movimentacoes.stream().anyMatch(m -> m.getTipo().getId() == id);
    }

    // RF007: Alterar Tipo de Despesas
    public String updateTipoDespesa(TipoDespesa tdAtualizado) {
        if (isTipoDespesaEmUso(tdAtualizado.getId())) {
            return "Este tipo de despesa não pode ser alterado, pois já está em uso.";
        }
        Optional<TipoDespesa> tipoOpt = findTipoDespesaById(tdAtualizado.getId());
        if(tipoOpt.isPresent()){
            TipoDespesa tipoExistente = tipoOpt.get();
            tipoExistente.setDescricao(tdAtualizado.getDescricao());
            tipoExistente.setCategoria(tdAtualizado.getCategoria());
            try {
                persistencia.salvarTiposDespesa(this.tiposDeDespesa);
                return "Tipo de despesa alterado com sucesso!";
            } catch (IOException e) {
                return "Erro ao salvar o tipo de despesa: " + e.getMessage();
            }
        }
        return "Erro: Tipo de despesa não encontrado.";
    }
    
    // RF008: Excluir Tipo de Despesas
    // RNF009: Restrição Excluir Despesa
    public String deleteTipoDespesa(int id) {
        if (isTipoDespesaEmUso(id)) {
            return "Este tipo de despesa não pode ser excluído, pois já está em uso.";
        }
        boolean removed = this.tiposDeDespesa.removeIf(td -> td.getId() == id);
        if(removed) {
            try {
                persistencia.salvarTiposDespesa(this.tiposDeDespesa);
                return "Tipo de despesa excluído com sucesso!";
            } catch (IOException e) {
                return "Erro ao salvar a exclusão do tipo de despesa: " + e.getMessage();
            }
        }
        return "Erro: Tipo de despesa não encontrado para exclusão.";
    }

    // --- MÉTODOS DE CONSULTA (NÃO PRECISAM PERSISTIR) ---
    
    // RF004: Consultar Veículo
    public Optional<Veiculo> findVeiculoByPlaca(String placa) {
        return veiculos.stream()
                .filter(v -> v.getPlaca().equalsIgnoreCase(placa))
                .findFirst();
    }
    
    // RF013: Relatório de despesa Por Veículo
    public List<Movimentacao> findMovimentacoesByVeiculo(String placa) {
        return movimentacoes.stream()
                .filter(m -> m.getVeiculo().getPlaca().equalsIgnoreCase(placa))
                .collect(Collectors.toList());
    }
    
    public Optional<Movimentacao> findMovimentacaoById(int id){
        return movimentacoes.stream().filter(m -> m.getId() == id).findFirst();
    }
    
    public Optional<TipoDespesa> findTipoDespesaById(int id) {
        return tiposDeDespesa.stream().filter(td -> td.getId() == id).findFirst();
    }
    
    // RF019: Login
    public boolean realizarLogin(String user, String pass) {
        return usuarios.stream().anyMatch(u -> u.getLogin().equalsIgnoreCase(user) && u.validarSenha(pass));
    }

    // RF016: Relatório Veículos Inativos
    public List<Veiculo> listarVeiculosInativos() {
        return veiculos.stream()
                .filter(v -> !v.isAtivo())
                .collect(Collectors.toList());
    }

    // RF014: Relatório Total Frota
    public double totalCombustivelMes(int mes, int ano) {
        return movimentacoes.stream()
                .filter(m -> {
                    String[] dataSplit = m.getData().split("/");
                    return Integer.parseInt(dataSplit[1]) == mes && Integer.parseInt(dataSplit[2]) == ano;
                })
                .filter(m -> m.getTipo().getCategoria().getNome().equalsIgnoreCase("Combustível e Rodagem"))
                .mapToDouble(Movimentacao::getValor)
                .sum();
    }

    // RF017: Relatório Multas
    public List<Movimentacao> relatorioMultas(int ano) {
        return movimentacoes.stream()
                .filter(m -> Integer.parseInt(m.getData().split("/")[2]) == ano)
                .filter(m -> m.getTipo().getCategoria().getNome().equalsIgnoreCase("Multas"))
                .collect(Collectors.toList());
    }
    
    // RF015: Método específico para relatório de IPVA
    public List<Movimentacao> getDespesasIpvaPorAno(int ano) {
        return movimentacoes.stream()
                .filter(m -> Integer.parseInt(m.getData().split("/")[2]) == ano)
                .filter(m -> m.getTipo().getDescricao().equalsIgnoreCase("IPVA"))
                .collect(Collectors.toList());
    }

    // --- GETTERS ---

    public List<Veiculo> getVeiculos() { return veiculos; }
    public List<Movimentacao> getMovimentacoes() { return movimentacoes; }
    public List<CategoriaPrincipal> getCategorias() { return categorias; }
    public List<TipoDespesa> getTiposDeDespesa() { return tiposDeDespesa; }
    public List<Usuario> getUsuarios() { return usuarios; }
}