package persistencia;

import classes.CategoriaPrincipal;
import classes.Movimentacao;
import classes.TipoDespesa;
import classes.Usuario;
import classes.Veiculo;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PersistenciaCSV {

    private static final String USUARIOS_FILE = "usuarios.csv";
    private static final String CATEGORIAS_FILE = "categorias.csv";
    private static final String TIPOS_DESPESA_FILE = "tipos_despesa.csv";
    private static final String VEICULOS_FILE = "veiculos.csv";
    private static final String MOVIMENTACOES_FILE = "movimentacoes.csv";

    // --- Métodos de Verificação ---
    public boolean existeArquivoUsuarios() {
        return new File(USUARIOS_FILE).exists();
    }

    public boolean existemTodosOsArquivos() {
        return new File(USUARIOS_FILE).exists() &&
               new File(CATEGORIAS_FILE).exists() &&
               new File(TIPOS_DESPESA_FILE).exists() &&
               new File(VEICULOS_FILE).exists() &&
               new File(MOVIMENTACOES_FILE).exists();
    }

    // --- Métodos de Usuário ---
    // RF018: Exportação Dados
    // RF019: Login
    // RF020: Banco de Login
    public void salvarUsuarios(List<Usuario> usuarios) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USUARIOS_FILE))) {
            for (Usuario u : usuarios) {
                writer.write(u.getLogin() + "," + u.getSenha());
                writer.newLine();
            }
        }
    }

    public List<Usuario> carregarUsuarios() throws IOException {
        List<Usuario> usuarios = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(USUARIOS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    usuarios.add(new Usuario(parts[0].trim(), parts[1].trim()));
                }
            }
        }
        return usuarios;
    }

    // --- Métodos de Categoria e Tipo de Despesa ---
    public void salvarCategorias(List<CategoriaPrincipal> categorias) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CATEGORIAS_FILE))) {
            for (CategoriaPrincipal c : categorias) {
                writer.write(c.getId() + "," + c.getNome());
                writer.newLine();
            }
        }
    }

    // RF009: Categoria de Despesa
    public List<CategoriaPrincipal> carregarCategorias() throws IOException {
        List<CategoriaPrincipal> categorias = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(CATEGORIAS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    categorias.add(new CategoriaPrincipal(Integer.parseInt(parts[0]), parts[1]));
                }
            }
        }
        return categorias;
    }

    // RF006: Tipo de informação da Despesa
    // RF007: Alterar Tipo de Despesas
    // RF008: Excluir Tipo de Despesas
    // RF018: Exportação Dados
    public void salvarTiposDespesa(List<TipoDespesa> tipos) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TIPOS_DESPESA_FILE))) {
            for (TipoDespesa td : tipos) {
                writer.write(td.getId() + "," + td.getDescricao() + "," + td.getCategoria().getId());
                writer.newLine();
            }
        }
    }

    // RF010: Implementação IPVA
    // RNF007: Tipo de Despesa Multa - Este método carrega os dados do arquivo tipos_despesa.csv, que deve conter o tipo 'Multa' pré-cadastrado.
    public List<TipoDespesa> carregarTiposDespesa(List<CategoriaPrincipal> categorias) throws IOException {
        List<TipoDespesa> tipos = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(TIPOS_DESPESA_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    int catId = Integer.parseInt(parts[2]);
                    Optional<CategoriaPrincipal> catOpt = categorias.stream().filter(c -> c.getId() == catId).findFirst();
                    if (catOpt.isPresent()) {
                        tipos.add(new TipoDespesa(Integer.parseInt(parts[0]), parts[1], catOpt.get()));
                    }
                }
            }
        }
        return tipos;
    }
    
    // --- Métodos de Veículo ---
    // RF001: Cadastro de Veículo
    // RF002: Excluir Veículo
    // RF003: Alterar Veículo
    // RF004: Consultar Veículo
    // RF005: Mudar Status Veículo
    // RF018: Exportação Dados
    public void salvarVeiculos(List<Veiculo> veiculos) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(VEICULOS_FILE))) {
            for (Veiculo v : veiculos) {
                String[] data = {
                    String.valueOf(v.getId()), v.getPlaca(), v.getMarca(), v.getModelo(),
                    v.getCor(), String.valueOf(v.getAnoFabricacao()), String.valueOf(v.isAtivo())
                };
                writer.write(String.join(",", data));
                writer.newLine();
            }
        }
    }

    public List<Veiculo> carregarVeiculos() throws IOException {
        List<Veiculo> veiculos = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(VEICULOS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 7) {
                    veiculos.add(new Veiculo(
                        Integer.parseInt(parts[0]), parts[1], parts[2], parts[3],
                        parts[4], Integer.parseInt(parts[5]), Boolean.parseBoolean(parts[6])
                    ));
                }
            }
        }
        return veiculos;
    }
    
    // --- Métodos de Movimentacao ---
    // RF011: Registrar Despesa
    // RF012: Editar Despesa
    // RF018: Exportação Dados
    public void salvarMovimentacoes(List<Movimentacao> movimentacoes) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(MOVIMENTACOES_FILE))) {
            for (Movimentacao m : movimentacoes) {
                 String[] data = {
                    String.valueOf(m.getId()), m.getData(), String.valueOf(m.getValor()),
                    m.getObservacao().replace(",", ";"), // Substitui vírgulas por ponto-e-vírgula para não corromper o formato CSV
                    String.valueOf(m.getVeiculo().getId()), String.valueOf(m.getTipo().getId())
                };
                writer.write(String.join(",", data));
                writer.newLine();
            }
        }
    }
    
    public List<Movimentacao> carregarMovimentacoes(List<Veiculo> veiculos, List<TipoDespesa> tipos) throws IOException {
        List<Movimentacao> movimentacoes = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(MOVIMENTACOES_FILE))) {
            String line;
            while((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 6) {
                    int veiculoId = Integer.parseInt(parts[4]);
                    int tipoId = Integer.parseInt(parts[5]);
                    
                    Optional<Veiculo> vOpt = veiculos.stream().filter(v -> v.getId() == veiculoId).findFirst();
                    Optional<TipoDespesa> tdOpt = tipos.stream().filter(td -> td.getId() == tipoId).findFirst();

                    if(vOpt.isPresent() && tdOpt.isPresent()){
                         movimentacoes.add(new Movimentacao(
                            Integer.parseInt(parts[0]), parts[1], Double.parseDouble(parts[2]),
                            parts[3].replace(";", ","), vOpt.get(), tdOpt.get() // Reverte a substituição para restaurar as vírgulas originais
                        ));
                    }
                }
            }
        }
        return movimentacoes;
    }
}
