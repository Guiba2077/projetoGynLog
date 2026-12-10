package visao;

import classes.GynLogController;
import classes.Movimentacao;
import classes.TipoDespesa;
import classes.Veiculo;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Optional;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class TelaVincularDespesa extends javax.swing.JFrame {

    private GynLogController controller;
    private TelaPrincipal telaPrincipal;

    // RF011: Registrar Despesa
    // RF012: Editar Despesa
    public TelaVincularDespesa(GynLogController controller, TelaPrincipal telaPrincipal) {
        this.controller = controller;
        this.telaPrincipal = telaPrincipal;
        initComponents();
        jFormattedTextField2.setFocusLostBehavior(javax.swing.JFormattedTextField.PERSIST);
        jFormattedTextField3.setFocusLostBehavior(javax.swing.JFormattedTextField.PERSIST);
        getContentPane().setBackground(new java.awt.Color(248, 250, 252));
        this.setLocationRelativeTo(telaPrincipal);
        this.setDefaultCloseOperation(javax.swing.JFrame.DISPOSE_ON_CLOSE);
        
        configurarTela();
    }
    
    private void configurarTela(){
        jPanel2.setVisible(true); 
        popularTabelaTiposDespesa();
        aplicarFormatadores();
        centralizarTabelas();
        
        jTable1.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && jTable1.getSelectedRow() != -1) {
                int selectedRow = jTable1.getSelectedRow();

                // Popula o campo Código do Vínculo
                Object idObj = jTable1.getValueAt(selectedRow, 0);
                if (idObj != null) {
                    jTextField5.setText(idObj.toString());
                }

                // Popula o campo Valor
                Object valorObj = jTable1.getValueAt(selectedRow, 2);
                if (valorObj != null) {
                    // Limpa a formatação de moeda para editar o valor.
                    String valorSemMoeda = valorObj.toString().replaceAll("[^0-9,.]", "").trim();
                    jFormattedTextField3.setText(valorSemMoeda);
                }
            }
        });
    }
    
    private void centralizarTabelas() {
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        
        for (int i = 0; i < jTable1.getColumnCount(); i++) {
            jTable1.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        for (int i = 0; i < jTable2.getColumnCount(); i++) {
            jTable2.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }
    
    private void aplicarFormatadores() {
        try {
            jFormattedTextField1.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.MaskFormatter("##/##/####")));
            // Aplica máscara de placa no campo superior (Vincular)
            jFormattedTextField4.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.MaskFormatter("UUU-####")));
            // Aplica máscara de placa no campo inferior (Buscar)
            jFormattedTextField5.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.MaskFormatter("UUU-####")));
        } catch (java.text.ParseException ex) {
            ex.printStackTrace();
        }
    }

    private void popularTabelaTiposDespesa() {
        DefaultTableModel model = (DefaultTableModel) jTable2.getModel();
        model.setRowCount(0);
        for (TipoDespesa tipo : controller.getTiposDeDespesa()) {
            model.addRow(new Object[]{tipo.getId(), tipo.getCategoria().getNome(), tipo.getDescricao()});
        }
    }
    
    // RF011: Registrar Despesa
    // RNF003: Usabilidade tela IPVA
    // RNF004: Restrição Vincular Despesas
    private void vincularDespesa() {
        String placaVeiculo = jFormattedTextField4.getText().trim();
        String idTipoDespesaStr = jTextField2.getText();
        String data = jFormattedTextField1.getText();
        String valorStr = jFormattedTextField2.getText();
        String obs = jTextField3.getText();

        if (placaVeiculo.isEmpty() || idTipoDespesaStr.isEmpty() || data.equals("  /  /    ") || valorStr.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos obrigatórios (Placa, Código, Data e Valor).", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Optional<Veiculo> veiculoOpt = controller.getVeiculos().stream()
                .filter(v -> v.getPlaca().equalsIgnoreCase(placaVeiculo)).findFirst();
        if (!veiculoOpt.isPresent()) {
            JOptionPane.showMessageDialog(this, "Veículo com a placa '" + placaVeiculo + "' não encontrado.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Veiculo veiculoSelecionado = veiculoOpt.get();
        if (!veiculoSelecionado.isAtivo()) {
            JOptionPane.showMessageDialog(this, "Não é possível vincular despesas a um veículo com status INATIVO.", "Ação Bloqueada", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int tipoDespesaId;
        try {
            tipoDespesaId = Integer.parseInt(idTipoDespesaStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "O código da despesa deve ser um número.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Optional<TipoDespesa> tipoOpt = controller.getTiposDeDespesa().stream()
                .filter(t -> t.getId() == tipoDespesaId).findFirst();
        if (!tipoOpt.isPresent()) {
            JOptionPane.showMessageDialog(this, "Tipo de despesa com o código '" + tipoDespesaId + "' não encontrado.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        double valor;
        try {
            String valorLimpo = valorStr.replace("R$", "").replace(".", "").replace(",", ".").trim();
            valor = Double.parseDouble(valorLimpo);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Valor da despesa inválido. Use apenas números e, se necessário, uma vírgula para os centavos.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
            jFormattedTextField2.setText("");
            return;
        }

        int proximoId = controller.getMovimentacoes().stream().mapToInt(Movimentacao::getId).max().orElse(0) + 1;
        Movimentacao novaMovimentacao = new Movimentacao(proximoId, data, valor, obs, veiculoSelecionado, tipoOpt.get());
        controller.registrarDespesa(novaMovimentacao);

        // RNF001: Usabilidade por feedback visual
        JOptionPane.showMessageDialog(this, "Despesa vinculada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        
        if (telaPrincipal != null) telaPrincipal.atualizarDados();
        
        jFormattedTextField4.setText("");
        jTextField2.setText("");
        jFormattedTextField1.setText("");
        jFormattedTextField2.setText("");
        jTextField3.setText("");
    }

    // RF013: Relatório de despesa Por Veículo
    private void buscarMovimentacoes() {
        String placa = jFormattedTextField5.getText().trim();
        if (placa.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Insira a placa do veículo para buscar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);
        
        List<Movimentacao> movimentacoes = controller.findMovimentacoesByVeiculo(placa);
        if(movimentacoes.isEmpty()){
             JOptionPane.showMessageDialog(this, "Nenhuma despesa encontrada para este veículo.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
        }

        NumberFormat formatadorMoeda = NumberFormat.getCurrencyInstance();
        for (Movimentacao mov : movimentacoes) {
            model.addRow(new Object[]{
                mov.getId(),
                mov.getData(),
                formatadorMoeda.format(mov.getValor()),
                mov.getObservacao()
            });
        }
    }
    
    // RF012: Editar Despesa
    private void alterarVinculo(){
        String idStr = jTextField5.getText();
        String valorStr = jFormattedTextField3.getText();
        String obsCampoSuperior = jTextField3.getText();

        if (idStr.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Para alterar, selecione um vínculo na tabela ou insira um código.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (valorStr.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "O campo 'Valor' não pode estar vazio para a alteração.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int id = Integer.parseInt(idStr.trim());
            String valorLimpo = valorStr.replace("R$", "").replace(".", "").replace(",", ".").trim();
            double novoValor = Double.parseDouble(valorLimpo);
            
            Optional<Movimentacao> movOpt = controller.findMovimentacaoById(id);
            if (!movOpt.isPresent()) {
                JOptionPane.showMessageDialog(this, "Vínculo com o código " + id + " não encontrado.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String novaObservacao = obsCampoSuperior.isEmpty() ? movOpt.get().getObservacao() : obsCampoSuperior;

            boolean sucesso = controller.updateMovimentacao(id, novoValor, novaObservacao);

            if (sucesso) {
                JOptionPane.showMessageDialog(this, "Vínculo de despesa alterado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                if (telaPrincipal != null) {
                    telaPrincipal.atualizarDados();
                }
                buscarMovimentacoes();
            } else {
                JOptionPane.showMessageDialog(this, "Ocorreu um erro inesperado ao alterar o vínculo.", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "O código do vínculo ou o valor informado é inválido. Use apenas números.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirVinculo() {
        String idStr = jTextField5.getText();
        if(idStr.isEmpty()){
            JOptionPane.showMessageDialog(this, "Preencha o Código do Vínculo que deseja excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            if (!controller.findMovimentacaoById(id).isPresent()) {
                JOptionPane.showMessageDialog(this, "Vínculo com o código " + id + " não encontrado.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(this, "Tem certeza que deseja excluir este vínculo de despesa?", "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
            
            if(confirm == JOptionPane.YES_OPTION) {
                if(controller.deleteMovimentacao(id)){
                    JOptionPane.showMessageDialog(this, "Vínculo de despesa excluído com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                    if (telaPrincipal != null) telaPrincipal.atualizarDados();
                    buscarMovimentacoes(); 
                } else {
                    JOptionPane.showMessageDialog(this, "Erro ao excluir o vínculo.", "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "O Código do Vínculo deve ser um número.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportarVinculos(){
    
                if (jTable1.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "A tabela está vazia. Não há nada para exportar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Salvar como CSV");
        fileChooser.setSelectedFile(new File("relatorio_despesas.csv"));

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            try (FileWriter csvWriter = new FileWriter(fileToSave)) {
                DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
                int columnCount = model.getColumnCount();

                // Escreve o cabeçalho
                for (int i = 0; i < columnCount; i++) {
                    csvWriter.append(model.getColumnName(i));
                    if (i < columnCount - 1) {
                        csvWriter.append(";");
                    }
                }
                csvWriter.append("\n");

                // Escreve as linhas
                for (int i = 0; i < model.getRowCount(); i++) {
                    for (int j = 0; j < columnCount; j++) {
                        Object value = model.getValueAt(i, j);
                        String stringValue = (value != null) ? value.toString() : "";
                        // Garante que o valor seja salvo corretamente no formato CSV, tratando aspas duplas.
                        String escapedValue = stringValue.replace("\"", "\"\"");
                        csvWriter.append("\"").append(escapedValue).append("\"");
                        if (j < columnCount - 1) {
                            csvWriter.append(";");
                        }
                    }
                    csvWriter.append("\n");
                }

                JOptionPane.showMessageDialog(this, "Tabela exportada com sucesso para " + fileToSave.getAbsolutePath(), "Exportação Concluída", JOptionPane.INFORMATION_MESSAGE);

            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Erro ao exportar a tabela para CSV: " + e.getMessage(), "Erro de Exportação", JOptionPane.ERROR_MESSAGE);
            }
        }
    
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jFormattedTextField1 = new javax.swing.JFormattedTextField();
        jLabel4 = new javax.swing.JLabel();
        jFormattedTextField2 = new javax.swing.JFormattedTextField();
        jLabel5 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        jToggleButton1 = new javax.swing.JToggleButton();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jFormattedTextField4 = new javax.swing.JFormattedTextField();
        jPanel2 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jToggleButton2 = new javax.swing.JToggleButton();
        jLabel7 = new javax.swing.JLabel();
        jTextField5 = new javax.swing.JTextField();
        jToggleButton3 = new javax.swing.JToggleButton();
        jLabel8 = new javax.swing.JLabel();
        jFormattedTextField3 = new javax.swing.JFormattedTextField();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jFormattedTextField5 = new javax.swing.JFormattedTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Gynlog Tela de Vinclular Despesa ao Veículo");

        jPanel1.setBackground(new java.awt.Color(248, 250, 252));
        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder("Vincular Despesa ao Veículo"));

        jLabel1.setText("Placa do Veículo");

        jLabel2.setText("Código Identificador");

        jLabel3.setText("Data");

        jFormattedTextField1.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.DateFormatter(java.text.DateFormat.getDateInstance(java.text.DateFormat.SHORT))));

        jLabel4.setText("Valor");

        jFormattedTextField2.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.NumberFormatter(new java.text.DecimalFormat("R$ #,##0.##"))));

        jLabel5.setText("Observações");

        jToggleButton1.setBackground(new java.awt.Color(37, 99, 235));
        jToggleButton1.setForeground(new java.awt.Color(248, 250, 252));
        jToggleButton1.setText("Vincular Despesa");
        jToggleButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton1ActionPerformed(evt);
            }
        });

        jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder("Tabela de Despesas já Cadastradas No Sistema"));

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Cdigo Identificador", "Categoria", "Tipo"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, true, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(jTable2);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 833, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(18, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jTextField3)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2)
                            .addComponent(jLabel1)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4)
                            .addComponent(jLabel5))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jFormattedTextField1, javax.swing.GroupLayout.DEFAULT_SIZE, 152, Short.MAX_VALUE)
                            .addComponent(jTextField2)
                            .addComponent(jFormattedTextField2)
                            .addComponent(jFormattedTextField4)))
                    .addComponent(jToggleButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jFormattedTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(jFormattedTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(jFormattedTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(19, 19, 19)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jToggleButton1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(248, 250, 252));
        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder("Remover Vinculo de Despesa com Veículo"));

        jLabel6.setText("Placa do Veículo");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Cdigo do Vinculo", "Data", "Valor", "Observações"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTable1);

        jToggleButton2.setBackground(new java.awt.Color(37, 99, 235));
        jToggleButton2.setForeground(new java.awt.Color(248, 250, 252));
        jToggleButton2.setText("Buscar");
        jToggleButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton2ActionPerformed(evt);
            }
        });

        jLabel7.setText("Código do Vínculo");

        jToggleButton3.setBackground(new java.awt.Color(37, 99, 235));
        jToggleButton3.setForeground(new java.awt.Color(248, 250, 252));
        jToggleButton3.setText("Excluir Vínculo");
        jToggleButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton3ActionPerformed(evt);
            }
        });

        jLabel8.setText("Valor");

        jFormattedTextField3.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.NumberFormatter(new java.text.DecimalFormat("R$#,##0.00"))));

        jButton1.setBackground(new java.awt.Color(37, 99, 235));
        jButton1.setForeground(new java.awt.Color(248, 250, 252));
        jButton1.setText("Alterar");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setBackground(new java.awt.Color(37, 99, 235));
        jButton2.setForeground(new java.awt.Color(248, 250, 252));
        jButton2.setText("Exportar .CSV");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jFormattedTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 151, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jToggleButton2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton2)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel7)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel8)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jFormattedTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jToggleButton3)
                        .addGap(0, 82, Short.MAX_VALUE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(jFormattedTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jToggleButton2)
                    .addComponent(jButton2)
                    .addComponent(jLabel7)
                    .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8)
                    .addComponent(jFormattedTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1)
                    .addComponent(jToggleButton3))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 212, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jToggleButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton1ActionPerformed
        vincularDespesa();
    }//GEN-LAST:event_jToggleButton1ActionPerformed

    private void jToggleButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton2ActionPerformed
        buscarMovimentacoes();
    }//GEN-LAST:event_jToggleButton2ActionPerformed

    private void jToggleButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton3ActionPerformed
        excluirVinculo();
    }//GEN-LAST:event_jToggleButton3ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        alterarVinculo();
    }//GEN-LAST:event_jButton1ActionPerformed

    // RF018: Exportação Dados
    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        exportarVinculos();
    }//GEN-LAST:event_jButton2ActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JFormattedTextField jFormattedTextField1;
    private javax.swing.JFormattedTextField jFormattedTextField2;
    private javax.swing.JFormattedTextField jFormattedTextField3;
    private javax.swing.JFormattedTextField jFormattedTextField4;
    private javax.swing.JFormattedTextField jFormattedTextField5;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JToggleButton jToggleButton1;
    private javax.swing.JToggleButton jToggleButton2;
    private javax.swing.JToggleButton jToggleButton3;
    // End of variables declaration//GEN-END:variables
}
