package visao;

import classes.CategoriaPrincipal;
import classes.GynLogController;
import classes.TipoDespesa;
import java.util.Optional;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class TelaCadastroDespesa extends javax.swing.JFrame {

    private GynLogController controller;
    private TelaPrincipal telaPrincipal;
    private TipoDespesa tipoDespesaAtual;

    // RF006: Tipo de informação da Despesa
    // RF007: Alterar Tipo de Despesas
    // RF008: Excluir Tipo de Despesas
    public TelaCadastroDespesa(GynLogController controller, TelaPrincipal telaPrincipal) {
        this.controller = controller;
        this.telaPrincipal = telaPrincipal;
        initComponents();
        getContentPane().setBackground(new java.awt.Color(248, 250, 252));
        this.setLocationRelativeTo(telaPrincipal);
        this.setDefaultCloseOperation(javax.swing.JFrame.DISPOSE_ON_CLOSE);
        
        configurarTela();
    }

    private void configurarTela() {
        popularTabela();
        popularCategorias();
        centralizarTabela();
    }
    
    private void centralizarTabela() {
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        
        for (int i = 0; i < jTable1.getColumnCount(); i++) {
            jTable1.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    private void popularTabela() {
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);
        for (TipoDespesa td : controller.getTiposDeDespesa()) {
            model.addRow(new Object[]{
                td.getId(),
                td.getCategoria().getNome(),
                td.getDescricao()
            });
        }
    }

    // RNF005: Categoria de Despesa Registradas
    private void popularCategorias() {
        DefaultComboBoxModel<CategoriaPrincipal> model = new DefaultComboBoxModel<>();
        DefaultComboBoxModel<CategoriaPrincipal> modelAlteracao = new DefaultComboBoxModel<>();
        for (CategoriaPrincipal cp : controller.getCategorias()) {
            model.addElement(cp);
            modelAlteracao.addElement(cp);
        }
        jComboBox1.setModel(model);
        jComboBox2.setModel(modelAlteracao);
    }
    
    private void refresh() {
        popularTabela();
        if(telaPrincipal != null) {
            telaPrincipal.atualizarDados();
        }
    }

    // RF006: Tipo de informação da Despesa
    private void criarTipoDespesa() {
        String descricao = jTextField1.getText();
        CategoriaPrincipal categoria = (CategoriaPrincipal) jComboBox1.getSelectedItem();

        if (descricao.isEmpty()) {
            JOptionPane.showMessageDialog(this, "O campo 'Tipo' é obrigatório.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        TipoDespesa novoTipo = new TipoDespesa(0, descricao, categoria);
        boolean sucesso = controller.addTipoDespesa(novoTipo);

        if (sucesso) {
            JOptionPane.showMessageDialog(this, "Tipo de despesa criado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            refresh();
            jTextField1.setText("");
        }
    }

    private void buscarTipoDespesa() {
        try {
            int id = Integer.parseInt(jTextField3.getText());
            Optional<TipoDespesa> tipoOpt = controller.findTipoDespesaById(id);
            if (tipoOpt.isPresent()) {
                this.tipoDespesaAtual = tipoOpt.get();
                for(int i = 0; i < jComboBox2.getItemCount(); i++){
                    if(jComboBox2.getItemAt(i).getId() == this.tipoDespesaAtual.getCategoria().getId()){
                        jComboBox2.setSelectedIndex(i);
                        break;
                    }
                }
                jTextField4.setText(this.tipoDespesaAtual.getDescricao());
                
                // Bloquear alteração para IPVA (ID 2)
                if (this.tipoDespesaAtual.getId() == 2) {
                    jComboBox2.setEnabled(false);
                    jTextField4.setEnabled(false);
                    jToggleButton2.setEnabled(false); // Botão Alterar
                    JOptionPane.showMessageDialog(this, "O tipo de despesa 'IPVA' (ID 2) não pode ser alterado.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    jComboBox2.setEnabled(true);
                    jTextField4.setEnabled(true);
                    jToggleButton2.setEnabled(true); // Botão Alterar
                }
            } else {
                JOptionPane.showMessageDialog(this, "Tipo de despesa não encontrado.", "Aviso", JOptionPane.WARNING_MESSAGE);
                this.tipoDespesaAtual = null;
                // Garantir que os campos estejam habilitados se nada for encontrado
                jComboBox2.setEnabled(true);
                jTextField4.setEnabled(true);
                jToggleButton2.setEnabled(true);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Por favor, insira um código identificador válido.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // RF007: Alterar Tipo de Despesas
    private void alterarTipoDespesa() {
        if (tipoDespesaAtual == null) {
            JOptionPane.showMessageDialog(this, "Primeiro, busque um tipo de despesa para alterar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String novaDescricao = jTextField4.getText();
        CategoriaPrincipal novaCategoria = (CategoriaPrincipal) jComboBox2.getSelectedItem();

        if (novaDescricao.isEmpty()) {
            JOptionPane.showMessageDialog(this, "O campo 'Tipo' não pode ser vazio.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        TipoDespesa tdAtualizado = new TipoDespesa(tipoDespesaAtual.getId(), novaDescricao, novaCategoria);
        String resultado = controller.updateTipoDespesa(tdAtualizado);
        
        JOptionPane.showMessageDialog(this, resultado);
        
        if (resultado.toLowerCase().contains("sucesso")) {
            refresh();
        }
    }

    // RF008: Excluir Tipo de Despesas
    private void excluirTipoDespesa() {
         if (tipoDespesaAtual == null) {
            JOptionPane.showMessageDialog(this, "Primeiro, busque um tipo de despesa para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
         
        // Não permite a exclusão do tipo de despesa com ID 2
        if (tipoDespesaAtual.getId() == 2) {
            JOptionPane.showMessageDialog(this, "O tipo de despesa com ID 2 não pode ser excluído.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
                "Tem certeza que deseja excluir o tipo '" + tipoDespesaAtual.getDescricao() + "'?",
                "Confirmar Exclusão",
                JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            String resultado = controller.deleteTipoDespesa(tipoDespesaAtual.getId());
            JOptionPane.showMessageDialog(this, resultado);
            
            if (resultado.toLowerCase().contains("sucesso")) {
                refresh();
                jTextField3.setText("");
                jTextField4.setText("");
                this.tipoDespesaAtual = null;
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
        jTextField1 = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jPanel2 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jComboBox2 = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        jTextField4 = new javax.swing.JTextField();
        jToggleButton1 = new javax.swing.JToggleButton();
        jToggleButton2 = new javax.swing.JToggleButton();
        jToggleButton3 = new javax.swing.JToggleButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("GynLog Tela de Cadastro de Despesa");

        jPanel1.setBackground(new java.awt.Color(248, 250, 252));
        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder("Cadastro de Despesa"));
        jPanel1.setPreferredSize(new java.awt.Dimension(1263, 708));

        jLabel1.setText("Tipo");

        jButton1.setBackground(new java.awt.Color(37, 99, 235));
        jButton1.setForeground(new java.awt.Color(248, 250, 252));
        jButton1.setText("Salvar");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jLabel2.setText("Categoria");



        jPanel2.setBackground(new java.awt.Color(248, 250, 252));
        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder("Excluir e Alterar Despesa"));

        jLabel4.setText("Código Identificador");

        jLabel5.setText("Categoria");

        jLabel6.setText("Tipo");

        jToggleButton1.setBackground(new java.awt.Color(37, 99, 235));
        jToggleButton1.setForeground(new java.awt.Color(248, 250, 252));
        jToggleButton1.setText("Buscar");
        jToggleButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton1ActionPerformed(evt);
            }
        });

        jToggleButton2.setBackground(new java.awt.Color(37, 99, 235));
        jToggleButton2.setForeground(new java.awt.Color(248, 250, 252));
        jToggleButton2.setText("Alterar");
        jToggleButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton2ActionPerformed(evt);
            }
        });

        jToggleButton3.setBackground(new java.awt.Color(37, 99, 235));
        jToggleButton3.setForeground(new java.awt.Color(248, 250, 252));
        jToggleButton3.setText("Excluir");
        jToggleButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton3ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4)
                    .addComponent(jLabel5)
                    .addComponent(jLabel6))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jTextField3)
                    .addComponent(jComboBox2, 0, 201, Short.MAX_VALUE)
                    .addComponent(jTextField4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jToggleButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jToggleButton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jToggleButton3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(741, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jToggleButton1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jToggleButton2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jToggleButton3))
                .addContainerGap(44, Short.MAX_VALUE))
        );

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Código Identificador", "Categoria", "Tipo"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, true, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTable1);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel2)
                                .addGap(18, 18, 18)
                                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane1)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton1))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(75, 75, 75))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)))
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 1217, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 362, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        criarTipoDespesa();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jToggleButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton1ActionPerformed
        buscarTipoDespesa();
    }//GEN-LAST:event_jToggleButton1ActionPerformed

    private void jToggleButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton2ActionPerformed
        alterarTipoDespesa();
    }//GEN-LAST:event_jToggleButton2ActionPerformed

    private void jToggleButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton3ActionPerformed
        excluirTipoDespesa();
    }//GEN-LAST:event_jToggleButton3ActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JComboBox<CategoriaPrincipal> jComboBox1;
    private javax.swing.JComboBox<CategoriaPrincipal> jComboBox2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JToggleButton jToggleButton1;
    private javax.swing.JToggleButton jToggleButton2;
    private javax.swing.JToggleButton jToggleButton3;
    // End of variables declaration//GEN-END:variables
}
