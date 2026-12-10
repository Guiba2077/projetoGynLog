package visao;

import classes.GynLogController;
import classes.Veiculo;
import java.util.Optional;
import javax.swing.JOptionPane;

/**
 *
 * @author lucio
 */
public class TelaAlteraçãoVeiculo extends javax.swing.JFrame {

    private GynLogController controller;
    private TelaPrincipal telaPrincipal;
    private Veiculo veiculoAtual; 

    // RF002: Excluir Veículo
    // RF003: Alterar Veículo
    // RF004: Consultar Veículo
    // RF005: Mudar Status Veículo
    public TelaAlteraçãoVeiculo(GynLogController controller, TelaPrincipal telaPrincipal) {
        this.controller = controller;
        this.telaPrincipal = telaPrincipal;
        initComponents();
        jComboBox1.setEditable(true);
        jComboBox2.setEditable(true);
        getContentPane().setBackground(new java.awt.Color(248, 250, 252));
        this.setLocationRelativeTo(telaPrincipal);
        this.setDefaultCloseOperation(javax.swing.JFrame.DISPOSE_ON_CLOSE);
        
        habilitarCampos(false);
        aplicarFormatadores();
    }

    private void aplicarFormatadores() {
        try {
            jFormattedTextField1.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.MaskFormatter("UUU-####")));
        } catch (java.text.ParseException ex) {
            ex.printStackTrace();
        }
    }
    
    // RF004: Consultar Veículo
    private void consultarVeiculo() {
        String placa = jFormattedTextField1.getText().trim();
        
        if (placa.length() != 8) {
             JOptionPane.showMessageDialog(this, "A placa deve estar no formato AAA-1234.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Optional<Veiculo> veiculoOpt = controller.findVeiculoByPlaca(placa);
        if (veiculoOpt.isPresent()) {
            this.veiculoAtual = veiculoOpt.get();
            preencherCampos(this.veiculoAtual);
            habilitarCampos(true);
        } else {
            JOptionPane.showMessageDialog(this, "Veículo com a placa '" + placa + "' não encontrado.", "Não Encontrado", JOptionPane.INFORMATION_MESSAGE);
            limparCampos(false);
            habilitarCampos(false);
            this.veiculoAtual = null;
        }
    }    
    
    // RF003: Alterar Veículo
    // RF005: Mudar Status Veículo
    private void alterarVeiculo() {
        if (this.veiculoAtual == null) {
            JOptionPane.showMessageDialog(this, "Nenhum veículo consultado para alterar.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Veiculo veiculoModificado = new Veiculo();
        veiculoModificado.setPlaca(jFormattedTextField1.getText());
        veiculoModificado.setMarca((String) jComboBox1.getSelectedItem());
        veiculoModificado.setModelo((String) jComboBox2.getSelectedItem());
        veiculoModificado.setCor(jTextField4.getText());
        veiculoModificado.setAnoFabricacao(Integer.parseInt(jTextField3.getText()));
        veiculoModificado.setAtivo(jComboBox3.getSelectedItem().equals("Ativo"));

        boolean sucesso = controller.atualizarVeiculo(this.veiculoAtual.getPlaca(), veiculoModificado);

        if (sucesso) {
            JOptionPane.showMessageDialog(this, "Veículo alterado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            this.veiculoAtual = veiculoModificado; 
            preencherCampos(this.veiculoAtual);
            if(telaPrincipal != null) telaPrincipal.atualizarDados();
        } else {
            JOptionPane.showMessageDialog(this, "Erro ao tentar alterar o veículo.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // RF002: Excluir Veículo
    private void tentarExcluirVeiculo() {
        if (this.veiculoAtual == null) {
            JOptionPane.showMessageDialog(this, "Nenhum veículo consultado para excluir.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
                "Tem certeza que deseja EXCLUIR PERMANENTEMENTE o veículo " + veiculoAtual.getPlaca() + "?\n(A ação não poderá ser desfeita)", 
                "Confirmar Exclusão Permanente", 
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            String resultado = controller.excluirVeiculoSeNaoTiverDespesas(this.veiculoAtual.getPlaca());

            JOptionPane.showMessageDialog(this, resultado);

            if (resultado.toLowerCase().contains("sucesso")) {
                if(telaPrincipal != null) telaPrincipal.atualizarDados();
                limparCampos(true);
                habilitarCampos(false);
                this.veiculoAtual = null;
            }
        }
    }

    private void preencherCampos(Veiculo v) {
        jComboBox1.setSelectedItem(v.getMarca());
        jComboBox2.setSelectedItem(v.getModelo());
        jTextField3.setText(String.valueOf(v.getAnoFabricacao()));
        jTextField4.setText(v.getCor());
        jComboBox3.setSelectedItem(v.isAtivo() ? "Ativo" : "Inativo");
    }

    private void limparCampos(boolean limparPlaca) {
        if (limparPlaca) {
            jFormattedTextField1.setText("");
        }
        jComboBox1.setSelectedIndex(0);
        jComboBox2.setSelectedIndex(0);
        jTextField3.setText("");
        jTextField4.setText("");
        jComboBox3.setSelectedIndex(0);
    }
    
    private void habilitarCampos(boolean habilitar) {
        jComboBox1.setEnabled(habilitar);
        jComboBox2.setEnabled(habilitar);
        jTextField3.setEnabled(habilitar);
        jTextField4.setEnabled(habilitar);
        jComboBox3.setEnabled(habilitar);
        jToggleButton1.setEnabled(habilitar); 
        jToggleButton2.setEnabled(habilitar); 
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
        jPanel2 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        jFormattedTextField1 = new javax.swing.JFormattedTextField();
        jLabel5 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jTextField4 = new javax.swing.JTextField();
        jToggleButton1 = new javax.swing.JToggleButton();
        jLabel3 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jComboBox2 = new javax.swing.JComboBox<>();
        jToggleButton2 = new javax.swing.JToggleButton();
        jLabel6 = new javax.swing.JLabel();
        jComboBox3 = new javax.swing.JComboBox<>();
        jToggleButton3 = new javax.swing.JToggleButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("GynLog Tela de Alteração Veícular");

        jPanel2.setBackground(new java.awt.Color(248, 250, 252));
        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder("Gerenciamento de Veículos Cadastrados"));

        jLabel4.setText("Ano");

        jLabel1.setText("Placa do Veículo");

        jFormattedTextField1.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.NumberFormatter(new java.text.DecimalFormat("#######"))));

        jLabel5.setText("Cor");

        jLabel2.setText("Marca");

        jToggleButton1.setBackground(new java.awt.Color(37, 99, 235));
        jToggleButton1.setForeground(new java.awt.Color(248, 250, 252));
        jToggleButton1.setText("Alterar Veículo");
        jToggleButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton1ActionPerformed(evt);
            }
        });

        jLabel3.setText("Modelo");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Renault", "Hyndai", "Fiat", "Wolksvagem" }));

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Gol", "Kwid", "HB20", "Mobi" }));

        jToggleButton2.setBackground(new java.awt.Color(37, 99, 235));
        jToggleButton2.setForeground(new java.awt.Color(248, 250, 252));
        jToggleButton2.setText("Excluir Veículo");
        jToggleButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton2ActionPerformed(evt);
            }
        });

        jLabel6.setText("Status do Veículo");

        jComboBox3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Ativo", "Inativo" }));

        jToggleButton3.setBackground(new java.awt.Color(37, 99, 235));
        jToggleButton3.setForeground(new java.awt.Color(248, 250, 252));
        jToggleButton3.setText("Consultar Veículo");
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
                .addGap(22, 22, 22)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jComboBox3, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jToggleButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4)
                            .addComponent(jLabel5))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jFormattedTextField1)
                            .addComponent(jTextField3)
                            .addComponent(jTextField4)
                            .addComponent(jComboBox1, 0, 200, Short.MAX_VALUE)
                            .addComponent(jComboBox2, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addComponent(jToggleButton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jToggleButton3)
                .addContainerGap(37, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jFormattedTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jToggleButton3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel3)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4)
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jToggleButton1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jToggleButton2)
                .addContainerGap(30, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jToggleButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton3ActionPerformed
        consultarVeiculo();
    }//GEN-LAST:event_jToggleButton3ActionPerformed

    private void jToggleButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton1ActionPerformed
        alterarVeiculo();
    }//GEN-LAST:event_jToggleButton1ActionPerformed

    private void jToggleButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton2ActionPerformed
        tentarExcluirVeiculo();
    }//GEN-LAST:event_jToggleButton2ActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JComboBox<String> jComboBox3;
    private javax.swing.JFormattedTextField jFormattedTextField1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JToggleButton jToggleButton1;
    private javax.swing.JToggleButton jToggleButton2;
    private javax.swing.JToggleButton jToggleButton3;
    // End of variables declaration//GEN-END:variables
}